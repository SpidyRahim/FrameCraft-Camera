package com.framecraft.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.framecraft.app.ui.theme.FrameCraftColors

@Composable
fun FrameCraftLogo(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.12f
        val cornerLen = w * 0.22f
        val stroke = (w * 0.055f).coerceAtLeast(2f)
        val thinStroke = (w * 0.022f).coerceAtLeast(1f)
        val cap = StrokeCap.Round

        // Inner Rule-of-Thirds subtle grid
        val x1 = pad + (w - 2 * pad) / 3f
        val x2 = pad + (w - 2 * pad) * 2f / 3f
        val y1 = pad + (h - 2 * pad) / 3f
        val y2 = pad + (h - 2 * pad) * 2f / 3f
        val gridColor = FrameCraftColors.PureWhite.copy(alpha = 0.28f)
        drawLine(gridColor, Offset(x1, pad), Offset(x1, h - pad), thinStroke)
        drawLine(gridColor, Offset(x2, pad), Offset(x2, h - pad), thinStroke)
        drawLine(gridColor, Offset(pad, y1), Offset(w - pad, y1), thinStroke)
        drawLine(gridColor, Offset(pad, y2), Offset(w - pad, y2), thinStroke)

        // Outer viewfinder corner brackets
        val frameColor = FrameCraftColors.PureWhite
        // Top-left
        drawLine(frameColor, Offset(pad, pad), Offset(pad + cornerLen, pad), stroke, cap)
        drawLine(frameColor, Offset(pad, pad), Offset(pad, pad + cornerLen), stroke, cap)
        // Top-right
        drawLine(frameColor, Offset(w - pad, pad), Offset(w - pad - cornerLen, pad), stroke, cap)
        drawLine(frameColor, Offset(w - pad, pad), Offset(w - pad, pad + cornerLen), stroke, cap)
        // Bottom-left
        drawLine(frameColor, Offset(pad, h - pad), Offset(pad + cornerLen, h - pad), stroke, cap)
        drawLine(frameColor, Offset(pad, h - pad), Offset(pad, h - pad - cornerLen), stroke, cap)
        // Bottom-right
        drawLine(frameColor, Offset(w - pad, h - pad), Offset(w - pad - cornerLen, h - pad), stroke, cap)
        drawLine(frameColor, Offset(w - pad, h - pad), Offset(w - pad, h - pad - cornerLen), stroke, cap)

        // Gold aperture ring
        drawCircle(
            color = FrameCraftColors.AmberGold,
            radius = w * 0.16f,
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = stroke * 0.85f)
        )

        // Focal intersection gold dot + center white dot
        drawCircle(
            color = FrameCraftColors.AmberGold,
            radius = w * 0.045f,
            center = Offset(x1, y1)
        )
        drawCircle(
            color = FrameCraftColors.PureWhite,
            radius = w * 0.036f,
            center = Offset(w / 2f, h / 2f)
        )
    }
}
