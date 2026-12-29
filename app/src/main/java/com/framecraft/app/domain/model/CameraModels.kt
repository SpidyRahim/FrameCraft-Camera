package com.framecraft.app.domain.model

enum class AspectRatioOption(val id: String, val label: String, val ratioPortrait: Float) {
    RATIO_4_3("4_3", "4:3", 3f / 4f),
    RATIO_16_9("16_9", "16:9", 9f / 16f),
    RATIO_1_1("1_1", "1:1", 1f);

    companion object {
        fun fromId(id: String): AspectRatioOption =
            entries.firstOrNull { it.id == id } ?: RATIO_4_3
    }
}

enum class FlashModeOption(val id: String, val label: String) {
    OFF("off", "Off"),
    ON("on", "On"),
    AUTO("auto", "Auto");

    companion object {
        fun fromId(id: String): FlashModeOption =
            entries.firstOrNull { it.id == id } ?: OFF
    }
}

enum class TimerOption(val seconds: Int, val label: String) {
    OFF(0, "Off"),
    THREE(3, "3s"),
    FIVE(5, "5s"),
    TEN(10, "10s");

    companion object {
        fun fromSeconds(seconds: Int): TimerOption =
            entries.firstOrNull { it.seconds == seconds } ?: OFF
    }
}

enum class LensFacingOption(val id: String, val label: String) {
    BACK("back", "Rear"),
    FRONT("front", "Front");

    companion object {
        fun fromId(id: String): LensFacingOption =
            entries.firstOrNull { it.id == id } ?: BACK
    }
}

enum class SaveFolderOption(val id: String, val label: String, val relativePath: String) {
    PICTURES("pictures", "Pictures/FrameCraft", "Pictures/FrameCraft"),
    DCIM("dcim", "DCIM/FrameCraft", "DCIM/FrameCraft");

    companion object {
        fun fromId(id: String): SaveFolderOption =
            entries.firstOrNull { it.id == id } ?: PICTURES
    }
}

data class CaptureResolutionOption(
    val width: Int,
    val height: Int
) {
    val key: String get() = "${width}x${height}"
    val megapixelsLabel: String
        get() {
            val mp = (width.toLong() * height.toLong()) / 1_000_000.0
            return if (mp >= 1.0) String.format("%.1f MP", mp) else "${width}×${height}"
        }
    val label: String get() = "$width×$height ($megapixelsLabel)"
}

data class CameraCapabilities(
    val hasBackCamera: Boolean = true,
    val hasFrontCamera: Boolean = true,
    val hasFlash: Boolean = false,
    val minZoomRatio: Float = 1f,
    val maxZoomRatio: Float = 1f,
    val exposureIndexMin: Int = 0,
    val exposureIndexMax: Int = 0,
    val exposureStepEv: Float = 0.5f,
    val supportedResolutions: List<CaptureResolutionOption> = emptyList()
) {
    val supportsExposureCompensation: Boolean
        get() = exposureIndexMax > exposureIndexMin

    val supportsZoom: Boolean
        get() = maxZoomRatio > minZoomRatio + 0.05f

    val supportsCameraSwitch: Boolean
        get() = hasBackCamera && hasFrontCamera
}
