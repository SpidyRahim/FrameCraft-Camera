package com.framecraft.app.domain.usecase

import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.DetectedFaceBox
import com.framecraft.app.domain.model.DetectedObjectBox
import com.framecraft.app.domain.model.NormalizedRect
import kotlin.math.hypot

/**
 * Evaluates gentle visual alignment hints relative to active composition power points.
 * Deliberately framed as visual guidance rather than artistic judgment.
 */
class EvaluateSmartAlignmentUseCase {

    data class Point(val x: Float, val y: Float)

    fun powerPointsFor(guides: Set<CompositionGuideType>): List<Point> {
        val primary = guides.firstOrNull() ?: CompositionGuideType.RULE_OF_THIRDS
        return when (primary) {
            CompositionGuideType.GOLDEN_RATIO -> {
                val a = 0.382f
                val b = 0.618f
                listOf(Point(a, a), Point(b, a), Point(a, b), Point(b, b))
            }
            CompositionGuideType.CENTER,
            CompositionGuideType.SYMMETRY -> listOf(Point(0.5f, 0.5f))
            CompositionGuideType.HEADROOM -> listOf(Point(0.5f, 0.33f))
            else -> {
                val a = 1f / 3f
                val b = 2f / 3f
                listOf(Point(a, a), Point(b, a), Point(a, b), Point(b, b))
            }
        }
    }

    fun evaluateFaces(
        faces: List<DetectedFaceBox>,
        activeGuides: Set<CompositionGuideType>,
        threshold: Float = 0.11f
    ): Pair<List<DetectedFaceBox>, String?> {
        if (faces.isEmpty()) return emptyList<DetectedFaceBox>() to null
        val points = powerPointsFor(activeGuides)
        val evaluated = faces.map { face ->
            val eyeAnchorY = face.bounds.top + face.bounds.height * 0.38f
            val near = points.any { p -> hypot(face.bounds.centerX - p.x, eyeAnchorY - p.y) <= threshold }
            face.copy(nearPowerPoint = near)
        }
        val alignedCount = evaluated.count { it.nearPowerPoint }
        val hint = if (alignedCount > 0) {
            "Face aligned near guide point"
        } else {
            val primary = evaluated.first().bounds
            directionHint(primary, points)
        }
        return evaluated to hint
    }

    fun evaluateObjects(
        objects: List<DetectedObjectBox>,
        activeGuides: Set<CompositionGuideType>,
        threshold: Float = 0.13f
    ): Pair<List<DetectedObjectBox>, String?> {
        if (objects.isEmpty()) return emptyList<DetectedObjectBox>() to null
        val points = powerPointsFor(activeGuides)
        val evaluated = objects.map { obj ->
            val near = points.any { p ->
                hypot(obj.bounds.centerX - p.x, obj.bounds.centerY - p.y) <= threshold
            }
            obj.copy(nearPowerPoint = near)
        }
        val aligned = evaluated.any { it.nearPowerPoint }
        val hint = if (aligned) {
            "Subject near guide intersection"
        } else {
            "Shift slightly toward a guide point"
        }
        return evaluated to hint
    }

    private fun directionHint(bounds: NormalizedRect, points: List<Point>): String {
        val eyeY = bounds.top + bounds.height * 0.38f
        val nearest = points.minByOrNull { hypot(bounds.centerX - it.x, eyeY - it.y) }
            ?: return "Frame face near a guide point"
        val dx = nearest.x - bounds.centerX
        val dy = nearest.y - eyeY
        return when {
            kotlin.math.abs(dx) > kotlin.math.abs(dy) ->
                if (dx > 0) "Move frame slightly left" else "Move frame slightly right"
            else ->
                if (dy > 0) "Tilt slightly upward" else "Tilt slightly downward"
        }
    }
}
