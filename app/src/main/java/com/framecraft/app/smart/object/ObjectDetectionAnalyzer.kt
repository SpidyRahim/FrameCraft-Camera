package com.framecraft.app.smart.`object`

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.framecraft.app.domain.model.DetectedObjectBox
import com.framecraft.app.domain.model.NormalizedRect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.ObjectDetector
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Throttled, fully offline bundled ML Kit Object Detection analyzer.
 * Highlights likely subjects with minimal corner brackets without affecting capture quality.
 */
class ObjectDetectionAnalyzer(
    private val isFrontCamera: () -> Boolean,
    private val minIntervalMs: Long = 220L,
    private val onObjectsDetected: (List<DetectedObjectBox>) -> Unit
) : ImageAnalysis.Analyzer {

    private val detector: ObjectDetector = ObjectDetection.getClient(
        ObjectDetectorOptions.Builder()
            .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
            .enableMultipleObjects()
            .enableClassification()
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
            .addOnSuccessListener { objects ->
                val w = uprightWidth.coerceAtLeast(1).toFloat()
                val h = uprightHeight.coerceAtLeast(1).toFloat()
                val boxes = objects.map { obj ->
                    val rect = obj.boundingBox
                    val rawLeft = (rect.left / w).coerceIn(0f, 1f)
                    val rawRight = (rect.right / w).coerceIn(0f, 1f)
                    val top = (rect.top / h).coerceIn(0f, 1f)
                    val bottom = (rect.bottom / h).coerceIn(0f, 1f)
                    val left = if (mirrored) 1f - rawRight else rawLeft
                    val right = if (mirrored) 1f - rawLeft else rawRight
                    val topLabel = obj.labels.maxByOrNull { it.confidence }?.text
                    DetectedObjectBox(
                        trackingId = obj.trackingId,
                        label = topLabel,
                        bounds = NormalizedRect(left, top, right, bottom)
                    )
                }
                onObjectsDetected(boxes)
            }
            .addOnFailureListener {
                onObjectsDetected(emptyList())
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
