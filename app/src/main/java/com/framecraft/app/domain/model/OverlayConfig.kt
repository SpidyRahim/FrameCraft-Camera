package com.framecraft.app.domain.model

enum class OverlayColorOption(
    val id: String,
    val label: String,
    val argb: Long
) {
    WHITE("white", "Pure White", 0xFFFFFFFF),
    WARM_GOLD("warm_gold", "Soft Gold", 0xFFE5B84B),
    COOL_CYAN("cool_cyan", "Cyan", 0xFF56CCF2),
    EMERALD("emerald", "Emerald", 0xFF4CD964),
    CORAL("coral", "Coral", 0xFFFF6B57);

    companion object {
        fun fromId(id: String): OverlayColorOption =
            entries.firstOrNull { it.id == id } ?: WARM_GOLD
    }
}

enum class SpiralOrientation(val label: String, val flipX: Boolean, val flipY: Boolean) {
    BOTTOM_RIGHT("Bottom Right", false, false),
    BOTTOM_LEFT("Bottom Left", true, false),
    TOP_RIGHT("Top Right", false, true),
    TOP_LEFT("Top Left", true, true)
}

data class OverlayConfig(
    val isVisible: Boolean = true,
    val activeGuides: Set<CompositionGuideType> = setOf(CompositionGuideType.RULE_OF_THIRDS),
    val opacity: Float = 0.65f,
    val lineThicknessDp: Float = 1.25f,
    val colorOption: OverlayColorOption = OverlayColorOption.WHITE,
    val showDots: Boolean = true,
    val showSecondaryGuides: Boolean = true,
    val showLabels: Boolean = true,
    val showGoldenSpiral: Boolean = true,
    val spiralOrientation: SpiralOrientation = SpiralOrientation.BOTTOM_RIGHT,
    val vanishingPointX: Float = 0.5f,
    val vanishingPointY: Float = 0.42f,
    val perspectiveMode: PerspectiveMode = PerspectiveMode.ONE_POINT,
    val guideRotationDegrees: Float = 0f,
    val ruleOfSpaceRightward: Boolean = true,
    val ruleOfOddsCount: Int = 3
) {
    val primaryGuide: CompositionGuideType
        get() = activeGuides.firstOrNull() ?: CompositionGuideType.RULE_OF_THIRDS
}
