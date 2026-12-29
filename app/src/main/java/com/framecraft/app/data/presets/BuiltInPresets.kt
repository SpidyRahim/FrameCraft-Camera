package com.framecraft.app.data.presets

import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.domain.model.PerspectiveMode

object BuiltInPresets {
    val all: List<CompositionPreset> = listOf(
        CompositionPreset(
            id = "preset_street",
            name = "Street Photography",
            description = "Dynamic layering for candid moments, urban paths, and breathing room.",
            guides = listOf(
                CompositionGuideType.RULE_OF_THIRDS,
                CompositionGuideType.LEADING_LINES,
                CompositionGuideType.FOREGROUND_LAYERS,
                CompositionGuideType.NEGATIVE_SPACE
            ),
            isBuiltIn = true,
            suggestedPerspective = PerspectiveMode.ONE_POINT,
            suggestedColor = OverlayColorOption.WHITE
        ),
        CompositionPreset(
            id = "preset_portrait",
            name = "Portrait Photography",
            description = "Balanced crown clearance, natural eye-lines, and expressive gaze room.",
            guides = listOf(
                CompositionGuideType.RULE_OF_THIRDS,
                CompositionGuideType.HEADROOM,
                CompositionGuideType.RULE_OF_SPACE,
                CompositionGuideType.CENTER
            ),
            isBuiltIn = true,
            suggestedColor = OverlayColorOption.WARM_GOLD
        ),
        CompositionPreset(
            id = "preset_landscape",
            name = "Landscape Photography",
            description = "Level horizons paired with foreground-to-background depth and phi proportions.",
            guides = listOf(
                CompositionGuideType.RULE_OF_THIRDS,
                CompositionGuideType.GOLDEN_RATIO,
                CompositionGuideType.HORIZON,
                CompositionGuideType.FOREGROUND_LAYERS
            ),
            isBuiltIn = true,
            suggestedColor = OverlayColorOption.WARM_GOLD
        ),
        CompositionPreset(
            id = "preset_architecture",
            name = "Architecture Photography",
            description = "Strict vertical symmetry, vanishing perspective, and geometric diagonals.",
            guides = listOf(
                CompositionGuideType.SYMMETRY,
                CompositionGuideType.VANISHING_POINT,
                CompositionGuideType.DIAGONAL
            ),
            isBuiltIn = true,
            suggestedPerspective = PerspectiveMode.TWO_POINT,
            suggestedColor = OverlayColorOption.COOL_CYAN
        ),
        CompositionPreset(
            id = "preset_travel",
            name = "Travel Photography",
            description = "Storytelling frames combining leading pathways, arches, and natural spirals.",
            guides = listOf(
                CompositionGuideType.LEADING_LINES,
                CompositionGuideType.FRAME_WITHIN_FRAME,
                CompositionGuideType.RULE_OF_THIRDS,
                CompositionGuideType.GOLDEN_RATIO
            ),
            isBuiltIn = true,
            suggestedColor = OverlayColorOption.WHITE
        ),
        CompositionPreset(
            id = "preset_minimal",
            name = "Minimal Photography",
            description = "Pure negative space, quiet symmetry, and disciplined central balance.",
            guides = listOf(
                CompositionGuideType.CENTER,
                CompositionGuideType.NEGATIVE_SPACE,
                CompositionGuideType.SYMMETRY
            ),
            isBuiltIn = true,
            suggestedColor = OverlayColorOption.WHITE
        )
    )
}
