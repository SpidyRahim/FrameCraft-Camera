package com.framecraft.app.composition.overlays

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.framecraft.app.composition.models.CompositionOverlayRenderer
import com.framecraft.app.composition.models.OverlayDrawContext
import com.framecraft.app.domain.model.PerspectiveMode
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object LeadingLinesRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val targetX = w * ctx.config.vanishingPointX.coerceIn(0.12f, 0.88f)
        val targetY = h * ctx.config.vanishingPointY.coerceIn(0.10f, 0.85f)

        rotate(degrees = ctx.config.guideRotationDegrees, pivot = Offset(w / 2f, h / 2f)) {
            val anchorPoints = listOf(
                Offset(0f, h),
                Offset(w * 0.2f, h),
                Offset(w * 0.5f, h),
                Offset(w * 0.8f, h),
                Offset(w, h),
                Offset(0f, h * 0.65f),
                Offset(w, h * 0.65f)
            )
            anchorPoints.forEachIndexed { idx, start ->
                val isPrimary = idx == 0 || idx == 2 || idx == 4
                drawLine(
                    color = if (isPrimary) ctx.primaryColor else ctx.secondaryColor,
                    start = start,
                    end = Offset(targetX, targetY),
                    strokeWidth = if (isPrimary) ctx.strokePx * 1.15f else ctx.secondaryStrokePx,
                    pathEffect = if (isPrimary) null else ctx.dashEffect
                )
                // Subtle directional chevron halfway along primary leading rays
                if (isPrimary && !ctx.isThumbnail && ctx.config.showSecondaryGuides) {
                    val midX = start.x + (targetX - start.x) * 0.55f
                    val midY = start.y + (targetY - start.y) * 0.55f
                    val angle = kotlin.math.atan2(targetY - start.y, targetX - start.x)
                    val len = ctx.strokePx * 6f
                    drawLine(
                        color = ctx.primaryColor,
                        start = Offset(midX, midY),
                        end = Offset(
                            midX - len * cos(angle - 0.55f),
                            midY - len * sin(angle - 0.55f)
                        ),
                        strokeWidth = ctx.strokePx,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = ctx.primaryColor,
                        start = Offset(midX, midY),
                        end = Offset(
                            midX - len * cos(angle + 0.55f),
                            midY - len * sin(angle + 0.55f)
                        ),
                        strokeWidth = ctx.strokePx,
                        cap = StrokeCap.Round
                    )
                }
            }

            if (ctx.config.showDots) {
                drawCircle(ctx.primaryColor, ctx.dotRadiusPx * 1.3f, Offset(targetX, targetY))
                if (!ctx.isThumbnail) {
                    drawCircle(
                        ctx.secondaryColor,
                        ctx.dotRadiusPx * 2.8f,
                        Offset(targetX, targetY),
                        style = Stroke(ctx.secondaryStrokePx)
                    )
                }
            }
        }
    }
}

object VanishingPointRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val vpX = w * ctx.config.vanishingPointX.coerceIn(0.08f, 0.92f)
        val vpY = h * ctx.config.vanishingPointY.coerceIn(0.08f, 0.92f)

        // Horizon reference passing through vanishing point
        drawLine(
            color = ctx.primaryColor,
            start = Offset(0f, vpY),
            end = Offset(w, vpY),
            strokeWidth = ctx.secondaryStrokePx,
            pathEffect = ctx.dashEffect
        )

        when (ctx.config.perspectiveMode) {
            PerspectiveMode.ONE_POINT -> {
                val rays = 12
                for (i in 0 until rays) {
                    val angle = (i * (360.0 / rays))
                    val rad = Math.toRadians(angle)
                    val len = kotlin.math.hypot(w, h)
                    val endX = vpX + cos(rad).toFloat() * len
                    val endY = vpY + sin(rad).toFloat() * len
                    drawLine(
                        color = if (i % 3 == 0) ctx.primaryColor else ctx.secondaryColor,
                        start = Offset(vpX, vpY),
                        end = Offset(endX, endY),
                        strokeWidth = if (i % 3 == 0) ctx.strokePx else ctx.secondaryStrokePx
                    )
                }
                // Perspective framing box around VP
                if (ctx.config.showSecondaryGuides) {
                    val boxW = w * 0.42f
                    val boxH = h * 0.34f
                    drawRect(
                        color = ctx.secondaryColor,
                        topLeft = Offset((vpX - boxW / 2f).coerceIn(0f, w - boxW), (vpY - boxH / 2f).coerceIn(0f, h - boxH)),
                        size = Size(boxW, boxH),
                        style = Stroke(ctx.secondaryStrokePx)
                    )
                }
                drawVanishingHandle(ctx, Offset(vpX, vpY))
            }

            PerspectiveMode.TWO_POINT -> {
                val leftVp = Offset(w * 0.04f, vpY)
                val rightVp = Offset(w * 0.96f, vpY)
                // Central vertical corner edge passing through dragged X
                drawLine(ctx.primaryColor, Offset(vpX, 0f), Offset(vpX, h), ctx.strokePx * 1.15f)
                val yTargets = listOf(0.0f, 0.25f, 0.5f, 0.75f, 1.0f)
                yTargets.forEach { yf ->
                    val y = h * yf
                    drawLine(ctx.secondaryColor, leftVp, Offset(vpX, y), ctx.secondaryStrokePx)
                    drawLine(ctx.secondaryColor, rightVp, Offset(vpX, y), ctx.secondaryStrokePx)
                }
                drawVanishingHandle(ctx, leftVp)
                drawVanishingHandle(ctx, rightVp)
                if (ctx.config.showDots) {
                    drawCircle(ctx.primaryColor, ctx.dotRadiusPx, Offset(vpX, vpY))
                }
            }

            PerspectiveMode.THREE_POINT -> {
                val leftVp = Offset(w * 0.05f, vpY)
                val rightVp = Offset(w * 0.95f, vpY)
                val zenithVp = Offset(vpX, h * 0.03f)
                listOf(0.2f, 0.45f, 0.7f, 0.95f).forEach { yf ->
                    val y = h * yf
                    drawLine(ctx.secondaryColor, leftVp, Offset(w, y), ctx.secondaryStrokePx)
                    drawLine(ctx.secondaryColor, rightVp, Offset(0f, y), ctx.secondaryStrokePx)
                }
                listOf(0.15f, 0.35f, 0.5f, 0.65f, 0.85f).forEach { xf ->
                    drawLine(ctx.primaryColor, zenithVp, Offset(w * xf, h), ctx.secondaryStrokePx)
                }
                drawVanishingHandle(ctx, leftVp)
                drawVanishingHandle(ctx, rightVp)
                drawVanishingHandle(ctx, zenithVp)
            }
        }
    }

    private fun DrawScope.drawVanishingHandle(ctx: OverlayDrawContext, center: Offset) {
        if (!ctx.config.showDots) return
        drawCircle(ctx.primaryColor, radius = ctx.dotRadiusPx * 1.25f, center = center)
        if (!ctx.isThumbnail) {
            drawCircle(
                ctx.primaryColor,
                radius = ctx.dotRadiusPx * 2.8f,
                center = center,
                style = Stroke(width = ctx.secondaryStrokePx)
            )
        }
    }
}

object FrameWithinFrameRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val padX = w * 0.14f
        val padY = h * 0.14f
        val innerW = w - padX * 2f
        val innerH = h - padY * 2f

        // Subtle outer border tint emphasizing the framing opening
        if (ctx.config.showSecondaryGuides) {
            drawRect(ctx.subtleFillColor, Offset(0f, 0f), Size(w, padY))
            drawRect(ctx.subtleFillColor, Offset(0f, h - padY), Size(w, padY))
            drawRect(ctx.subtleFillColor, Offset(0f, padY), Size(padX, innerH))
            drawRect(ctx.subtleFillColor, Offset(w - padX, padY), Size(padX, innerH))
        }

        // Primary inner frame rectangle
        drawRoundRect(
            color = ctx.primaryColor,
            topLeft = Offset(padX, padY),
            size = Size(innerW, innerH),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = ctx.strokePx * 1.2f)
        )

        // Inner corner L-brackets for optical clarity
        val b = min(innerW, innerH) * 0.085f
        val bt = ctx.strokePx * 2.2f
        // Top-left
        drawLine(ctx.primaryColor, Offset(padX, padY), Offset(padX + b, padY), bt, StrokeCap.Round)
        drawLine(ctx.primaryColor, Offset(padX, padY), Offset(padX, padY + b), bt, StrokeCap.Round)
        // Top-right
        drawLine(ctx.primaryColor, Offset(w - padX, padY), Offset(w - padX - b, padY), bt, StrokeCap.Round)
        drawLine(ctx.primaryColor, Offset(w - padX, padY), Offset(w - padX, padY + b), bt, StrokeCap.Round)
        // Bottom-left
        drawLine(ctx.primaryColor, Offset(padX, h - padY), Offset(padX + b, h - padY), bt, StrokeCap.Round)
        drawLine(ctx.primaryColor, Offset(padX, h - padY), Offset(padX, h - padY - b), bt, StrokeCap.Round)
        // Bottom-right
        drawLine(ctx.primaryColor, Offset(w - padX, h - padY), Offset(w - padX - b, h - padY), bt, StrokeCap.Round)
        drawLine(ctx.primaryColor, Offset(w - padX, h - padY), Offset(w - padX, h - padY - b), bt, StrokeCap.Round)

        // Subtle second deeper framing cue (doorway/arch depth reference)
        if (ctx.config.showSecondaryGuides) {
            val innerPadX = w * 0.25f
            val innerPadY = h * 0.25f
            drawRect(
                color = ctx.secondaryColor,
                topLeft = Offset(innerPadX, innerPadY),
                size = Size(w - innerPadX * 2f, h - innerPadY * 2f),
                style = Stroke(width = ctx.secondaryStrokePx, pathEffect = ctx.dashEffect)
            )
        }
    }
}

object HorizonGuideRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val upperThird = h / 3f
        val center = h / 2f
        val lowerThird = h * 2f / 3f

        // Main center horizon reference line
        drawLine(ctx.primaryColor, Offset(0f, center), Offset(w, center), ctx.strokePx * 1.2f)

        // Secondary upper and lower third horizon alternatives
        if (ctx.config.showSecondaryGuides) {
            drawLine(ctx.secondaryColor, Offset(0f, upperThird), Offset(w, upperThird), ctx.secondaryStrokePx, pathEffect = ctx.dashEffect)
            drawLine(ctx.secondaryColor, Offset(0f, lowerThird), Offset(w, lowerThird), ctx.secondaryStrokePx, pathEffect = ctx.dashEffect)
        }

        // Precision center horizon notch ticks
        val notch = min(w, h) * 0.035f
        drawLine(ctx.primaryColor, Offset(w * 0.5f, center - notch), Offset(w * 0.5f, center + notch), ctx.strokePx)
        drawLine(ctx.primaryColor, Offset(0f, center - notch), Offset(0f, center + notch), ctx.strokePx * 1.5f)
        drawLine(ctx.primaryColor, Offset(w, center - notch), Offset(w, center + notch), ctx.strokePx * 1.5f)

        // Side calibration ticks for vertical straightness check
        if (!ctx.isThumbnail) {
            val tickW = w * 0.028f
            for (step in 1..4) {
                val offset = h * 0.08f * step
                if (center - offset > 0f) {
                    drawLine(ctx.secondaryColor, Offset(0f, center - offset), Offset(tickW, center - offset), ctx.secondaryStrokePx)
                    drawLine(ctx.secondaryColor, Offset(w - tickW, center - offset), Offset(w, center - offset), ctx.secondaryStrokePx)
                }
                if (center + offset < h) {
                    drawLine(ctx.secondaryColor, Offset(0f, center + offset), Offset(tickW, center + offset), ctx.secondaryStrokePx)
                    drawLine(ctx.secondaryColor, Offset(w - tickW, center + offset), Offset(w, center + offset), ctx.secondaryStrokePx)
                }
            }
        }
    }
}
