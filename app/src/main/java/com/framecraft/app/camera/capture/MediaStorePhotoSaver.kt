package com.framecraft.app.camera.capture

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import com.framecraft.app.domain.model.SaveFolderOption
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executor

object MediaStorePhotoSaver {

    private val fileNameFormatter = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US)

    fun createOutputOptions(
        context: Context,
        saveFolder: SaveFolderOption,
        isFrontCamera: Boolean
    ): ImageCapture.OutputFileOptions {
        val timestamp = fileNameFormatter.format(Date())
        val displayName = "FrameCraft_$timestamp.jpg"

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, saveFolder.relativePath)
            }
        }

        val metadata = ImageCapture.Metadata().apply {
            isReversedHorizontal = isFrontCamera
        }

        return ImageCapture.OutputFileOptions.Builder(
            context.contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )
            .setMetadata(metadata)
            .build()
    }

    /**
     * Captures the ORIGINAL camera frame cleanly without any composition overlays.
     */
    fun takePicture(
        context: Context,
        imageCapture: ImageCapture,
        saveFolder: SaveFolderOption,
        isFrontCamera: Boolean,
        executor: Executor,
        onSuccess: (Uri) -> Unit,
        onError: (String) -> Unit
    ) {
        val outputOptions = createOutputOptions(context, saveFolder, isFrontCamera)
        imageCapture.takePicture(
            outputOptions,
            executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = outputFileResults.savedUri
                    if (savedUri != null) {
                        onSuccess(savedUri)
                    } else {
                        onError("Photo saved but returned an empty media URI.")
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    val message = when (exception.imageCaptureError) {
                        ImageCapture.ERROR_CAMERA_CLOSED -> "Camera was closed before capture finished."
                        ImageCapture.ERROR_CAPTURE_FAILED -> "Capture failed. Please hold steady and try again."
                        ImageCapture.ERROR_FILE_IO -> "Could not save photo to device storage."
                        else -> exception.localizedMessage ?: "Unable to capture photograph."
                    }
                    onError(message)
                }
            }
        )
    }
}
