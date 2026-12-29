package com.framecraft.app.camera.controls

import android.graphics.ImageFormat
import android.hardware.camera2.CameraCharacteristics
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import com.framecraft.app.domain.model.AspectRatioOption
import com.framecraft.app.domain.model.CameraCapabilities
import com.framecraft.app.domain.model.CaptureResolutionOption
import kotlin.math.abs

object CameraCapabilityDetector {

    @OptIn(ExperimentalCamera2Interop::class)
    fun inspect(
        provider: ProcessCameraProvider,
        activeCameraInfo: CameraInfo,
        aspectRatio: AspectRatioOption
    ): CameraCapabilities {
        val hasBack = runCatching { provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) }.getOrDefault(false)
        val hasFront = runCatching { provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) }.getOrDefault(false)
        val hasFlash = activeCameraInfo.hasFlashUnit()

        val zoomState = activeCameraInfo.zoomState.value
        val minZoom = zoomState?.minZoomRatio ?: 1f
        val maxZoom = zoomState?.maxZoomRatio ?: 1f

        val exposureState = activeCameraInfo.exposureState
        val evRange = exposureState.exposureCompensationRange
        val evStep = exposureState.exposureCompensationStep.toFloat().takeIf { it > 0f } ?: 0.5f

        val resolutions = runCatching {
            val c2Info = Camera2CameraInfo.from(activeCameraInfo)
            val streamMap = c2Info.getCameraCharacteristic(
                CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP
            )
            val jpegSizes = streamMap?.getOutputSizes(ImageFormat.JPEG).orEmpty()
            val targetRatio = when (aspectRatio) {
                AspectRatioOption.RATIO_4_3 -> 4f / 3f
                AspectRatioOption.RATIO_16_9 -> 16f / 9f
                AspectRatioOption.RATIO_1_1 -> 1f
            }
            jpegSizes
                .filter { size ->
                    val longSide = maxOf(size.width, size.height).toFloat()
                    val shortSide = minOf(size.width, size.height).toFloat()
                    val ratio = longSide / shortSide.coerceAtLeast(1f)
                    val tolerance = if (aspectRatio == AspectRatioOption.RATIO_1_1) 0.12f else 0.08f
                    abs(ratio - targetRatio) <= tolerance && longSide >= 1280f
                }
                .distinctBy { "${it.width}x${it.height}" }
                .sortedByDescending { it.width.toLong() * it.height.toLong() }
                .take(4)
                .map { CaptureResolutionOption(it.width, it.height) }
        }.getOrDefault(emptyList())

        return CameraCapabilities(
            hasBackCamera = hasBack,
            hasFrontCamera = hasFront,
            hasFlash = hasFlash,
            minZoomRatio = minZoom,
            maxZoomRatio = maxZoom,
            exposureIndexMin = if (exposureState.isExposureCompensationSupported) evRange.lower else 0,
            exposureIndexMax = if (exposureState.isExposureCompensationSupported) evRange.upper else 0,
            exposureStepEv = evStep,
            supportedResolutions = resolutions
        )
    }
}
