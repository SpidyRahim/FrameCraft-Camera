package com.framecraft.app.domain.model

data class CompositionPreset(
    val id: String,
    val name: String,
    val description: String,
    val guides: List<CompositionGuideType>,
    val isBuiltIn: Boolean = false,
    val suggestedPerspective: PerspectiveMode = PerspectiveMode.ONE_POINT,
    val suggestedColor: OverlayColorOption? = null
)
