package com.framecraft.app.domain.repository

import android.content.IntentSender
import com.framecraft.app.domain.model.GalleryPhoto
import com.framecraft.app.domain.model.PhotoDetails
import kotlinx.coroutines.flow.Flow

sealed interface DeletePhotoResult {
    data object Deleted : DeletePhotoResult
    data class RequiresConfirmation(val intentSender: IntentSender) : DeletePhotoResult
    data class Error(val message: String) : DeletePhotoResult
}

interface GalleryRepository {
    val photosFlow: Flow<List<GalleryPhoto>>
    suspend fun refresh()
    suspend fun getPhotoDetails(photo: GalleryPhoto): PhotoDetails
    suspend fun deletePhoto(photo: GalleryPhoto): DeletePhotoResult
}
