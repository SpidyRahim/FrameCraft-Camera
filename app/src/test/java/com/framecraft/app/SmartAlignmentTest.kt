package com.framecraft.app

import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.DetectedFaceBox
import com.framecraft.app.domain.model.NormalizedRect
import com.framecraft.app.domain.usecase.EvaluateSmartAlignmentUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartAlignmentTest {
    private val useCase = EvaluateSmartAlignmentUseCase()

    @Test
    fun faceNearUpperLeftThirdMarksAligned() {
        val face = DetectedFaceBox(
            trackingId = 1,
            bounds = NormalizedRect(left = 0.25f, top = 0.25f, right = 0.42f, bottom = 0.47f)
        )
        val (result, hint) = useCase.evaluateFaces(
            faces = listOf(face),
            activeGuides = setOf(CompositionGuideType.RULE_OF_THIRDS)
        )
        assertEquals(1, result.size)
        assertTrue(result.first().nearPowerPoint)
        assertEquals("Face aligned near guide point", hint)
    }

    @Test
    fun goldenRatioReturnsFourPhiPoints() {
        val points = useCase.powerPointsFor(setOf(CompositionGuideType.GOLDEN_RATIO))
        assertEquals(4, points.size)
        assertEquals(0.382f, points.first().x, 0.001f)
        assertEquals(0.618f, points.last().y, 0.001f)
    }
}
