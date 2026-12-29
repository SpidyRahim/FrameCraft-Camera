package com.framecraft.app.composition.overlays

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.framecraft.app.composition.models.CompositionOverlayRenderer
import com.framecraft.app.composition.models.OverlayDrawContext
import com.framecraft.app.core.utils.GeometryUtils
import kotlin.math.min

object RuleOfThirdsRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val x1 = w / 3f
        val x2 = w * 2f / 3f
        val y1 = h / 3f
        val y2 = h * 2f / 3f

        // Two vertical & two horizontal thirds lines
        drawLine(ctx.primaryColor, Offset(x1, 0f), Offset(x1, h), ctx.strokePx)
        drawLine(ctx.primaryColor, Offset(x2, 0f), Offset(x2, h), ctx.strokePx)
        drawLine(ctx.primaryColor, Offset(0f, y1), Offset(w, y1), ctx.strokePx)
        drawLine(ctx.primaryColor, Offset(0f, y2), Offset(w, y2), ctx.strokePx)

        // Subtle secondary edge calibration ticks
        if (ctx.config.showSecondaryGuides && !ctx.isThumbnail) {
            val tick = ctx.strokePx * 7f
            drawLine(ctx.secondaryColor, Offset(x1, 0f), Offset(x1, tick), ctx.secondaryStrokePx)
            drawLine(ctx.secondaryColor, Offset(x2, 0f), Offset(x2, tick), ctx.secondaryStrokePx)
            drawLine(ctx.secondaryColor, Offset(x1, h - tick), Offset(x1, h), ctx.secondaryStrokePx)
            drawLine(ctx.secondaryColor, Offset(x2, h - tick), Offset(x2, h), ctx.secondaryStrokePx)
        }

        // Four power intersection points
        if (ctx.config.showDots) {
            val pts = listOf(
                Offset(x1, y1), Offset(x2, y1),
                Offset(x1, y2), Offset(x2, y2)
            )
            pts.forEach { pt ->
                drawCircle(
                    color = ctx.primaryColor,
                    radius = ctx.dotRadiusPx,
                    center = pt
                )
                if (!ctx.isThumbnail) {
                    drawCircle(
                        color = ctx.secondaryColor,
                        radius = ctx.dotRadiusPx * 2.1f,
                        center = pt,
                        style = Stroke(width = ctx.secondaryStrokePx)
                    )
                }
            }
        }
    }
}

object CenterCompositionRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val cx = w / 2f
        val cy = h / 2f
        val arm = min(w, h) * 0.08f
        val ringR = min(w, h) * 0.14f

        // Subtle full vertical & horizontal axes
        drawLine(
            color = ctx.secondaryColor,
            start = Offset(cx, 0f),
            end = Offset(cx, h),
            strokeWidth = ctx.secondaryStrokePx,
            pathEffect = ctx.dashEffect
        )
        drawLine(
            color = ctx.secondaryColor,
            start = Offset(0f, cy),
            end = Offset(w, cy),
            strokeWidth = ctx.secondaryStrokePx,
            pathEffect = ctx.dashEffect
        )

        // Optical center circle
        if (ctx.config.showSecondaryGuides) {
            drawCircle(
                color = ctx.primaryColor,
                radius = ringR,
                center = Offset(cx, cy),
                style = Stroke(width = ctx.secondaryStrokePx)
            )
        }

        // Crisp center crosshair
        drawLine(ctx.primaryColor, Offset(cx - arm, cy), Offset(cx + arm, cy), ctx.strokePx * 1.25f, StrokeCap.Round)
        drawLine(ctx.primaryColor, Offset(cx, cy - arm), Offset(cx, cy + arm), ctx.strokePx * 1.25f, StrokeCap.Round)

        if (ctx.config.showDots) {
            drawCircle(ctx.primaryColor, radius = ctx.dotRadiusPx * 0.9f, center = Offset(cx, cy))
        }
    }
}

object SymmetryRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val cx = w / 2f
        val cy = h / 2f

        // Primary vertical symmetry axis
        drawLine(ctx.primaryColor, Offset(cx, 0f), Offset(cx, h), ctx.strokePx * 1.35f)

        // Secondary horizontal axis
        if (ctx.config.showSecondaryGuides) {
            drawLine(
                color = ctx.secondaryColor,
                start = Offset(0f, cy),
                end = Offset(w, cy),
                strokeWidth = ctx.secondaryStrokePx,
                pathEffect = ctx.dashEffect
            )

            // Mirrored reference balance ticks along both sides of the central axis
            val levels = listOf(0.2f, 0.35f, 0.5f, 0.65f, 0.8f)
            val offsets = listOf(0.16f, 0.32f)
            levels.forEach { yf ->
                val y = h * yf
                offsets.forEach { xf ->
                    val dx = w * xf
                    drawLine(ctx.secondaryColor, Offset(cx - dx, y - 5f), Offset(cx - dx, y + 5f), ctx.secondaryStrokePx)
                    drawLine(ctx.secondaryColor, Offset(cx + dx, y - 5f), Offset(cx + dx, y + 5f), ctx.secondaryStrokePx)
                }
            }
            // Mirror bracket arcs flanking center axis
            val halfSpan = min(w, h) * 0.18f
            drawLine(ctx.primaryColor, Offset(cx - halfSpan, h * 0.18f), Offset(cx + halfSpan, h * 0.18f), ctx.secondaryStrokePx)
            drawLine(ctx.primaryColor, Offset(cx - halfSpan, h * 0.82f), Offset(cx + halfSpan, h * 0.82f), ctx.secondaryStrokePx)
        }

        if (ctx.config.showDots) {
            drawCircle(ctx.primaryColor, ctx.dotRadiusPx, Offset(cx, cy))
            drawCircle(ctx.primaryColor, ctx.dotRadiusPx * 0.8f, Offset(cx, h * 0.18f))
            drawCircle(ctx.primaryColor, ctx.dotRadiusPx * 0.8f, Offset(cx, h * 0.82f))
        }
    }
}

object GoldenRatioRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val px1 = w * GeometryUtils.PHI_MINOR
        val px2 = w * GeometryUtils.PHI_MAJOR
        val py1 = h * GeometryUtils.PHI_MINOR
        val py2 = h * GeometryUtils.PHI_MAJOR

        // Phi grid lines (1 : 0.618 : 1)
        drawLine(ctx.primaryColor, Offset(px1, 0f), Offset(px1, h), ctx.strokePx)
        drawLine(ctx.primaryColor, Offset(px2, 0f), Offset(px2, h), ctx.strokePx)
        drawLine(ctx.primaryColor, Offset(0f, py1), Offset(w, py1), ctx.strokePx)
        drawLine(ctx.primaryColor, Offset(0f, py2), Offset(w, py2), ctx.strokePx)

        // Four phi intersection points
        if (ctx.config.showDots) {
            listOf(
                Offset(px1, py1), Offset(px2, py1),
                Offset(px1, py2), Offset(px2, py2)
            ).forEach { pt ->
                drawCircle(ctx.primaryColor, ctx.dotRadiusPx, pt)
            }
        }

        // True Fibonacci golden spiral constructed with recursive quarter-arcs
        if (ctx.config.showGoldenSpiral) {
            val spiralPath = buildGoldenSpiralPath(w, h)
            val orientation = ctx.config.spiralOrientation
            rotate(degrees = ctx.config.guideRotationDegrees, pivot = Offset(w / 2f, h / 2f)) {
                val scaleX = if (orientation.flipX) -1f else 1f
                val scaleY = if (orientation.flipY) -1f else 1f
                drawContext.canvas.save()
                drawContext.canvas.translate(if (scaleX < 0f) w else 0f, if (scaleY < 0f) h else 0f)
                drawContext.canvas.scale(scaleX, scaleY)
                drawPath(
                    path = spiralPath,
                    color = ctx.primaryColor,
                    style = Stroke(width = ctx.strokePx * 1.4f, cap = StrokeCap.Round)
                )
                drawContext.canvas.restore()
            }
        }
    }

    /**
     * Builds a smooth 7-iteration golden rectangle subdivision & quarter-circle spiral
     * converging into the lower-right golden eye region.
     */
    private fun buildGoldenSpiralPath(width: Float, height: Float): Path {
        val path = Path()
        var left = 0f
        var top = 0f
        var right = width
        var bottom = height

        for (step in 0 until 7) {
            val w = right - left
            val h = bottom - top
            if (w <= 2f || h <= 2f) break

            when (step % 4) {
                0 -> { // Cut square on left, arc curves bottom-left -> top-right
                    val sq = (w * GeometryUtils.PHI_MAJOR).coerceAtMost(h)
                    val cx = left + sq
                    val cy = bottom
                    val radius = sq
                    val rectTop = cy - radius
                    val rectLeft = cx - radius
                    val rectRight = cx + radius
                    val rectBottom = cy + radius
                    val arcRect = androidx.compose.ui.geometry.Rect(rectLeft, rectTop, rectRight, rectBottom)
                    if (step == 0) path.arcTo(arcRect, 180f, 90f, true) else path.arcTo(arcRect, 180f, 90f, false)
                    left += w * GeometryUtils.PHI_MAJOR
                }
                1 -> { // Cut square on top
                    val sq = (h * GeometryUtils.PHI_MAJOR).coerceAtMost(w)
                    val cx = left
                    val cy = top + sq
                    val arcRect = androidx.compose.ui.geometry.Rect(cx - sq, cy - sq, cx + sq, cy + sq)
                    path.arcTo(arcRect, 270f, 90f, false)
                    top += h * GeometryUtils.PHI_MAJOR
                }
                2 -> { // Cut square on right
                    val sq = (w * GeometryUtils.PHI_MAJOR).coerceAtMost(h)
                    val cx = right - sq
                    val cy = top
                    val arcRect = androidx.compose.ui.geometry.Rect(cx - sq, cy - sq, cx + sq, cy + sq)
                    path.arcTo(arcRect, 0f, 90f, false)
                    right -= w * GeometryUtils.PHI_MAJOR
                }
                else -> { // Cut square on bottom
                    val sq = (h * GeometryUtils.PHI_MAJOR).coerceAtMost(w)
                    val cx = right
                    val cy = bottom - sq
                    val arcRect = androidx.compose.ui.geometry.Rect(cx - sq, cy - sq, cx + sq, cy + sq)
                    path.arcTo(arcRect, 90f, 90f, false)
                    bottom -= h * GeometryUtils.PHI_MAJOR
                }
            }
        }
        return path
    }
}

object GoldenTriangleRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height
        val flipped = ((ctx.config.guideRotationDegrees.toInt() / 90) % 2) != 0

        val mainStart = if (!flipped) Offset(0f, h) else Offset(0f, 0f)
        val mainEnd = if (!flipped) Offset(w, 0f) else Offset(w, h)
        val cornerA = if (!flipped) Offset(0f, 0f) else Offset(0f, h)
        val cornerB = if (!flipped) Offset(w, h) else Offset(w, 0f)

        val footA = GeometryUtils.perpendicularFoot(
            cornerA.x, cornerA.y, mainStart.x, mainStart.y, mainEnd.x, mainEnd.y
        )
        val footB = GeometryUtils.perpendicularFoot(
            cornerB.x, cornerB.y, mainStart.x, mainStart.y, mainEnd.x, mainEnd.y
        )

        // Main corner-to-corner diagonal
        drawLine(ctx.primaryColor, mainStart, mainEnd, ctx.strokePx * 1.2f)
        // Supporting perpendicular rays from the other two corners
        drawLine(ctx.primaryColor, cornerA, Offset(footA.first, footA.second), ctx.strokePx)
        drawLine(ctx.primaryColor, cornerB, Offset(footB.first, footB.second), ctx.strokePx)

        // Subtle shaded anchor triangle to highlight dynamic focal balance
        if (ctx.config.showSecondaryGuides) {
            val fillTri = Path().apply {
                moveTo(cornerA.x, cornerA.y)
                lineTo(footA.first, footA.second)
                lineTo(mainStart.x, mainStart.y)
                close()
            }
            drawPath(fillTri, color = ctx.subtleFillColor)
        }

        if (ctx.config.showDots) {
            listOf(Offset(footA.first, footA.second), Offset(footB.first, footB.second)).forEach { pt ->
                drawCircle(ctx.primaryColor, ctx.dotRadiusPx * 1.1f, pt)
                if (!ctx.isThumbnail) {
                    drawCircle(ctx.secondaryColor, ctx.dotRadiusPx * 2.2f, pt, style = Stroke(ctx.secondaryStrokePx))
                }
            }
        }
    }
}

object DiagonalCompositionRenderer : CompositionOverlayRenderer {
    override fun DrawScope.render(ctx: OverlayDrawContext) {
        val w = ctx.width
        val h = ctx.height

        rotate(degrees = ctx.config.guideRotationDegrees, pivot = Offset(w / 2f, h / 2f)) {
            // Primary Baroque & Sinister diagonals
            drawLine(ctx.primaryColor, Offset(0f, h), Offset(w, 0f), ctx.strokePx * 1.15f)
            drawLine(ctx.primaryColor, Offset(0f, 0f), Offset(w, h), ctx.strokePx * 1.15f)

            // Reciprocal supporting diagonals (creating classic armature intersections)
            if (ctx.config.showSecondaryGuides) {
                drawLine(ctx.secondaryColor, Offset(0f, 0f), Offset(w, h / 2f), ctx.secondaryStrokePx, pathEffect = ctx.dashEffect)
                drawLine(ctx.secondaryColor, Offset(0f, h), Offset(w, h / 2f), ctx.secondaryStrokePx, pathEffect = ctx.dashEffect)
                drawLine(ctx.secondaryColor, Offset(w, 0f), Offset(0f, h / 2f), ctx.secondaryStrokePx, pathEffect = ctx.dashEffect)
                drawLine(ctx.secondaryColor, Offset(w, h), Offset(0f, h / 2f), ctx.secondaryStrokePx, pathEffect = ctx.dashEffect)
            }

            if (ctx.config.showDots) {
                // Center intersection + upper/lower reciprocal focal points
                listOf(
                    Offset(w / 2f, h / 2f),
                    Offset(w * 0.333f, h * 0.333f),
                    Offset(w * 0.666f, h * 0.333f),
                    Offset(w * 0.333f, h * 0.666f),
                    Offset(w * 0.666f, h * 0.666f)
                ).forEach { pt ->
                    drawCircle(ctx.primaryColor, ctx.dotRadiusPx * 0.9f, pt)
                }
            }
        }
    }
}
