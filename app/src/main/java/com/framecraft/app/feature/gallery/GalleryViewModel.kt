package com.framecraft.app.feature.gallery

import android.content.IntentSender
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.framecraft.app.domain.model.GalleryPhoto
import com.framecraft.app.domain.model.PhotoDetails
import com.framecraft.app.domain.repository.DeletePhotoResult
import com.framecraft.app.domain.repository.GalleryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GalleryViewModel(
    private val galleryRepository: GalleryRepository
) : ViewModel() {

    val photos: StateFlow<List<GalleryPhoto>> = galleryRepository.photosFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _selectedDetails = MutableStateFlow<PhotoDetails?>(null)
    val selectedDetails: StateFlow<PhotoDetails?> = _selectedDetails.asStateFlow()

    private val _pendingDeleteSender = MutableStateFlow<IntentSender?>(null)
    val pendingDeleteSender: StateFlow<IntentSender?> = _pendingDeleteSender.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun refresh() {
        viewModelScope.launch { galleryRepository.refresh() }
    }

    fun loadDetails(photo: GalleryPhoto) {
        viewModelScope.launch {
            _selectedDetails.value = galleryRepository.getPhotoDetails(photo)
        }
    }

    fun clearDetails() {
        _selectedDetails.value = null
    }

    fun deletePhoto(photo: GalleryPhoto, onDeleted: () -> Unit) {
        viewModelScope.launch {
            when (val result = galleryRepository.deletePhoto(photo)) {
                is DeletePhotoResult.Deleted -> {
                    _feedbackMessage.value = "Photo deleted"
                    onDeleted()
                }
                is DeletePhotoResult.RequiresConfirmation -> {
                    _pendingDeleteSender.value = result.intentSender
                }
                is DeletePhotoResult.Error -> {
                    _feedbackMessage.value = result.message
                }
            }
        }
    }

    fun onDeleteIntentHandled(confirmed: Boolean, onDeleted: () -> Unit) {
        _pendingDeleteSender.value = null
        if (confirmed) {
            refresh()
            _feedbackMessage.value = "Photo deleted"
            onDeleted()
        }
    }

    fun consumeFeedback() {
        _feedbackMessage.value = null
    }

    class Factory(
        private val galleryRepository: GalleryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GalleryViewModel(galleryRepository) as T
        }
    }
}
