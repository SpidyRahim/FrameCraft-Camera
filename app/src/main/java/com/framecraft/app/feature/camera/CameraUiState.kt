package com.framecraft.app.feature.camera

import android.net.Uri
import com.framecraft.app.domain.model.AppSettings
import com.framecraft.app.domain.model.AspectRatioOption
import com.framecraft.app.domain.model.CameraCapabilities
import com.framecraft.app.domain.model.CaptureResolutionOption
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.model.FlashModeOption
import com.framecraft.app.domain.model.LensFacingOption
import com.framecraft.app.domain.model.SmartAssistState
import com.framecraft.app.domain.model.TimerOption

data class CameraUiState(
    val settings: AppSettings = AppSettings(),
    val presets: List<CompositionPreset> = emptyList(),
    val capabilities: CameraCapabilities = CameraCapabilities(),
    val lensFacing: LensFacingOption = LensFacingOption.BACK,
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_4_3,
    val flashMode: FlashModeOption = FlashModeOption.OFF,
    val timerOption: TimerOption = TimerOption.OFF,
    val selectedResolution: CaptureResolutionOption? = null,
    val zoomRatio: Float = 1f,
    val exposureIndex: Int = 0,
    val isCapturing: Boolean = false,
    val countdownSecondsRemaining: Int = 0,
    val latestPhotoUri: Uri? = null,
    val smartAssist: SmartAssistState = SmartAssistState(),
    val multiSelectMode: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val hasInitializedDefaults: Boolean = false
) {
    val exposureEvValue: Float
        get() = exposureIndex * capabilities.exposureStepEv
}
