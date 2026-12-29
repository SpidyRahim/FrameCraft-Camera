package com.framecraft.app.feature.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.framecraft.app.data.learning.LearningContentProvider
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.LearningCategory
import com.framecraft.app.domain.model.LearningLesson
import com.framecraft.app.domain.repository.SettingsRepository
import com.framecraft.app.domain.usecase.ResolveActiveGuidesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LearningViewModel(
    private val settingsRepository: SettingsRepository,
    private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<LearningCategory?>(null)
    val selectedCategory: StateFlow<LearningCategory?> = _selectedCategory.asStateFlow()

    val allLessons: List<LearningLesson> = LearningContentProvider.lessons

    fun selectCategory(category: LearningCategory?) {
        _selectedCategory.value = category
    }

    fun getLessonById(id: String): LearningLesson? = LearningContentProvider.lessonById(id)

    fun activateGuideForLesson(guide: CompositionGuideType, onReady: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig {
                it.copy(
                    isVisible = true,
                    activeGuides = resolveActiveGuidesUseCase.selectSingle(guide)
                )
            }
            onReady()
        }
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LearningViewModel(settingsRepository, resolveActiveGuidesUseCase) as T
        }
    }
}
