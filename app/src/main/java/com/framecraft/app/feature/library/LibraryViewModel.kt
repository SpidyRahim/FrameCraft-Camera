package com.framecraft.app.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.GuideCategory
import com.framecraft.app.domain.model.OverlayConfig
import com.framecraft.app.domain.repository.SettingsRepository
import com.framecraft.app.domain.usecase.ResolveActiveGuidesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val selectedCategory: GuideCategory? = null,
    val overlayConfig: OverlayConfig = OverlayConfig()
) {
    val filteredGuides: List<CompositionGuideType>
        get() = if (selectedCategory == null) {
            CompositionGuideType.entries
        } else {
            CompositionGuideType.entries.filter { it.category == selectedCategory }
        }
}

class LibraryViewModel(
    private val settingsRepository: SettingsRepository,
    private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<GuideCategory?>(null)

    val uiState: StateFlow<LibraryUiState> = combine(
        selectedCategory,
        settingsRepository.settingsFlow
    ) { category, settings ->
        LibraryUiState(
            selectedCategory = category,
            overlayConfig = settings.overlayConfig
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState()
    )

    fun selectCategory(category: GuideCategory?) {
        selectedCategory.value = category
    }

    fun selectGuideAndOpen(guide: CompositionGuideType, onOpenCamera: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig {
                it.copy(
                    isVisible = true,
                    activeGuides = resolveActiveGuidesUseCase.selectSingle(guide)
                )
            }
            onOpenCamera()
        }
    }

    fun toggleGuideInStack(guide: CompositionGuideType) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig {
                it.copy(
                    isVisible = true,
                    activeGuides = resolveActiveGuidesUseCase.toggleGuide(
                        current = it.activeGuides,
                        guide = guide,
                        allowMultiple = true
                    )
                )
            }
        }
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LibraryViewModel(settingsRepository, resolveActiveGuidesUseCase) as T
        }
    }
}
