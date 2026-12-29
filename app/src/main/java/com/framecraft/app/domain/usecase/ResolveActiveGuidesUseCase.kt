package com.framecraft.app.domain.usecase

import com.framecraft.app.domain.model.CompositionGuideType

/**
 * Manages compatible multi-overlay stacking so users can combine complementary
 * guides (e.g., Rule of Thirds + Horizon + Headroom) without illegible clutter.
 */
class ResolveActiveGuidesUseCase {

    fun toggleGuide(
        current: Set<CompositionGuideType>,
        guide: CompositionGuideType,
        allowMultiple: Boolean = true
    ): Set<CompositionGuideType> {
        if (!allowMultiple) return setOf(guide)
        return if (current.contains(guide)) {
            if (current.size == 1) current else current - guide
        } else {
            // Keep up to 4 simultaneous overlays for clarity on mobile screens.
            val next = if (current.size >= 4) {
                current.drop(1).toSet() + guide
            } else {
                current + guide
            }
            next
        }
    }

    fun selectSingle(guide: CompositionGuideType): Set<CompositionGuideType> = setOf(guide)

    fun applyPreset(guides: List<CompositionGuideType>): Set<CompositionGuideType> =
        guides.take(4).toSet().ifEmpty { setOf(CompositionGuideType.RULE_OF_THIRDS) }
}
