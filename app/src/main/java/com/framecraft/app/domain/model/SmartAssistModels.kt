package com.framecraft.app.domain.model

data class HorizonState(
    val rollDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val isAvailable: Boolean = true,
    val isLevel: Boolean = false
)

data class NormalizedRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
}

data class DetectedFaceBox(
    val trackingId: Int?,
    val bounds: NormalizedRect,
    val nearPowerPoint: Boolean = false
)

data class DetectedObjectBox(
    val trackingId: Int?,
    val label: String?,
    val bounds: NormalizedRect,
    val nearPowerPoint: Boolean = false
)

data class SmartAssistState(
    val horizon: HorizonState = HorizonState(),
    val faces: List<DetectedFaceBox> = emptyList(),
    val objects: List<DetectedObjectBox> = emptyList(),
    val faceHint: String? = null,
    val objectHint: String? = null
)
