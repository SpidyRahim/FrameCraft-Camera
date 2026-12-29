package com.framecraft.app.data.gallery

import android.app.RecoverableSecurityException
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import com.framecraft.app.core.utils.FormatUtils
import com.framecraft.app.domain.model.GalleryPhoto
import com.framecraft.app.domain.model.PhotoDetails
import com.framecraft.app.domain.repository.DeletePhotoResult
import com.framecraft.app.domain.repository.GalleryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class MediaStoreGalleryRepository(
    private val context: Context
) : GalleryRepository {

    private val _photosFlow = MutableStateFlow<List<GalleryPhoto>>(emptyList())
    override val photosFlow: Flow<List<GalleryPhoto>> = _photosFlow.asStateFlow()

    override suspend fun refresh() {
        val loaded = withContext(Dispatchers.IO) { queryFrameCraftPhotos() }
        _photosFlow.value = loaded
    }

    private fun queryFrameCraftPhotos(): List<GalleryPhoto> {
        val resolver = context.contentResolver
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val projection = buildList {
            add(MediaStore.Images.Media._ID)
            add(MediaStore.Images.Media.DISPLAY_NAME)
            add(MediaStore.Images.Media.DATE_ADDED)
            add(MediaStore.Images.Media.SIZE)
            add(MediaStore.Images.Media.WIDTH)
            add(MediaStore.Images.Media.HEIGHT)
            add(MediaStore.Images.Media.MIME_TYPE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Images.Media.RELATIVE_PATH)
            }
        }.toTypedArray()

        val selection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ? OR ${MediaStore.Images.Media.DISPLAY_NAME} LIKE ?"
        } else {
            "${MediaStore.Images.Media.DISPLAY_NAME} LIKE ?"
        }
        val selectionArgs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            arrayOf("%FrameCraft%", "FrameCraft_%")
        } else {
            arrayOf("FrameCraft_%")
        }
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        val results = mutableListOf<GalleryPhoto>()
        runCatching {
            resolver.query(collection, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                val relPathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Images.Media.RELATIVE_PATH)
                } else -1

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val contentUri = ContentUris.withAppendedId(collection, id)
                    val dateSec = cursor.getLong(dateCol)
                    results += GalleryPhoto(
                        id = id,
                        uriString = contentUri.toString(),
                        displayName = cursor.getString(nameCol) ?: "FrameCraft Photo",
                        dateAddedMillis = dateSec * 1000L,
                        sizeBytes = cursor.getLong(sizeCol),
                        width = cursor.getInt(widthCol),
                        height = cursor.getInt(heightCol),
                        mimeType = cursor.getString(mimeCol) ?: "image/jpeg",
                        relativePath = if (relPathCol >= 0) {
                            cursor.getString(relPathCol) ?: "Pictures/FrameCraft/"
                        } else {
                            "Pictures/FrameCraft/"
                        }
                    )
                }
            }
        }
        return results
    }

    override suspend fun getPhotoDetails(photo: GalleryPhoto): PhotoDetails =
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(photo.uriString)
            var make: String? = null
            var model: String? = null
            var aperture: String? = null
            var exposureTime: String? = null
            var iso: String? = null
            var focalLength: String? = null
            var orientationLabel: String? = null

            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    make = exif.getAttribute(ExifInterface.TAG_MAKE)
                    model = exif.getAttribute(ExifInterface.TAG_MODEL)
                    aperture = exif.getAttribute(ExifInterface.TAG_F_NUMBER)?.let { "f/$it" }
                    exposureTime = FormatUtils.formatExposureTime(
                        exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME)
                    )
                    iso = exif.getAttribute(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY)?.let { "ISO $it" }
                    focalLength = exif.getAttributeDouble(ExifInterface.TAG_FOCAL_LENGTH, -1.0)
                        .takeIf { it > 0.0 }
                        ?.let { String.format("%.1f mm", it) }
                    orientationLabel = when (
                        exif.getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )
                    ) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> "Rotated 90°"
                        ExifInterface.ORIENTATION_ROTATE_180 -> "Rotated 180°"
                        ExifInterface.ORIENTATION_ROTATE_270 -> "Rotated 270°"
                        else -> "Normal"
                    }
                }
            }

            PhotoDetails(
                photo = photo,
                cameraMake = make,
                cameraModel = model,
                aperture = aperture,
                exposureTime = exposureTime,
                iso = iso,
                focalLength = focalLength,
                orientationLabel = orientationLabel
            )
        }

    override suspend fun deletePhoto(photo: GalleryPhoto): DeletePhotoResult =
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(photo.uriString)
            try {
                val rows = context.contentResolver.delete(uri, null, null)
                if (rows > 0) {
                    _photosFlow.value = _photosFlow.value.filterNot { it.id == photo.id }
                    DeletePhotoResult.Deleted
                } else {
                    DeletePhotoResult.Error("Photo could not be deleted.")
                }
            } catch (securityException: SecurityException) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                        val pendingIntent = MediaStore.createDeleteRequest(
                            context.contentResolver,
                            listOf(uri)
                        )
                        DeletePhotoResult.RequiresConfirmation(pendingIntent.intentSender)
                    }
                    Build.VERSION.SDK_INT == Build.VERSION_CODES.Q &&
                        securityException is RecoverableSecurityException -> {
                        DeletePhotoResult.RequiresConfirmation(
                            securityException.userAction.actionIntent.intentSender
                        )
                    }
                    else -> DeletePhotoResult.Error("Permission denied to delete this photo.")
                }
            } catch (t: Throwable) {
                DeletePhotoResult.Error(t.localizedMessage ?: "Failed to delete photo.")
            }
        }
}
