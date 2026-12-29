package com.framecraft.app.composition.overlays

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.framecraft.app.composition.models.CompositionOverlayRenderer
import com.framecraft.app.composition.models.OverlayDrawContext
import kotlin.math.min

object NegativeSpaceRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height

        rotate(degrees = ctx.config.guideRotationDegrees, pivot = Offset(w / 2f, h / 2f)) {
            // Compact subject zone tucked in the lower-left quadrant
            val zoneW = w * 0.28f
            val zoneH = h * 0.28f
            val zoneLeft = w * 0.08f
            val zoneTop = h * 0.60f

            // Subtle breathing-room wash covering the open negative space
            drawRect(ctx.subtleFillColor, Offset(0f, 0f), Size(w, zoneTop))
            drawRect(ctx.subtleFillColor, Offset(zoneLeft + zoneW, zoneTop), Size(w - (zoneLeft + zoneW), h - zoneTop))

            // Subject placement rectangle
            drawRoundRect(
                color = ctx.primaryColor,
                topLeft = Offset(zoneLeft, zoneTop),
                size = Size(zoneW, zoneH),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(width = ctx.strokePx * 1.25f)
            )

            // Directional expansion lines radiating into the open negative space
            if (ctx.config.showSecondaryGuides) {
                val anchorX = zoneLeft + zoneW / 2f
                val anchorY = zoneTop + zoneH / 2f
                val targets = listOf(
                    Offset(w * 0.86f, h * 0.18f),
                    Offset(w * 0.86f, anchorY),
                    Offset(anchorX, h * 0.16f)
                )
                targets.forEach { target ->
                    drawLine(
                        color = ctx.secondaryColor,
                        start = Offset(anchorX, anchorY),
                        end = target,
                        strokeWidth = ctx.secondaryStrokePx,
                        pathEffect = ctx.dashEffect
                    )
                    if (ctx.config.showDots) {
                        drawCircle(ctx.secondaryColor, ctx.dotRadiusPx * 0.7f, target)
                    }
                }
            }

            if (ctx.config.showDots) {
                drawCircle(ctx.primaryColor, ctx.dotRadiusPx, Offset(zoneLeft + zoneW / 2f, zoneTop + zoneH / 2f))
            }
        }
    }
}

object RuleOfOddsRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val count = if (ctx.config.ruleOfOddsCount >= 5) 5 else 3

        val markers = if (count == 3) {
            listOf(
                Offset(w * 0.24f, h * 0.58f),
                Offset(w * 0.50f, h * 0.40f),
                Offset(w * 0.76f, h * 0.56f)
            )
        } else {
            listOf(
                Offset(w * 0.16f, h * 0.62f),
                Offset(w * 0.34f, h * 0.44f),
                Offset(w * 0.50f, h * 0.58f),
                Offset(w * 0.68f, h * 0.42f),
                Offset(w * 0.84f, h * 0.60f)
            )
        }

        // Visual flow curve connecting the odd group
        if (ctx.config.showSecondaryGuides) {
            for (i in 0 until markers.size - 1) {
                drawLine(
                    color = ctx.secondaryColor,
                    start = markers[i],
                    end = markers[i + 1],
                    strokeWidth = ctx.secondaryStrokePx,
                    pathEffect = ctx.dashEffect
                )
            }
        }

        val ringR = min(w, h) * if (count == 3) 0.085f else 0.062f
        markers.forEachIndexed { idx, pt ->
            val isHero = idx == markers.size / 2
            val r = if (isHero) ringR * 1.18f else ringR
            drawCircle(
                color = if (isHero) ctx.primaryColor else ctx.secondaryColor,
                radius = r,
                center = pt,
                style = Stroke(width = if (isHero) ctx.strokePx * 1.35f else ctx.strokePx)
            )
            if (isHero) {
                drawCircle(ctx.subtleFillColor, r, pt)
            }
            if (ctx.config.showDots) {
                drawCircle(ctx.primaryColor, ctx.dotRadiusPx * (if (isHero) 1.1f else 0.8f), pt)
            }
        }
    }
}

object RuleOfSpaceRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val rightward = ctx.config.ruleOfSpaceRightward

        rotate(degrees = ctx.config.guideRotationDegrees, pivot = Offset(w / 2f, h / 2f)) {
            val subjectX = if (rightward) w * 0.30f else w * 0.70f
            val subjectY = h * 0.48f
            val leadEdgeX = if (rightward) w * 0.90f else w * 0.10f
            val dividerX = if (rightward) w * 0.40f else w * 0.60f

            // Open directional space zone
            drawRect(
                color = ctx.subtleFillColor,
                topLeft = Offset(if (rightward) dividerX else 0f, 0f),
                size = Size(if (rightward) w - dividerX else dividerX, h)
            )

            // Vertical separation line between subject & lead room
            drawLine(
                color = ctx.primaryColor,
                start = Offset(dividerX, 0f),
                end = Offset(dividerX, h),
                strokeWidth = ctx.strokePx,
                pathEffect = ctx.dashEffect
            )

            // Subject anchor ring
            val subjectR = min(w, h) * 0.085f
            drawCircle(ctx.primaryColor, subjectR, Offset(subjectX, subjectY), style = Stroke(ctx.strokePx * 1.25f))
            if (ctx.config.showDots) {
                drawCircle(ctx.primaryColor, ctx.dotRadiusPx, Offset(subjectX, subjectY))
            }

            // Directional chevrons showing gaze / motion breathing room
            val dir = if (rightward) 1f else -1f
            val startArrow = dividerX + dir * w * 0.04f
            drawLine(ctx.primaryColor, Offset(startArrow, subjectY), Offset(leadEdgeX, subjectY), ctx.strokePx * 1.2f, StrokeCap.Round)

            val chevronCount = 3
            val step = (leadEdgeX - startArrow) / (chevronCount + 0.4f)
            val chevSize = min(w, h) * 0.038f
            for (i in 1..chevronCount) {
                val tipX = startArrow + step * i
                drawLine(
                    ctx.primaryColor,
                    Offset(tipX, subjectY),
                    Offset(tipX - dir * chevSize, subjectY - chevSize),
                    ctx.strokePx * 1.15f,
                    StrokeCap.Round
                )
                drawLine(
                    ctx.primaryColor,
                    Offset(tipX, subjectY),
                    Offset(tipX - dir * chevSize, subjectY + chevSize),
                    ctx.strokePx * 1.15f,
                    StrokeCap.Round
                )
            }
        }
    }
}

object ForegroundLayersRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val band1 = h * 0.34f // Background -> Middleground
        val band2 = h * 0.67f // Middleground -> Foreground

        // Subtle graduated atmospheric bands for depth perception
        drawRect(ctx.baseColor.copy(alpha = (ctx.config.opacity * 0.04f)), Offset(0f, 0f), Size(w, band1))
        drawRect(ctx.baseColor.copy(alpha = (ctx.config.opacity * 0.08f)), Offset(0f, band1), Size(w, band2 - band1))
        drawRect(ctx.baseColor.copy(alpha = (ctx.config.opacity * 0.13f)), Offset(0f, band2), Size(w, h - band2))

        // Crisp horizontal band dividers
        drawLine(ctx.primaryColor, Offset(0f, band1), Offset(w, band1), ctx.strokePx * 1.15f)
        drawLine(ctx.primaryColor, Offset(0f, band2), Offset(w, band2), ctx.strokePx * 1.15f)

        // Subtle depth indicator triangles along left edge (1 = Near, 2 = Mid, 3 = Far)
        if (ctx.config.showSecondaryGuides && !ctx.isThumbnail) {
            val tickX = w * 0.045f
            listOf(band1 * 0.5f, (band1 + band2) * 0.5f, (band2 + h) * 0.5f).forEachIndexed { idx, y ->
                val bars = 3 - idx
                for (b in 0 until bars) {
                    val bx = tickX + b * ctx.strokePx * 5.5f
                    drawLine(ctx.primaryColor, Offset(bx, y - 5f), Offset(bx, y + 5f), ctx.strokePx * 1.6f, StrokeCap.Round)
                }
            }
        }
    }
}

object HeadroomGuideRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val cx = w / 2f

        val crownLineY = h * 0.11f
        val eyeLineY = h * 0.30f
        val chinLineY = h * 0.48f

        val headW = min(w * 0.34f, h * 0.28f)
        val headH = chinLineY - crownLineY

        // Top headroom clearance band
        if (ctx.config.showSecondaryGuides) {
            drawRect(ctx.subtleFillColor, Offset(0f, 0f), Size(w, crownLineY))
        }

        // Crown clearance, Eye-line, and Chin guides
        drawLine(ctx.secondaryColor, Offset(0f, crownLineY), Offset(w, crownLineY), ctx.secondaryStrokePx, pathEffect = ctx.dashEffect)
        drawLine(ctx.primaryColor, Offset(0f, eyeLineY), Offset(w, eyeLineY), ctx.strokePx * 1.2f)
        drawLine(ctx.secondaryColor, Offset(0f, chinLineY), Offset(w, chinLineY), ctx.secondaryStrokePx, pathEffect = ctx.dashEffect)

        // Subtle center portrait axis
        drawLine(ctx.secondaryColor, Offset(cx, 0f), Offset(cx, h), ctx.secondaryStrokePx, pathEffect = ctx.fineDashEffect)

        // Head proportion oval guide
        drawOval(
            color = ctx.primaryColor,
            topLeft = Offset(cx - headW / 2f, crownLineY),
            size = Size(headW, headH),
            style = Stroke(width = ctx.strokePx * 1.15f)
        )

        // Shoulder width arc cues
        val shoulderTop = chinLineY + headH * 0.12f
        val shoulderW = headW * 2.15f
        drawArc(
            color = ctx.secondaryColor,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - shoulderW / 2f, shoulderTop),
            size = Size(shoulderW, h * 0.32f),
            style = Stroke(width = ctx.strokePx, pathEffect = ctx.dashEffect)
        )

        if (ctx.config.showDots) {
            val eyeSpread = headW * 0.24f
            drawCircle(ctx.primaryColor, ctx.dotRadiusPx * 0.9f, Offset(cx - eyeSpread, eyeLineY))
            drawCircle(ctx.primaryColor, ctx.dotRadiusPx * 0.9f, Offset(cx + eyeSpread, eyeLineY))
        }
    }
}
