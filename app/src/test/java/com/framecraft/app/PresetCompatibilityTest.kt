package com.framecraft.app

import com.framecraft.app.data.presets.BuiltInPresets
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.usecase.ResolveActiveGuidesUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetCompatibilityTest {
    private val resolver = ResolveActiveGuidesUseCase()

    @Test
    fun allBuiltInPresetsAreUniqueAndValid() {
        assertEquals(6, BuiltInPresets.all.size)
        val uniqueIds = BuiltInPresets.all.map { it.id }.toSet()
        assertEquals(6, uniqueIds.size)
        BuiltInPresets.all.forEach { preset ->
            assertTrue(preset.isBuiltIn)
            assertTrue(preset.guides.isNotEmpty())
            assertTrue(preset.guides.size <= 4)
        }
    }

    @Test
    fun togglingLastRemainingGuideKeepsAtLeastOneActive() {
        val single = setOf(CompositionGuideType.RULE_OF_THIRDS)
        val next = resolver.toggleGuide(single, CompositionGuideType.RULE_OF_THIRDS, allowMultiple = true)
        assertEquals(single, next)
    }

    @Test
    fun multiStackingCapsAtFourGuides() {
        var guides = setOf(
            CompositionGuideType.RULE_OF_THIRDS,
            CompositionGuideType.HORIZON,
            CompositionGuideType.LEADING_LINES,
            CompositionGuideType.HEADROOM
        )
        guides = resolver.toggleGuide(guides, CompositionGuideType.SYMMETRY, allowMultiple = true)
        assertEquals(4, guides.size)
        assertTrue(guides.contains(CompositionGuideType.SYMMETRY))
        assertFalse(guides.contains(CompositionGuideType.RULE_OF_THIRDS))
    }
}
