package com.framecraft.app.smart.face

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.framecraft.app.domain.model.DetectedFaceBox
import com.framecraft.app.domain.model.NormalizedRect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Throttled, fully offline bundled ML Kit Face Detection analyzer.
 * Drops intermediate frames so the live CameraX preview stays at full FPS.
 */
class FaceDetectionAnalyzer(
    private val isFrontCamera: () -> Boolean,
    private val minIntervalMs: Long = 160L,
    private val onFacesDetected: (List<DetectedFaceBox>) -> Unit
) : ImageAnalysis.Analyzer {

    private val detector: FaceDetector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .enableTracking()
            .build()
    )

    private val isBusy = AtomicBoolean(false)
    @Volatile
    private var lastAnalyzedTimestamp = 0L

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val now = SystemClock.elapsedRealtime()
        if (isBusy.get() || now - lastAnalyzedTimestamp < minIntervalMs) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        isBusy.set(true)
        lastAnalyzedTimestamp = now
        val rotation = imageProxy.imageInfo.rotationDegrees
        val inputImage = InputImage.fromMediaImage(mediaImage, rotation)

        val uprightWidth = if (rotation == 90 || rotation == 270) imageProxy.height else imageProxy.width
        val uprightHeight = if (rotation == 90 || rotation == 270) imageProxy.width else imageProxy.height
        val mirrored = isFrontCamera()

        detector.process(inputImage)
            .addOnSuccessListener { faces ->
                val w = uprightWidth.coerceAtLeast(1).toFloat()
                val h = uprightHeight.coerceAtLeast(1).toFloat()
                val boxes = faces.map { face ->
                    val rect = face.boundingBox
                    val rawLeft = (rect.left / w).coerceIn(0f, 1f)
                    val rawRight = (rect.right / w).coerceIn(0f, 1f)
                    val top = (rect.top / h).coerceIn(0f, 1f)
                    val bottom = (rect.bottom / h).coerceIn(0f, 1f)
                    val left = if (mirrored) 1f - rawRight else rawLeft
                    val right = if (mirrored) 1f - rawLeft else rawRight
                    DetectedFaceBox(
                        trackingId = face.trackingId,
                        bounds = NormalizedRect(left, top, right, bottom)
                    )
                }
                onFacesDetected(boxes)
            }
            .addOnFailureListener {
                onFacesDetected(emptyList())
            }
            .addOnCompleteListener {
                isBusy.set(false)
                imageProxy.close()
            }
    }

    fun close() {
        runCatching { detector.close() }
    }
}
