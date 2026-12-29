package com.framecraft.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.framecraft.app.composition.engine.CompositionOverlayEngine
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.domain.model.OverlayConfig
import com.framecraft.app.ui.theme.FrameCraftColors

/**
 * Renders an authentic miniature preview of one or more composition guides
 * using the exact same drawing engine used over the live camera preview.
 */
@Composable
fun CompositionThumbnail(
    guides: Set<CompositionGuideType>,
    modifier: Modifier = Modifier,
    colorOption: OverlayColorOption = OverlayColorOption.WARM_GOLD,
    highlighted: Boolean = false
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(FrameCraftColors.Obsidian)
            .border(
                width = if (highlighted) 1.5.dp else 1.dp,
                color = if (highlighted) FrameCraftColors.AmberGold else FrameCraftColors.SubtleBorder,
                shape = shape
            )
    ) {
        CompositionOverlayEngine(
            config = OverlayConfig(
                isVisible = true,
                activeGuides = guides,
                opacity = 0.9f,
                lineThicknessDp = 1.15f,
                colorOption = colorOption,
                showDots = true,
                showSecondaryGuides = true,
                showLabels = false
            ),
            isThumbnail = true
        )
    }
}
