package com.framecraft.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.repository.GalleryRepository
import com.framecraft.app.domain.repository.PresetRepository
import com.framecraft.app.domain.repository.SettingsRepository
import com.framecraft.app.domain.usecase.ResolveActiveGuidesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val settingsRepository: SettingsRepository,
    presetRepository: PresetRepository,
    private val galleryRepository: GalleryRepository,
    private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.settingsFlow,
        presetRepository.allPresetsFlow,
        galleryRepository.photosFlow
    ) { settings, presets, photos ->
        HomeUiState(
            settings = settings,
            presets = presets,
            recentPhotos = photos.take(8)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun refreshRecentPhotos() {
        viewModelScope.launch {
            galleryRepository.refresh()
        }
    }

    fun activatePreset(preset: CompositionPreset, onReady: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig { current ->
                current.copy(
                    isVisible = true,
                    activeGuides = resolveActiveGuidesUseCase.applyPreset(preset.guides),
                    perspectiveMode = preset.suggestedPerspective,
                    colorOption = preset.suggestedColor ?: current.colorOption
                )
            }
            onReady()
        }
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val presetRepository: PresetRepository,
        private val galleryRepository: GalleryRepository,
        private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(
                settingsRepository,
                presetRepository,
                galleryRepository,
                resolveActiveGuidesUseCase
            ) as T
        }
    }
}
