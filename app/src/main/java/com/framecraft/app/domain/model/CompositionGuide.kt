package com.framecraft.app.domain.model

enum class GuideCategory(val displayName: String) {
    CLASSIC("Classic Grids"),
    PERSPECTIVE("Perspective"),
    SUBJECT("Subject & Balance"),
    DEPTH("Depth & Framing")
}

enum class CompositionGuideType(
    val id: String,
    val title: String,
    val shortTitle: String,
    val category: GuideCategory,
    val tagline: String,
    val supportsRotation: Boolean = false,
    val supportsVanishingPoint: Boolean = false,
    val supportsDots: Boolean = true
) {
    RULE_OF_THIRDS(
        id = "rule_of_thirds",
        title = "Rule of Thirds",
        shortTitle = "Thirds",
        category = GuideCategory.CLASSIC,
        tagline = "Place key subjects along the two vertical or horizontal thirds and their four power intersections."
    ),
    CENTER(
        id = "center",
        title = "Center Composition",
        shortTitle = "Center",
        category = GuideCategory.CLASSIC,
        tagline = "Anchor bold, minimal, or symmetrical subjects directly at the optical center crosshair."
    ),
    SYMMETRY(
        id = "symmetry",
        title = "Symmetry",
        shortTitle = "Symmetry",
        category = GuideCategory.CLASSIC,
        tagline = "Balance mirrored architecture, reflections, and corridors around a central vertical and horizontal axis."
    ),
    GOLDEN_RATIO(
        id = "golden_ratio",
        title = "Golden Ratio",
        shortTitle = "Phi Grid",
        category = GuideCategory.CLASSIC,
        tagline = "Natural 1:1.618 phi divisions paired with a logarithmic Fibonacci spiral for organic visual flow.",
        supportsRotation = true
    ),
    GOLDEN_TRIANGLE(
        id = "golden_triangle",
        title = "Golden Triangle",
        shortTitle = "Triangle",
        category = GuideCategory.CLASSIC,
        tagline = "A main diagonal crossed by two perpendicular corner rays creates dynamic tension for action and architecture.",
        supportsRotation = true
    ),
    DIAGONAL(
        id = "diagonal",
        title = "Diagonal Composition",
        shortTitle = "Diagonal",
        category = GuideCategory.CLASSIC,
        tagline = "Crossing Baroque and reciprocal diagonals guide the viewer's gaze across energetic, moving scenes.",
        supportsRotation = true
    ),
    LEADING_LINES(
        id = "leading_lines",
        title = "Leading Lines",
        shortTitle = "Leading",
        category = GuideCategory.PERSPECTIVE,
        tagline = "Configurable converging rays align roads, railings, rivers, or shadows directly toward your subject.",
        supportsRotation = true,
        supportsVanishingPoint = true
    ),
    VANISHING_POINT(
        id = "vanishing_point",
        title = "Vanishing Point",
        shortTitle = "Vanishing",
        category = GuideCategory.PERSPECTIVE,
        tagline = "One-, two-, or three-point perspective guides with a draggable vanishing point for streets and buildings.",
        supportsVanishingPoint = true
    ),
    NEGATIVE_SPACE(
        id = "negative_space",
        title = "Negative Space",
        shortTitle = "Space",
        category = GuideCategory.SUBJECT,
        tagline = "Reserve breathing room around a compact subject anchor zone to create calm, editorial impact.",
        supportsRotation = true
    ),
    FRAME_WITHIN_FRAME(
        id = "frame_within_frame",
        title = "Frame Within a Frame",
        shortTitle = "Frame",
        category = GuideCategory.DEPTH,
        tagline = "Align doorways, arches, windows, or foliage to create layered natural borders around the hero subject.",
        supportsDots = false
    ),
    RULE_OF_ODDS(
        id = "rule_of_odds",
        title = "Rule of Odds",
        shortTitle = "Odds",
        category = GuideCategory.SUBJECT,
        tagline = "Visual placement markers for harmonious groups of 3 or 5 subjects that feel more natural than pairs."
    ),
    RULE_OF_SPACE(
        id = "rule_of_space",
        title = "Rule of Space",
        shortTitle = "Direction",
        category = GuideCategory.SUBJECT,
        tagline = "Leave open lead room ahead of a moving subject or portrait gaze using directional space indicators.",
        supportsRotation = true
    ),
    FOREGROUND_LAYERS(
        id = "foreground_layers",
        title = "Foreground, Middleground & Background",
        shortTitle = "Depth 3",
        category = GuideCategory.DEPTH,
        tagline = "Structure scenes into three horizontal depth bands for rich three-dimensional landscapes and street shots.",
        supportsDots = false
    ),
    HEADROOM(
        id = "headroom",
        title = "Headroom Guide",
        shortTitle = "Headroom",
        category = GuideCategory.SUBJECT,
        tagline = "Portrait reference showing ideal crown clearance, eye-line height, and shoulder framing proportions."
    ),
    HORIZON(
        id = "horizon",
        title = "Horizon Guide",
        shortTitle = "Horizon",
        category = GuideCategory.PERSPECTIVE,
        tagline = "Precision horizontal reference lines at center, lower third, and upper third to keep horizons level.",
        supportsDots = false
    );

    companion object {
        fun fromId(id: String): CompositionGuideType =
            entries.firstOrNull { it.id == id } ?: RULE_OF_THIRDS
    }
}

enum class PerspectiveMode(val displayName: String) {
    ONE_POINT("1-Point"),
    TWO_POINT("2-Point"),
    THREE_POINT("3-Point")
}
