package com.framecraft.app.domain.model

enum class LearningCategory(val displayName: String, val subtitle: String) {
    FUNDAMENTALS("Composition Fundamentals", "Core grids, balance, and visual rhythm"),
    PERSPECTIVE("Perspective & Camera Angles", "Leading lines, vanishing points, and elevation"),
    LIGHTING("Lighting Fundamentals", "Direction, contrast, and golden hour control"),
    ADVANCED("Advanced Composition", "Golden ratio, triangles, diagonals, and odds"),
    PORTRAIT("Portrait Photography", "Headroom, eye-line placement, and lead room"),
    LANDSCAPE("Landscape Photography", "Horizons, depth layering, and wide framing"),
    STREET("Street Photography", "Anticipation, candid frames, and visual storytelling"),
    ARCHITECTURE("Architecture Photography", "Symmetry, converging verticals, and geometry")
}

data class LearningLesson(
    val id: String,
    val title: String,
    val category: LearningCategory,
    val readTimeMinutes: Int,
    val relatedGuide: CompositionGuideType?,
    val definition: String,
    val whyItWorks: String,
    val whenToUse: String,
    val cameraPositioning: String,
    val exampleUseCases: List<String>,
    val commonMistakes: List<String>,
    val practicalExercise: String
)
