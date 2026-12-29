package com.framecraft.app.feature.presets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.domain.model.PerspectiveMode
import com.framecraft.app.domain.repository.PresetRepository
import com.framecraft.app.domain.repository.SettingsRepository
import com.framecraft.app.domain.usecase.ResolveActiveGuidesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class PresetsViewModel(
    private val presetRepository: PresetRepository,
    private val settingsRepository: SettingsRepository,
    private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase
) : ViewModel() {

    val presets: StateFlow<List<CompositionPreset>> = presetRepository.allPresetsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun activatePreset(preset: CompositionPreset, onOpenCamera: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig { current ->
                current.copy(
                    isVisible = true,
                    activeGuides = resolveActiveGuidesUseCase.applyPreset(preset.guides),
                    perspectiveMode = preset.suggestedPerspective,
                    colorOption = preset.suggestedColor ?: current.colorOption
                )
            }
            onOpenCamera()
        }
    }

    fun saveCustomPreset(
        existingId: String?,
        name: String,
        description: String,
        guides: List<CompositionGuideType>,
        colorOption: OverlayColorOption?,
        perspectiveMode: PerspectiveMode
    ) {
        val cleanName = name.trim().ifEmpty { return }
        val cleanGuides = guides.distinct().take(4).ifEmpty { listOf(CompositionGuideType.RULE_OF_THIRDS) }
        viewModelScope.launch {
            presetRepository.saveCustomPreset(
                CompositionPreset(
                    id = existingId ?: "custom_${UUID.randomUUID()}",
                    name = cleanName,
                    description = description.trim().ifEmpty { "Custom photography composition preset." },
                    guides = cleanGuides,
                    isBuiltIn = false,
                    suggestedPerspective = perspectiveMode,
                    suggestedColor = colorOption
                )
            )
        }
    }

    fun deleteCustomPreset(presetId: String) {
        viewModelScope.launch {
            presetRepository.deleteCustomPreset(presetId)
        }
    }

    class Factory(
        private val presetRepository: PresetRepository,
        private val settingsRepository: SettingsRepository,
        private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PresetsViewModel(
                presetRepository,
                settingsRepository,
                resolveActiveGuidesUseCase
            ) as T
        }
    }
}
