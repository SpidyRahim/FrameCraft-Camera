package com.framecraft.app.core.utils

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object GeometryUtils {
    const val PHI = 1.61803398875f
    const val PHI_MINOR = 1f / (1f + PHI)       // ~0.381966f
    const val PHI_MAJOR = 1f - PHI_MINOR         // ~0.618034f

    fun clamp01(value: Float): Float = value.coerceIn(0f, 1f)

    fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float =
        hypot(x2 - x1, y2 - y1)

    /**
     * Rotates a normalized point (px, py) around center (cx, cy) by degrees clockwise.
     */
    fun rotatePoint(
        px: Float,
        py: Float,
        cx: Float,
        cy: Float,
        degrees: Float
    ): Pair<Float, Float> {
        if (degrees == 0f) return px to py
        val rad = Math.toRadians(degrees.toDouble())
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()
        val dx = px - cx
        val dy = py - cy
        return (cx + dx * cosA - dy * sinA) to (cy + dx * sinA + dy * cosA)
    }

    /**
     * Computes foot of the perpendicular from point (px, py) onto line through (ax, ay) -> (bx, by).
     */
    fun perpendicularFoot(
        px: Float,
        py: Float,
        ax: Float,
        ay: Float,
        bx: Float,
        by: Float
    ): Pair<Float, Float> {
        val abx = bx - ax
        val aby = by - ay
        val denom = abx * abx + aby * aby
        if (denom <= 1e-6f) return ax to ay
        val t = ((px - ax) * abx + (py - ay) * aby) / denom
        return (ax + t * abx) to (ay + t * aby)
    }
}
