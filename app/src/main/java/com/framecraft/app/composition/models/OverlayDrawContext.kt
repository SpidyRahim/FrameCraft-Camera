package com.framecraft.app.composition.models

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.framecraft.app.domain.model.OverlayConfig

data class OverlayDrawContext(
    val config: OverlayConfig,
    val baseColor: Color,
    val strokePx: Float,
    val secondaryStrokePx: Float,
    val dotRadiusPx: Float,
    val canvasSize: Size,
    val isThumbnail: Boolean = false
) {
    val width: Float get() = canvasSize.width
    val height: Float get() = canvasSize.height
    val primaryColor: Color get() = baseColor.copy(alpha = config.opacity.coerceIn(0.15f, 1f))
    val secondaryColor: Color get() = baseColor.copy(alpha = (config.opacity * 0.52f).coerceIn(0.08f, 0.7f))
    val subtleFillColor: Color get() = baseColor.copy(alpha = (config.opacity * 0.10f).coerceIn(0.03f, 0.22f))
    val dashEffect: PathEffect get() = PathEffect.dashPathEffect(floatArrayOf(strokePx * 6f, strokePx * 4f), 0f)
    val fineDashEffect: PathEffect get() = PathEffect.dashPathEffect(floatArrayOf(strokePx * 3.5f, strokePx * 3.5f), 0f)
}

fun interface CompositionOverlayRenderer {
    fun DrawScope.render(ctx: OverlayDrawContext)
}
