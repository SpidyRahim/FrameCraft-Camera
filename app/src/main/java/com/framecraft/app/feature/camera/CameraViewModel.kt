package com.framecraft.app.feature.camera

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.framecraft.app.core.utils.FeedbackUtils
import com.framecraft.app.domain.model.AspectRatioOption
import com.framecraft.app.domain.model.CameraCapabilities
import com.framecraft.app.domain.model.CaptureResolutionOption
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.model.DetectedFaceBox
import com.framecraft.app.domain.model.DetectedObjectBox
import com.framecraft.app.domain.model.FlashModeOption
import com.framecraft.app.domain.model.HorizonState
import com.framecraft.app.domain.model.LensFacingOption
import com.framecraft.app.domain.model.OverlayConfig
import com.framecraft.app.domain.model.TimerOption
import com.framecraft.app.domain.repository.GalleryRepository
import com.framecraft.app.domain.repository.PresetRepository
import com.framecraft.app.domain.repository.SettingsRepository
import com.framecraft.app.domain.usecase.EvaluateSmartAlignmentUseCase
import com.framecraft.app.domain.usecase.ResolveActiveGuidesUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CameraViewModel(
    private val settingsRepository: SettingsRepository,
    private val presetRepository: PresetRepository,
    private val galleryRepository: GalleryRepository,
    private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase,
    private val evaluateSmartAlignmentUseCase: EvaluateSmartAlignmentUseCase,
    private val feedbackUtils: FeedbackUtils
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var wasPreviouslyLevel: Boolean = false

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                _uiState.update { state ->
                    if (!state.hasInitializedDefaults) {
                        state.copy(
                            settings = settings,
                            lensFacing = settings.defaultLensFacing,
                            aspectRatio = settings.defaultAspectRatio,
                            hasInitializedDefaults = true
                        )
                    } else {
                        state.copy(settings = settings)
                    }
                }
            }
        }
        viewModelScope.launch {
            presetRepository.allPresetsFlow.collect { presets ->
                _uiState.update { it.copy(presets = presets) }
            }
        }
        viewModelScope.launch {
            galleryRepository.photosFlow.collect { photos ->
                val latestUri = photos.firstOrNull()?.uriString?.let { Uri.parse(it) }
                if (latestUri != null) {
                    _uiState.update { state ->
                        if (state.latestPhotoUri == null) state.copy(latestPhotoUri = latestUri) else state
                    }
                }
            }
        }
    }

    fun refreshLatestThumbnail() {
        viewModelScope.launch { galleryRepository.refresh() }
    }

    fun updateCapabilities(capabilities: CameraCapabilities) {
        _uiState.update { state ->
            val clampedEv = state.exposureIndex.coerceIn(
                capabilities.exposureIndexMin,
                capabilities.exposureIndexMax
            )
            val safeFlash = if (capabilities.hasFlash) state.flashMode else FlashModeOption.OFF
            val safeResolution = state.selectedResolution?.takeIf { selected ->
                capabilities.supportedResolutions.any { it.key == selected.key }
            }
            state.copy(
                capabilities = capabilities,
                exposureIndex = clampedEv,
                flashMode = safeFlash,
                selectedResolution = safeResolution
            )
        }
    }

    fun updateZoomRatio(ratio: Float) {
        _uiState.update { it.copy(zoomRatio = ratio) }
    }

    fun toggleLensFacing() {
        val state = _uiState.value
        if (!state.capabilities.supportsCameraSwitch) return
        val next = if (state.lensFacing == LensFacingOption.BACK) {
            LensFacingOption.FRONT
        } else {
            LensFacingOption.BACK
        }
        feedbackUtils.playTickHaptic(state.settings.hapticFeedbackEnabled)
        _uiState.update {
            it.copy(
                lensFacing = next,
                flashMode = FlashModeOption.OFF,
                exposureIndex = 0,
                selectedResolution = null
            )
        }
    }

    fun cycleFlashMode() {
        val state = _uiState.value
        if (!state.capabilities.hasFlash) return
        val next = when (state.flashMode) {
            FlashModeOption.OFF -> FlashModeOption.AUTO
            FlashModeOption.AUTO -> FlashModeOption.ON
            FlashModeOption.ON -> FlashModeOption.OFF
        }
        feedbackUtils.playTickHaptic(state.settings.hapticFeedbackEnabled)
        _uiState.update { it.copy(flashMode = next) }
    }

    fun setAspectRatio(aspectRatio: AspectRatioOption) {
        feedbackUtils.playTickHaptic(_uiState.value.settings.hapticFeedbackEnabled)
        _uiState.update { it.copy(aspectRatio = aspectRatio, selectedResolution = null) }
    }

    fun setTimerOption(timerOption: TimerOption) {
        feedbackUtils.playTickHaptic(_uiState.value.settings.hapticFeedbackEnabled)
        _uiState.update { it.copy(timerOption = timerOption) }
    }

    fun setResolution(resolution: CaptureResolutionOption?) {
        _uiState.update { it.copy(selectedResolution = resolution) }
    }

    fun setExposureIndex(index: Int) {
        val caps = _uiState.value.capabilities
        if (!caps.supportsExposureCompensation) return
        _uiState.update {
            it.copy(exposureIndex = index.coerceIn(caps.exposureIndexMin, caps.exposureIndexMax))
        }
    }

    fun toggleOverlayVisibility() {
        feedbackUtils.playTickHaptic(_uiState.value.settings.hapticFeedbackEnabled)
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig { it.copy(isVisible = !it.isVisible) }
        }
    }

    fun toggleMultiSelectMode() {
        _uiState.update { it.copy(multiSelectMode = !it.multiSelectMode) }
    }

    fun selectGuide(guide: CompositionGuideType) {
        val state = _uiState.value
        feedbackUtils.playTickHaptic(state.settings.hapticFeedbackEnabled)
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig { config ->
                val updated = resolveActiveGuidesUseCase.toggleGuide(
                    current = config.activeGuides,
                    guide = guide,
                    allowMultiple = state.multiSelectMode
                )
                config.copy(isVisible = true, activeGuides = updated)
            }
        }
    }

    fun applyPreset(preset: CompositionPreset) {
        feedbackUtils.playTickHaptic(_uiState.value.settings.hapticFeedbackEnabled)
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig { config ->
                config.copy(
                    isVisible = true,
                    activeGuides = resolveActiveGuidesUseCase.applyPreset(preset.guides),
                    perspectiveMode = preset.suggestedPerspective,
                    colorOption = preset.suggestedColor ?: config.colorOption
                )
            }
            showStatus("${preset.name} active")
        }
    }

    fun updateOverlayConfig(transform: (OverlayConfig) -> OverlayConfig) {
        viewModelScope.launch {
            settingsRepository.updateOverlayConfig(transform)
        }
    }

    fun resetOverlay() {
        viewModelScope.launch {
            settingsRepository.resetOverlayOnly()
            showStatus("Overlay reset to default")
        }
    }

    fun setHorizonLevelEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHorizonLevelEnabled(enabled) }
    }

    fun setFaceDetectionEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setFaceDetectionEnabled(enabled) }
        if (!enabled) {
            _uiState.update { it.copy(smartAssist = it.smartAssist.copy(faces = emptyList(), faceHint = null)) }
        }
    }

    fun setObjectDetectionEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setObjectDetectionEnabled(enabled) }
        if (!enabled) {
            _uiState.update { it.copy(smartAssist = it.smartAssist.copy(objects = emptyList(), objectHint = null)) }
        }
    }

    fun updateHorizon(horizon: HorizonState) {
        val state = _uiState.value
        if (state.settings.horizonLevelEnabled && horizon.isLevel && !wasPreviouslyLevel) {
            feedbackUtils.playLevelSnapHaptic(state.settings.hapticFeedbackEnabled)
        }
        wasPreviouslyLevel = horizon.isLevel
        _uiState.update {
            it.copy(smartAssist = it.smartAssist.copy(horizon = horizon))
        }
    }

    fun updateFaces(rawFaces: List<DetectedFaceBox>) {
        val state = _uiState.value
        if (!state.settings.faceDetectionEnabled) return
        val (evaluated, hint) = evaluateSmartAlignmentUseCase.evaluateFaces(
            faces = rawFaces,
            activeGuides = state.settings.overlayConfig.activeGuides
        )
        _uiState.update {
            it.copy(smartAssist = it.smartAssist.copy(faces = evaluated, faceHint = hint))
        }
    }

    fun updateObjects(rawObjects: List<DetectedObjectBox>) {
        val state = _uiState.value
        if (!state.settings.objectDetectionEnabled) return
        val (evaluated, hint) = evaluateSmartAlignmentUseCase.evaluateObjects(
            objects = rawObjects,
            activeGuides = state.settings.overlayConfig.activeGuides
        )
        _uiState.update {
            it.copy(smartAssist = it.smartAssist.copy(objects = evaluated, objectHint = hint))
        }
    }

    fun triggerShutter(onExecuteCapture: () -> Unit) {
        val state = _uiState.value
        if (state.isCapturing) return
        if (countdownJob?.isActive == true) {
            countdownJob?.cancel()
            _uiState.update { it.copy(countdownSecondsRemaining = 0) }
            showStatus("Timer cancelled")
            return
        }

        val timerSecs = state.timerOption.seconds
        if (timerSecs <= 0) {
            startCaptureNow(onExecuteCapture)
            return
        }

        countdownJob = viewModelScope.launch {
            for (remaining in timerSecs downTo 1) {
                _uiState.update { it.copy(countdownSecondsRemaining = remaining) }
                feedbackUtils.playTickHaptic(_uiState.value.settings.hapticFeedbackEnabled)
                delay(1_000L)
            }
            _uiState.update { it.copy(countdownSecondsRemaining = 0) }
            startCaptureNow(onExecuteCapture)
        }
    }

    private fun startCaptureNow(onExecuteCapture: () -> Unit) {
        val settings = _uiState.value.settings
        _uiState.update { it.copy(isCapturing = true) }
        feedbackUtils.playShutterHaptic(settings.hapticFeedbackEnabled)
        feedbackUtils.playShutterSound(settings.shutterSoundEnabled)
        onExecuteCapture()
    }

    fun onPhotoSaved(uri: Uri) {
        _uiState.update {
            it.copy(
                isCapturing = false,
                latestPhotoUri = uri,
                statusMessage = "Photo saved cleanly"
            )
        }
        viewModelScope.launch { galleryRepository.refresh() }
    }

    fun onCaptureFailed(message: String) {
        _uiState.update { it.copy(isCapturing = false, errorMessage = message) }
    }

    fun reportError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun consumeErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun showStatus(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    override fun onCleared() {
        countdownJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val presetRepository: PresetRepository,
        private val galleryRepository: GalleryRepository,
        private val resolveActiveGuidesUseCase: ResolveActiveGuidesUseCase,
        private val evaluateSmartAlignmentUseCase: EvaluateSmartAlignmentUseCase,
        private val feedbackUtils: FeedbackUtils
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CameraViewModel(
                settingsRepository,
                presetRepository,
                galleryRepository,
                resolveActiveGuidesUseCase,
                evaluateSmartAlignmentUseCase,
                feedbackUtils
            ) as T
        }
    }
}
