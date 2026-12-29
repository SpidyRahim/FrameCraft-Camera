package com.framecraft.app

import com.framecraft.app.core.utils.GeometryUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class CompositionGeometryTest {

    @Test
    fun goldenRatioConstantsSumToOne() {
        assertEquals(1f, GeometryUtils.PHI_MINOR + GeometryUtils.PHI_MAJOR, 0.0001f)
        assertEquals(0.382f, GeometryUtils.PHI_MINOR, 0.001f)
        assertEquals(0.618f, GeometryUtils.PHI_MAJOR, 0.001f)
    }

    @Test
    fun perpendicularFootIsOrthogonal() {
        // Diagonal from (0,100) to (100,0); foot from (0,0) should be (50,50)
        val (fx, fy) = GeometryUtils.perpendicularFoot(
            px = 0f, py = 0f,
            ax = 0f, ay = 100f,
            bx = 100f, by = 0f
        )
        assertEquals(50f, fx, 0.01f)
        assertEquals(50f, fy, 0.01f)
    }

    @Test
    fun rotatePointNinetyDegreesClockwise() {
        val (rx, ry) = GeometryUtils.rotatePoint(px = 1f, py = 0.5f, cx = 0.5f, cy = 0.5f, degrees = 90f)
        assertEquals(0.5f, rx, 0.001f)
        assertEquals(1.0f, ry, 0.001f)
    }
}
