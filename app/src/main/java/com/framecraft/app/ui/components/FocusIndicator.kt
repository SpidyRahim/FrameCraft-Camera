package com.framecraft.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.framecraft.app.ui.theme.FrameCraftColors
import kotlin.math.roundToInt

@Composable
fun FocusIndicator(
    tapOffset: Offset,
    triggerId: Long,
    modifier: Modifier = Modifier
) {
    val scale = remember(triggerId) { Animatable(1.35f) }
    val alpha = remember(triggerId) { Animatable(1f) }
    val boxDp = 68.dp
    val boxPx = with(LocalDensity.current) { boxDp.toPx() }

    LaunchedEffect(triggerId) {
        scale.snapTo(1.35f)
        alpha.snapTo(1f)
        scale.animateTo(1.0f, animationSpec = tween(durationMillis = 180))
        alpha.animateTo(0f, animationSpec = tween(durationMillis = 1100, delayMillis = 600))
    }

    Canvas(
        modifier = modifier
            .offset {
                IntOffset(
                    x = (tapOffset.x - boxPx / 2f).roundToInt(),
                    y = (tapOffset.y - boxPx / 2f).roundToInt()
                )
            }
            .size(boxDp)
    ) {
        val a = alpha.value
        if (a <= 0.01f) return@Canvas
        val side = size.minDimension * 0.72f * scale.value
        val left = (size.width - side) / 2f
        val top = (size.height - side) / 2f
        val color = FrameCraftColors.AmberGold.copy(alpha = a)

        drawRect(
            color = color,
            topLeft = Offset(left, top),
            size = Size(side, side),
            style = Stroke(width = 3f)
        )
        // Small inner metering ticks on all 4 sides
        val midX = size.width / 2f
        val midY = size.height / 2f
        val tick = 9f
        drawLine(color, Offset(midX, top), Offset(midX, top + tick), 3f, StrokeCap.Round)
        drawLine(color, Offset(midX, top + side - tick), Offset(midX, top + side), 3f, StrokeCap.Round)
        drawLine(color, Offset(left, midY), Offset(left + tick, midY), 3f, StrokeCap.Round)
        drawLine(color, Offset(left + side - tick, midY), Offset(left + side, midY), 3f, StrokeCap.Round)
    }
}
