package com.framecraft.app.camera.controller

import android.content.Context
import android.net.Uri
import android.util.Size
import android.view.OrientationEventListener
import android.view.Surface
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.core.MeteringPoint
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.framecraft.app.camera.capture.MediaStorePhotoSaver
import com.framecraft.app.camera.controls.CameraCapabilityDetector
import com.framecraft.app.domain.model.AspectRatioOption
import com.framecraft.app.domain.model.CameraCapabilities
import com.framecraft.app.domain.model.CaptureResolutionOption
import com.framecraft.app.domain.model.DetectedFaceBox
import com.framecraft.app.domain.model.DetectedObjectBox
import com.framecraft.app.domain.model.FlashModeOption
import com.framecraft.app.domain.model.LensFacingOption
import com.framecraft.app.domain.model.SaveFolderOption
import com.framecraft.app.smart.face.FaceDetectionAnalyzer
import com.framecraft.app.smart.`object`.ObjectDetectionAnalyzer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Owns CameraX lifecycle binding, hardware capability detection, controls,
 * single-stream smart ImageAnalysis, and clean overlay-free JPEG capture.
 */
class FrameCraftCameraController(
    private val context: Context,
    private val onCapabilitiesUpdated: (CameraCapabilities) -> Unit,
    private val onZoomRatioChanged: (Float) -> Unit,
    private val onFacesDetected: (List<DetectedFaceBox>) -> Unit,
    private val onObjectsDetected: (List<DetectedObjectBox>) -> Unit,
    private val onError: (String) -> Unit
) {
    private val mainExecutor = ContextCompat.getMainExecutor(context)
    private val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    private var cameraProvider: ProcessCameraProvider? = null
    private var activeCamera: Camera? = null
    private var previewUseCase: Preview? = null
    private var imageCaptureUseCase: ImageCapture? = null
    private var imageAnalysisUseCase: ImageAnalysis? = null

    private var currentLensFacing: LensFacingOption = LensFacingOption.BACK
    private var currentAspectRatio: AspectRatioOption = AspectRatioOption.RATIO_4_3
    private var currentFlashMode: FlashModeOption = FlashModeOption.OFF
    private var currentResolution: CaptureResolutionOption? = null
    private var faceEnabled: Boolean = false
    private var objectEnabled: Boolean = false

    private var faceAnalyzer: FaceDetectionAnalyzer? = null
    private var objectAnalyzer: ObjectDetectionAnalyzer? = null
    private val frameCounter = AtomicInteger(0)

    private val orientationListener = object : OrientationEventListener(context) {
        override fun onOrientationChanged(orientation: Int) {
            if (orientation == ORIENTATION_UNKNOWN) return
            val rotation = when (orientation) {
                in 45..134 -> Surface.ROTATION_270
                in 135..224 -> Surface.ROTATION_180
                in 225..314 -> Surface.ROTATION_90
                else -> Surface.ROTATION_0
            }
            imageCaptureUseCase?.targetRotation = rotation
        }
    }

    fun startOrientationTracking() {
        if (orientationListener.canDetectOrientation()) {
            orientationListener.enable()
        }
    }

    fun stopOrientationTracking() {
        orientationListener.disable()
    }

    fun bind(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        lensFacing: LensFacingOption,
        aspectRatio: AspectRatioOption,
        flashMode: FlashModeOption,
        preferredResolution: CaptureResolutionOption?,
        enableFaceDetection: Boolean,
        enableObjectDetection: Boolean
    ) {
        currentLensFacing = lensFacing
        currentAspectRatio = aspectRatio
        currentFlashMode = flashMode
        currentResolution = preferredResolution
        faceEnabled = enableFaceDetection
        objectEnabled = enableObjectDetection

        val existing = cameraProvider
        if (existing != null) {
            bindUseCases(existing, lifecycleOwner, previewView)
            return
        }

        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider
                bindUseCases(provider, lifecycleOwner, previewView)
            } catch (t: Throwable) {
                onError("Unable to initialize camera: ${t.localizedMessage ?: "unknown error"}")
            }
        }, mainExecutor)
    }

    private fun bindUseCases(
        provider: ProcessCameraProvider,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView
    ) {
        val targetAspect = when (currentAspectRatio) {
            AspectRatioOption.RATIO_16_9 -> AspectRatio.RATIO_16_9
            else -> AspectRatio.RATIO_4_3 // 1:1 captures cleanly from 4:3 sensor ratio
        }
        val aspectStrategy = AspectRatioStrategy(targetAspect, AspectRatioStrategy.FALLBACK_RULE_AUTO)

        val previewSelector = ResolutionSelector.Builder()
            .setAspectRatioStrategy(aspectStrategy)
            .build()

        val captureSelectorBuilder = ResolutionSelector.Builder()
            .setAspectRatioStrategy(aspectStrategy)
        currentResolution?.let { res ->
            captureSelectorBuilder.setResolutionStrategy(
                ResolutionStrategy(
                    Size(res.width, res.height),
                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER
                )
            )
        }

        val preview = Preview.Builder()
            .setResolutionSelector(previewSelector)
            .build()
            .also { it.surfaceProvider = previewView.surfaceProvider }

        val imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setResolutionSelector(captureSelectorBuilder.build())
            .setFlashMode(flashModeToCameraX(currentFlashMode))
            .build()

        val analysis = if (faceEnabled || objectEnabled) {
            ensureAnalyzers()
            ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setResolutionSelector(
                    ResolutionSelector.Builder()
                        .setAspectRatioStrategy(aspectStrategy)
                        .setResolutionStrategy(
                            ResolutionStrategy(
                                Size(640, 480),
                                ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                            )
                        )
                        .build()
                )
                .build()
                .also { useCase ->
                    useCase.setAnalyzer(analysisExecutor) { imageProxy ->
                        dispatchAnalysis(imageProxy)
                    }
                }
        } else {
            onFacesDetected(emptyList())
            onObjectsDetected(emptyList())
            null
        }

        val desiredSelector = if (currentLensFacing == LensFacingOption.FRONT) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
        val selector = resolveAvailableSelector(provider, desiredSelector) ?: run {
            onError("No available camera detected on this device.")
            return
        }

        try {
            provider.unbindAll()
            val camera = if (analysis != null) {
                provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture, analysis)
            } else {
                provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
            }
            activeCamera = camera
            previewUseCase = preview
            imageCaptureUseCase = imageCapture
            imageAnalysisUseCase = analysis

            camera.cameraInfo.zoomState.observe(lifecycleOwner) { zoomState ->
                if (zoomState != null) {
                    onZoomRatioChanged(zoomState.zoomRatio)
                }
            }

            val capabilities = CameraCapabilityDetector.inspect(
                provider = provider,
                activeCameraInfo = camera.cameraInfo,
                aspectRatio = currentAspectRatio
            )
            onCapabilitiesUpdated(capabilities)
        } catch (t: Throwable) {
            onError("Failed to start camera preview: ${t.localizedMessage ?: "hardware error"}")
        }
    }

    private fun resolveAvailableSelector(
        provider: ProcessCameraProvider,
        preferred: CameraSelector
    ): CameraSelector? = when {
        runCatching { provider.hasCamera(preferred) }.getOrDefault(false) -> preferred
        runCatching { provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) }.getOrDefault(false) ->
            CameraSelector.DEFAULT_BACK_CAMERA
        runCatching { provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) }.getOrDefault(false) ->
            CameraSelector.DEFAULT_FRONT_CAMERA
        else -> null
    }

    private fun ensureAnalyzers() {
        if (faceEnabled && faceAnalyzer == null) {
            faceAnalyzer = FaceDetectionAnalyzer(
                isFrontCamera = { currentLensFacing == LensFacingOption.FRONT },
                onFacesDetected = onFacesDetected
            )
        }
        if (objectEnabled && objectAnalyzer == null) {
            objectAnalyzer = ObjectDetectionAnalyzer(
                isFrontCamera = { currentLensFacing == LensFacingOption.FRONT },
                onObjectsDetected = onObjectsDetected
            )
        }
    }

    private fun dispatchAnalysis(imageProxy: ImageProxy) {
        val runFace = faceEnabled && faceAnalyzer != null
        val runObject = objectEnabled && objectAnalyzer != null

        when {
            runFace && runObject -> {
                // Alternate frames between detectors to keep preview silky smooth
                if (frameCounter.getAndIncrement() % 2 == 0) {
                    faceAnalyzer?.analyze(imageProxy) ?: imageProxy.close()
                } else {
                    objectAnalyzer?.analyze(imageProxy) ?: imageProxy.close()
                }
            }
            runFace -> faceAnalyzer?.analyze(imageProxy) ?: imageProxy.close()
            runObject -> objectAnalyzer?.analyze(imageProxy) ?: imageProxy.close()
            else -> imageProxy.close()
        }
    }

    fun setFlashMode(flashMode: FlashModeOption) {
        currentFlashMode = flashMode
        imageCaptureUseCase?.flashMode = flashModeToCameraX(flashMode)
    }

    fun setZoomRatio(ratio: Float) {
        val camera = activeCamera ?: return
        val zoomState = camera.cameraInfo.zoomState.value ?: return
        val clamped = ratio.coerceIn(zoomState.minZoomRatio, zoomState.maxZoomRatio)
        camera.cameraControl.setZoomRatio(clamped)
    }

    fun setExposureCompensationIndex(index: Int) {
        val camera = activeCamera ?: return
        val state = camera.cameraInfo.exposureState
        if (!state.isExposureCompensationSupported) return
        val clamped = index.coerceIn(
            state.exposureCompensationRange.lower,
            state.exposureCompensationRange.upper
        )
        camera.cameraControl.setExposureCompensationIndex(clamped)
    }

    fun focusAtPoint(meteringPoint: MeteringPoint) {
        val camera = activeCamera ?: return
        val action = FocusMeteringAction.Builder(
            meteringPoint,
            FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
        )
            .setAutoCancelDuration(3, TimeUnit.SECONDS)
            .build()
        runCatching { camera.cameraControl.startFocusAndMetering(action) }
    }

    fun capturePhoto(
        saveFolder: SaveFolderOption,
        onSuccess: (Uri) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val capture = imageCaptureUseCase ?: run {
            onFailure("Camera is still starting up. Please try again.")
            return
        }
        capture.flashMode = flashModeToCameraX(currentFlashMode)
        MediaStorePhotoSaver.takePicture(
            context = context,
            imageCapture = capture,
            saveFolder = saveFolder,
            isFrontCamera = currentLensFacing == LensFacingOption.FRONT,
            executor = mainExecutor,
            onSuccess = onSuccess,
            onError = onFailure
        )
    }

    fun unbind() {
        runCatching { cameraProvider?.unbindAll() }
        activeCamera = null
    }

    fun release() {
        stopOrientationTracking()
        unbind()
        faceAnalyzer?.close()
        objectAnalyzer?.close()
        faceAnalyzer = null
        objectAnalyzer = null
        analysisExecutor.shutdown()
    }

    private fun flashModeToCameraX(option: FlashModeOption): Int = when (option) {
        FlashModeOption.OFF -> ImageCapture.FLASH_MODE_OFF
        FlashModeOption.ON -> ImageCapture.FLASH_MODE_ON
        FlashModeOption.AUTO -> ImageCapture.FLASH_MODE_AUTO
    }
}
