package com.framecraft.app.composition.engine

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.framecraft.app.composition.models.CompositionOverlayRenderer
import com.framecraft.app.composition.models.OverlayDrawContext
import com.framecraft.app.composition.overlays.CenterCompositionRenderer
import com.framecraft.app.composition.overlays.DiagonalCompositionRenderer
import com.framecraft.app.composition.overlays.ForegroundLayersRenderer
import com.framecraft.app.composition.overlays.FrameWithinFrameRenderer
import com.framecraft.app.composition.overlays.GoldenRatioRenderer
import com.framecraft.app.composition.overlays.GoldenTriangleRenderer
import com.framecraft.app.composition.overlays.HeadroomGuideRenderer
import com.framecraft.app.composition.overlays.HorizonGuideRenderer
import com.framecraft.app.composition.overlays.LeadingLinesRenderer
import com.framecraft.app.composition.overlays.NegativeSpaceRenderer
import com.framecraft.app.composition.overlays.RuleOfOddsRenderer
import com.framecraft.app.composition.overlays.RuleOfSpaceRenderer
import com.framecraft.app.composition.overlays.RuleOfThirdsRenderer
import com.framecraft.app.composition.overlays.SymmetryRenderer
import com.framecraft.app.composition.overlays.VanishingPointRenderer
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.DetectedFaceBox
import com.framecraft.app.domain.model.DetectedObjectBox
import com.framecraft.app.domain.model.OverlayConfig
import com.framecraft.app.ui.theme.FrameCraftColors
import kotlin.math.hypot
import kotlin.math.min

object CompositionRendererRegistry {
    fun rendererFor(type: CompositionGuideType): CompositionOverlayRenderer = when (type) {
        CompositionGuideType.RULE_OF_THIRDS -> RuleOfThirdsRenderer
        CompositionGuideType.CENTER -> CenterCompositionRenderer
        CompositionGuideType.SYMMETRY -> SymmetryRenderer
        CompositionGuideType.GOLDEN_RATIO -> GoldenRatioRenderer
        CompositionGuideType.GOLDEN_TRIANGLE -> GoldenTriangleRenderer
        CompositionGuideType.DIAGONAL -> DiagonalCompositionRenderer
        CompositionGuideType.LEADING_LINES -> LeadingLinesRenderer
        CompositionGuideType.VANISHING_POINT -> VanishingPointRenderer
        CompositionGuideType.NEGATIVE_SPACE -> NegativeSpaceRenderer
        CompositionGuideType.FRAME_WITHIN_FRAME -> FrameWithinFrameRenderer
        CompositionGuideType.RULE_OF_ODDS -> RuleOfOddsRenderer
        CompositionGuideType.RULE_OF_SPACE -> RuleOfSpaceRenderer
        CompositionGuideType.FOREGROUND_LAYERS -> ForegroundLayersRenderer
        CompositionGuideType.HEADROOM -> HeadroomGuideRenderer
        CompositionGuideType.HORIZON -> HorizonGuideRenderer
    }
}

/**
 * Pure Compose Canvas overlay layer that renders independently over the CameraX preview.
 * NEVER modifies or burns into the captured JPEG image.
 */
