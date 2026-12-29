package com.framecraft.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.framecraft.app.domain.model.AppSettings
import com.framecraft.app.domain.model.AspectRatioOption
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.LensFacingOption
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.domain.model.SaveFolderOption
import com.framecraft.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    fun setDefaultLens(lens: LensFacingOption) {
        viewModelScope.launch { settingsRepository.setDefaultLensFacing(lens) }
    }

    fun setDefaultAspectRatio(aspectRatio: AspectRatioOption) {
        viewModelScope.launch { settingsRepository.setDefaultAspectRatio(aspectRatio) }
    }

    fun setDefaultGuide(guide: CompositionGuideType) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig {
                it.copy(activeGuides = setOf(guide), isVisible = true)
            }
        }
    }

    fun setOverlayColor(color: OverlayColorOption) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig { it.copy(colorOption = color) }
        }
    }

    fun setOverlayOpacity(opacity: Float) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig { it.copy(opacity = opacity) }
        }
    }

    fun setOverlayThickness(dp: Float) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig { it.copy(lineThicknessDp = dp) }
        }
    }

    fun setSaveFolder(folder: SaveFolderOption) {
        viewModelScope.launch { settingsRepository.setSaveFolder(folder) }
    }

    fun setShutterSound(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShutterSoundEnabled(enabled) }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHapticFeedbackEnabled(enabled) }
    }

    fun setHorizonLevel(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHorizonLevelEnabled(enabled) }
    }

    fun setFaceDetection(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setFaceDetectionEnabled(enabled) }
    }

    fun setObjectDetection(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setObjectDetectionEnabled(enabled) }
    }

    fun resetAll() {
        viewModelScope.launch { settingsRepository.resetAll() }
    }

    class Factory(
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(settingsRepository) as T
        }
    }
}
