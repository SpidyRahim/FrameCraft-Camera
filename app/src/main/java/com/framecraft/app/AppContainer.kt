package com.framecraft.app

import android.content.Context
import com.framecraft.app.core.utils.FeedbackUtils
import com.framecraft.app.data.gallery.MediaStoreGalleryRepository
import com.framecraft.app.data.preferences.DataStoreSettingsRepository
import com.framecraft.app.data.presets.DataStorePresetRepository
import com.framecraft.app.domain.repository.GalleryRepository
import com.framecraft.app.domain.repository.PresetRepository
import com.framecraft.app.domain.repository.SettingsRepository
import com.framecraft.app.domain.usecase.EvaluateSmartAlignmentUseCase
import com.framecraft.app.domain.usecase.ResolveActiveGuidesUseCase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val settingsRepository: SettingsRepository = DataStoreSettingsRepository(appContext)
    val presetRepository: PresetRepository = DataStorePresetRepository(appContext)
    val galleryRepository: GalleryRepository = MediaStoreGalleryRepository(appContext)
    val feedbackUtils: FeedbackUtils = FeedbackUtils(appContext)

    val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase = ResolveActiveGuidesUseCase()
    val evaluateSmartAlignmentUseCase: EvaluateSmartAlignmentUseCase = EvaluateSmartAlignmentUseCase()
}