@Composable
fun CompositionOverlayEngine(
    config: OverlayConfig,
    modifier: Modifier = Modifier,
    detectedFaces: List<DetectedFaceBox> = emptyList(),
    detectedObjects: List<DetectedObjectBox> = emptyList(),
    isThumbnail: Boolean = false,
    allowVanishingPointDrag: Boolean = false,
    onVanishingPointChanged: ((Float, Float) -> Unit)? = null
) {
    val density = LocalDensity.current
    val baseColor = Color(config.colorOption.argb)
    val supportsVpDrag = allowVanishingPointDrag &&
        onVanishingPointChanged != null &&
        config.isVisible &&
        config.activeGuides.any { it.supportsVanishingPoint }

    val labelPaint = remember(density, config.colorOption, config.opacity) {
        Paint().apply {
            isAntiAlias = true
            textSize = with(density) { 10.dp.toPx() }
            color = android.graphics.Color.argb(
                (config.opacity.coerceIn(0.25f, 1f) * 230).toInt(),
                (baseColor.red * 255).toInt(),
                (baseColor.green * 255).toInt(),
                (baseColor.blue * 255).toInt()
            )
            setShadowLayer(4f, 0f, 1f, android.graphics.Color.argb(180, 0, 0, 0))
            letterSpacing = 0.08f
        }
    }

    val dragModifier = if (supportsVpDrag) {
        Modifier.pointerInput(config.vanishingPointX, config.vanishingPointY) {
            var draggingVp = false
            detectDragGestures(
                onDragStart = { startOffset ->
                    val vpPx = Offset(
                        size.width * config.vanishingPointX,
                        size.height * config.vanishingPointY
                    )
                    val touchRadius = with(density) { 46.dp.toPx() }
                    draggingVp = hypot(startOffset.x - vpPx.x, startOffset.y - vpPx.y) <= touchRadius
                },
                onDragEnd = { draggingVp = false },
                onDragCancel = { draggingVp = false },
                onDrag = { change, _ ->
                    if (draggingVp && size.width > 0 && size.height > 0) {
                        change.consume()
                        val nx = (change.position.x / size.width.toFloat()).coerceIn(0.08f, 0.92f)
                        val ny = (change.position.y / size.height.toFloat()).coerceIn(0.08f, 0.92f)
                        onVanishingPointChanged?.invoke(nx, ny)
                    }
                }
            )
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .then(dragModifier)
    ) {
        if (!config.isVisible) return@Canvas

        val strokePx = with(density) {
            (if (isThumbnail) (config.lineThicknessDp * 0.85f).coerceAtMost(1.5f) else config.lineThicknessDp).dp.toPx()
        }
        val secondaryStrokePx = strokePx * 0.72f
        val dotRadiusPx = with(density) {
            (if (isThumbnail) 2.2f else (config.lineThicknessDp * 2.1f + 1.5f)).dp.toPx()
        }

        val ctx = OverlayDrawContext(
            config = config,
            baseColor = baseColor,
            strokePx = strokePx,
            secondaryStrokePx = secondaryStrokePx,
            dotRadiusPx = dotRadiusPx,
            canvasSize = size,
            isThumbnail = isThumbnail
        )

        config.activeGuides.forEach { guideType ->
            val renderer = CompositionRendererRegistry.rendererFor(guideType)
            with(renderer) {
                render(ctx)
            }
            if (config.showLabels && !isThumbnail) {
                drawGuideAnnotations(guideType, ctx, labelPaint)
            }
        }

        // Subtle ML Kit detection corner brackets (optional smart assistance)
        if (!isThumbnail) {
            detectedObjects.forEach { obj ->
                drawCornerBox(
                    left = obj.bounds.left * size.width,
                    top = obj.bounds.top * size.height,
                    right = obj.bounds.right * size.width,
                    bottom = obj.bounds.bottom * size.height,
                    color = if (obj.nearPowerPoint) FrameCraftColors.LevelGreen else FrameCraftColors.FocusCyan.copy(alpha = 0.75f),
                    strokePx = strokePx * 1.15f
                )
            }
            detectedFaces.forEach { face ->
                drawCornerBox(
                    left = face.bounds.left * size.width,
                    top = face.bounds.top * size.height,
                    right = face.bounds.right * size.width,
                    bottom = face.bounds.bottom * size.height,
                    color = if (face.nearPowerPoint) FrameCraftColors.LevelGreen else FrameCraftColors.AmberGold.copy(alpha = 0.9f),
                    strokePx = strokePx * 1.35f
                )
            }
        }
    }
}

private fun DrawScope.drawGuideAnnotations(
    guideType: CompositionGuideType,
    ctx: OverlayDrawContext,
    paint: Paint
) {
    val canvas = drawContext.canvas.nativeCanvas
    when (guideType) {
        CompositionGuideType.FOREGROUND_LAYERS -> {
            canvas.drawText("BACKGROUND", 18f, ctx.height * 0.31f, paint)
            canvas.drawText("MIDDLEGROUND", 18f, ctx.height * 0.64f, paint)
            canvas.drawText("FOREGROUND", 18f, ctx.height * 0.95f, paint)
        }
        CompositionGuideType.HEADROOM -> {
            canvas.drawText("HEADROOM", 18f, ctx.height * 0.09f, paint)
            canvas.drawText("EYE LINE", 18f, ctx.height * 0.285f, paint)
        }
        CompositionGuideType.NEGATIVE_SPACE -> {
            canvas.drawText("NEGATIVE SPACE", ctx.width * 0.42f, ctx.height * 0.24f, paint)
            canvas.drawText("SUBJECT", ctx.width * 0.10f, ctx.height * 0.58f, paint)
        }
        CompositionGuideType.RULE_OF_SPACE -> {
            val labelX = if (ctx.config.ruleOfSpaceRightward) ctx.width * 0.50f else ctx.width * 0.14f
            canvas.drawText("LEAD ROOM", labelX, ctx.height * 0.44f, paint)
        }
        CompositionGuideType.VANISHING_POINT -> {
            val hint = "${ctx.config.perspectiveMode.displayName.uppercase()} · DRAG VP"
            canvas.drawText(hint, 18f, (ctx.height * ctx.config.vanishingPointY - 12f).coerceAtLeast(36f), paint)
        }
        else -> Unit
    }
}

private fun DrawScope.drawCornerBox(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    color: Color,
    strokePx: Float
) {
    val boxW = (right - left).coerceAtLeast(16f)
    val boxH = (bottom - top).coerceAtLeast(16f)
    val corner = min(boxW, boxH) * 0.24f
    val cap = StrokeCap.Round

    drawLine(color, Offset(left, top), Offset(left + corner, top), strokePx, cap)
    drawLine(color, Offset(left, top), Offset(left, top + corner), strokePx, cap)

    drawLine(color, Offset(right, top), Offset(right - corner, top), strokePx, cap)
    drawLine(color, Offset(right, top), Offset(right, top + corner), strokePx, cap)

    drawLine(color, Offset(left, bottom), Offset(left + corner, bottom), strokePx, cap)
    drawLine(color, Offset(left, bottom), Offset(left, bottom - corner), strokePx, cap)

    drawLine(color, Offset(right, bottom), Offset(right - corner, bottom), strokePx, cap)
    drawLine(color, Offset(right, bottom), Offset(right, bottom - corner), strokePx, cap)
}
