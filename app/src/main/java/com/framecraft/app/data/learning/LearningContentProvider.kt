package com.framecraft.app.data.learning

import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.LearningCategory
import com.framecraft.app.domain.model.LearningLesson

object LearningContentProvider {
    val lessons: List<LearningLesson> = listOf(
        // 1. COMPOSITION FUNDAMENTALS
        LearningLesson(
            id = "lesson_rule_of_thirds",
            title = "Rule of Thirds",
            category = LearningCategory.FUNDAMENTALS,
            readTimeMinutes = 3,
            relatedGuide = CompositionGuideType.RULE_OF_THIRDS,
            definition = "The frame is divided into nine equal rectangles by two vertical and two horizontal lines, creating four strong intersection points.",
            whyItWorks = "Placing the primary subject slightly off-center introduces visual balance and breathing room, allowing the eye to explore context naturally instead of stopping dead in the middle.",
            whenToUse = "Everyday travel, street candid moments, environmental portraits, and sweeping landscapes where background context supports the subject.",
            cameraPositioning = "Keep the horizon aligned on either the lower or upper third line. Place eyes, doorways, or focal silhouettes onto one of the four dots.",
            exampleUseCases = listOf(
                "A hiker perched on the bottom-left power point facing a mountain valley.",
                "A dramatic sunset sky occupying the upper two-thirds above a quiet shoreline.",
                "A café portrait with the subject's dominant eye aligned near the top-right intersection."
            ),
            commonMistakes = listOf(
                "Splitting the frame evenly 50/50 with the horizon when symmetry isn't intentional.",
                "Placing a moving subject near the edge they are walking toward.",
                "Forgetting background distractions that pull attention away from the chosen dot."
            ),
            practicalExercise = "Capture three frames of the same stationary object: centered, lower-left third, and upper-right third. Compare which conveys stronger story and mood."
        ),
        LearningLesson(
            id = "lesson_center_composition",
            title = "Center Composition",
            category = LearningCategory.FUNDAMENTALS,
            readTimeMinutes = 2,
            relatedGuide = CompositionGuideType.CENTER,
            definition = "Anchoring the dominant subject right on the optical center crosshair where horizontal and vertical axes meet.",
            whyItWorks = "Centering communicates stillness, authority, minimalism, and immediate clarity—eliminating tension so the viewer locks straight onto the subject.",
            whenToUse = "Square 1:1 compositions, minimalist still lifes, bold portraits, symmetrical tunnels, and circular architectural domes.",
            cameraPositioning = "Stand square to your subject so parallel lines stay balanced on both sides. Enable the Horizon Level indicator to prevent subtle tilt.",
            exampleUseCases = listOf(
                "A solitary coffee cup centered on a clean matte table.",
                "A direct eye-contact headshot against a neutral wall.",
                "A lone tree standing against a calm foggy sky."
            ),
            commonMistakes = listOf(
                "Being slightly off-center by accident, which looks careless rather than deliberate.",
                "Allowing cluttered objects near one border to destroy balance."
            ),
            practicalExercise = "Switch to the 1:1 aspect ratio and shoot five minimal centered subjects using negative space around each edge."
        ),
        LearningLesson(
            id = "lesson_negative_space",
            title = "Negative Space",
            category = LearningCategory.FUNDAMENTALS,
            readTimeMinutes = 3,
            relatedGuide = CompositionGuideType.NEGATIVE_SPACE,
            definition = "Using generous empty or low-detail areas (sky, wall, mist, shadow, water) around a compact subject to give the photograph calm breathing room.",
            whyItWorks = "Simplifying the visual field forces instant focus on the subject while evoking solitude, scale, and refined editorial polish.",
            whenToUse = "Minimalist scenes, product studies, quiet travel moments, foggy mornings, and dramatic shadows.",
            cameraPositioning = "Step back or zoom out slightly, lower your angle to isolate the subject against plain sky, or use a clean shaded wall as backdrop.",
            exampleUseCases = listOf(
                "A lone sailboat tucked inside the lower corner of an expansive calm ocean.",
                "A cyclist crossing in front of a massive sunlit plaster wall."
            ),
            commonMistakes = listOf(
                "Leaving distracting cables, bins, or bright highlights inside the empty zone.",
                "Making the subject so tiny that it disappears on mobile screens."
            ),
            practicalExercise = "Find one bold textured wall and compose a subject occupying less than 15% of the frame."
        ),

        // 2. PERSPECTIVE & CAMERA ANGLES
        LearningLesson(
            id = "lesson_leading_lines",
            title = "Leading Lines",
            category = LearningCategory.PERSPECTIVE,
            readTimeMinutes = 3,
            relatedGuide = CompositionGuideType.LEADING_LINES,
            definition = "Real-world lines—roads, stairs, fences, railings, rivers, or cast shadows—that direct the viewer's eye through the frame toward the subject.",
            whyItWorks = "Lines convert a flat two-dimensional photo into a guided journey, pulling viewers physically into the scene.",
            whenToUse = "Roads, bridges, train tracks (safely from platforms), walkways, tree-lined alleys, and architectural staircases.",
            cameraPositioning = "Lower your phone closer to the leading surface to exaggerate convergence and depth.",
            exampleUseCases = listOf(
                "A pier railing leading toward a lighthouse on the upper third.",
                "Sidewalk curb lines converging on a pedestrian crossing a shaft of sunlight."
            ),
            commonMistakes = listOf(
                "Lines pointing out of the frame rather than toward a meaningful endpoint.",
                "Starting strong lines behind distracting foreground clutter."
            ),
            practicalExercise = "Shoot a corridor or footpath from eye level, then crouch to knee height and observe how much deeper the leading lines feel."
        ),
        LearningLesson(
            id = "lesson_vanishing_point",
            title = "Vanishing Point Perspective",
            category = LearningCategory.PERSPECTIVE,
            readTimeMinutes = 4,
            relatedGuide = CompositionGuideType.VANISHING_POINT,
            definition = "The optical point where parallel lines appear to converge in the distance under 1-point, 2-point, or 3-point perspective.",
            whyItWorks = "Aligning real-world geometry with perspective rays maximizes perceived depth and architectural order.",
            whenToUse = "Long streets, arcades, subway platforms, skyscraper canyons, and corner building facades.",
            cameraPositioning = "Drag the adjustable vanishing point directly onto where your real-world lines meet, then tilt carefully until rays lock cleanly along edges.",
            exampleUseCases = listOf(
                "1-point perspective down the center of an empty tree-lined boulevard.",
                "2-point perspective standing across from a modern glass building corner."
            ),
            commonMistakes = listOf(
                "Unintentional Dutch tilt that undermines geometric precision.",
                "Standing too far off-axis for a 1-point symmetrical shot."
            ),
            practicalExercise = "Switch between 1-Point and 2-Point modes in FrameCraft and align a building facade corner with each guide."
        ),

        // 3. LIGHTING FUNDAMENTALS
        LearningLesson(
            id = "lesson_directional_light",
            title = "Directional Light & Contrast",
            category = LearningCategory.LIGHTING,
            readTimeMinutes = 4,
            relatedGuide = CompositionGuideType.NEGATIVE_SPACE,
            definition = "Understanding how front, side, and back lighting sculpt texture, cast shadows, and establish mood before adjusting composition.",
            whyItWorks = "Light reveals depth. Side light carves texture and dimension; backlight creates glowing silhouettes; soft diffused light flatters skin tones.",
            whenToUse = "Every single photograph—choose light direction first, then refine composition around the strongest light pocket.",
            cameraPositioning = "Tap to focus on the brightest key subject and slide Exposure Compensation (EV) down slightly (-0.3 to -1.0 EV) to protect rich highlights.",
            exampleUseCases = listOf(
                "Late-afternoon side light casting crisp long shadows across cobblestone streets.",
                "Window light at 45° illuminating one side of a portrait while letting the opposite cheek fall gently into shadow."
            ),
            commonMistakes = listOf(
                "Blowing out white clouds or bright skin highlights by leaving exposure too high.",
                "Shooting directly under harsh midday overhead sun without seeking open shade."
            ),
            practicalExercise = "Photograph the same subject near a window while tapping exposure on both the highlight side and shadow side at -0.7 EV and +0.3 EV."
        ),

        // 4. ADVANCED COMPOSITION
        LearningLesson(
            id = "lesson_golden_ratio",
            title = "Golden Ratio & Fibonacci Spiral",
            category = LearningCategory.ADVANCED,
            readTimeMinutes = 4,
            relatedGuide = CompositionGuideType.GOLDEN_RATIO,
            definition = "Dividing the frame using phi (1:1.618 ≈ 38.2% / 61.8%) paired with a logarithmic spiral that winds organically into a single focal eye.",
            whyItWorks = "Compared to Rule of Thirds, the tighter central band creates graceful, harmonious flow seen across classical painting and nature.",
            whenToUse = "Curving staircases, botanical close-ups, sweeping coastlines, editorial portraits, and fine-art still lifes.",
            cameraPositioning = "Flip the spiral orientation inside FrameCraft's Customize panel until the curve cradles your scene's natural arc.",
            exampleUseCases = listOf(
                "A spiral staircase curving inward to a person standing near the eye of the coil.",
                "A curling ocean wave wrapping naturally toward a lone surfer."
            ),
            commonMistakes = listOf(
                "Forcing straight rigid geometry into a spiral that fights natural scene flow.",
                "Leaving the tightest curve pointing at an empty corner instead of the hero detail."
            ),
            practicalExercise = "Find a curved road, handrail, or tree branch and test all four spiral orientations to match its flow."
        ),
        LearningLesson(
            id = "lesson_golden_triangle",
            title = "Golden Triangle",
            category = LearningCategory.ADVANCED,
            readTimeMinutes = 3,
            relatedGuide = CompositionGuideType.GOLDEN_TRIANGLE,
            definition = "A main diagonal running corner-to-corner intersected by two perpendicular rays drawn from the remaining corners.",
            whyItWorks = "Produces energetic dynamic balance that anchors sloped lines—mountains, stairs, bodies in motion—without feeling chaotic.",
            whenToUse = "Action sports, tilted architectural roofs, diagonal shadows, dramatic portraits, and mountain ridges.",
            cameraPositioning = "Align your dominant diagonal slope with the main corner line and place the focal point near either perpendicular intersection.",
            exampleUseCases = listOf(
                "A skateboarder soaring along the upper diagonal while the ramp aligns below.",
                "A dramatic alpine ridge dividing sunlit snow from moody blue shadows."
            ),
            commonMistakes = listOf(
                "Placing two competing bright highlights in opposite minor triangles."
            ),
            practicalExercise = "Photograph a staircase from the side so the handrail follows the main Golden Triangle diagonal."
        ),
        LearningLesson(
            id = "lesson_diagonal",
            title = "Diagonal Composition",
            category = LearningCategory.ADVANCED,
            readTimeMinutes = 3,
            relatedGuide = CompositionGuideType.DIAGONAL,
            definition = "Structuring dominant visual elements along crossing diagonal axes to impart speed, rhythm, and depth.",
            whyItWorks = "Horizontal lines feel restful and verticals feel rigid; diagonals create kinetic movement that wakes up a static frame.",
            whenToUse = "Rainy streets, bridges, crowded crosswalks, dramatic architecture, and expressive hand/body gestures.",
            cameraPositioning = "Step slightly to the side of your subject so flat parallel planes angle dynamically across the frame.",
            exampleUseCases = listOf(
                "Rows of street lamps angling away from the foreground corner.",
                "Shadow stripes cutting diagonally across a quiet stairwell."
            ),
            commonMistakes = listOf(
                "Tilting the entire camera carelessly instead of finding real diagonal lines inside a level frame."
            ),
            practicalExercise = "Keep the Horizon Level indicator green while hunting for natural diagonal shapes inside your frame."
        ),
        LearningLesson(
            id = "lesson_rule_of_odds",
            title = "Rule of Odds",
            category = LearningCategory.ADVANCED,
            readTimeMinutes = 2,
            relatedGuide = CompositionGuideType.RULE_OF_ODDS,
            definition = "Grouping an odd number of similar subjects (typically 3 or 5) instead of an even pair.",
            whyItWorks = "Even numbers pair off neatly and feel static; odd numbers naturally anchor one central focal subject surrounded by balanced companions.",
            whenToUse = "Food photography, street lanterns, ceramic vases, group candid frames, and repeating architectural columns.",
            cameraPositioning = "Toggle between 3-point and 5-point markers in FrameCraft's Customize panel and walk laterally until subjects separate cleanly without overlapping.",
            exampleUseCases = listOf(
                "Three espresso cups staggered on a textured stone countertop.",
                "Five distant pedestrians spaced cleanly across a misty promenade."
            ),
            commonMistakes = listOf(
                "Merging two subjects awkwardly behind each other so the viewer reads an even count."
            ),
            practicalExercise = "Arrange three everyday objects in a shallow triangle and photograph them from slightly above."
        ),

        // 5. PORTRAIT PHOTOGRAPHY
        LearningLesson(
            id = "lesson_headroom",
            title = "Headroom & Eye-Line Framing",
            category = LearningCategory.PORTRAIT,
            readTimeMinutes = 3,
            relatedGuide = CompositionGuideType.HEADROOM,
            definition = "Managing the vertical gap between the top of a subject's head and the upper frame border while keeping eyes anchored near the upper third.",
            whyItWorks = "Too much headroom shrinks the subject awkwardly into the bottom half; balanced headroom creates immediate intimacy and professional poise.",
            whenToUse = "Close-ups, headshots, waist-up editorial portraits, video-call framing, and candid street portraits.",
            cameraPositioning = "Align your subject's eyes with the horizontal eye-line marker and rest the crown lightly inside the headroom clearance band.",
            exampleUseCases = listOf(
                "Environmental headshots with clean separation between hair and upper edge.",
                "Self-portraits on the front camera using balanced upper-third eye placement."
            ),
            commonMistakes = listOf(
                "Placing eyes dead center with vast empty ceiling space overhead.",
                "Cropping awkwardly directly across the neck, wrist, or ankle joints."
            ),
            practicalExercise = "Enable optional Face Detection alongside the Headroom guide and compare eye alignment on three portraits."
        ),
        LearningLesson(
            id = "lesson_rule_of_space",
            title = "Rule of Space (Lead Room)",
            category = LearningCategory.PORTRAIT,
            readTimeMinutes = 3,
            relatedGuide = CompositionGuideType.RULE_OF_SPACE,
            definition = "Placing generous open space ahead of where a portrait subject is looking or where a vehicle, bird, or runner is heading.",
            whyItWorks = "Lead room gives the viewer's imagination somewhere to travel next, eliminating the cramped feeling of hitting the frame wall.",
            whenToUse = "Side-profile portraits, joggers, cyclists, passing cars, boats, and street moments in motion.",
            cameraPositioning = "Tap the flip-direction option in FrameCraft to match left-to-right or right-to-left motion, placing your subject's back closer to the rear edge.",
            exampleUseCases = listOf(
                "A violinist looking off to the right with two-thirds open warm space ahead.",
                "A cyclist entering the left third moving cleanly across an open plaza."
            ),
            commonMistakes = listOf(
                "Pinning a sprinting subject right against the border they are moving toward (unless intentionally creating tension)."
            ),
            practicalExercise = "Capture a passing pedestrian or car with open space ahead of motion vs. behind motion, then compare the storytelling tension."
        ),

        // 6. LANDSCAPE PHOTOGRAPHY
        LearningLesson(
            id = "lesson_horizon_guide",
            title = "Horizon Placement & Leveling",
            category = LearningCategory.LANDSCAPE,
            readTimeMinutes = 2,
            relatedGuide = CompositionGuideType.HORIZON,
            definition = "Keeping the Earth's horizon strictly level and deliberately positioning it on the lower third, upper third, or centered for reflections.",
            whyItWorks = "Even a 1.5° tilt introduces subconscious unease in oceans, deserts, and skylines. Choosing high vs. low horizon immediately communicates what matters most.",
            whenToUse = "Oceans, mountains, open plains, rooftops, and mirror-calm lake reflections.",
            cameraPositioning = "Keep the Horizon Level sensor green before pressing the shutter. Drop the horizon to the lower third for dramatic clouds, or raise it to the upper third for textured foreground terrain.",
            exampleUseCases = listOf(
                "Stormy sunset clouds filling two-thirds above a dark ocean ridge.",
                "Wildflower meadows spanning two-thirds below a crisp blue ridge line."
            ),
            commonMistakes = listOf(
                "Letting a distant sea tilt slightly down toward one edge.",
                "Using a 50/50 split horizon when there is no mirror reflection."
            ),
            practicalExercise = "Turn on the Horizon Guide and Horizon Level indicator, then shoot one skyline with a low horizon and one with a high horizon."
        ),
        LearningLesson(
            id = "lesson_foreground_layers",
            title = "Foreground, Middleground & Background",
            category = LearningCategory.LANDSCAPE,
            readTimeMinutes = 4,
            relatedGuide = CompositionGuideType.FOREGROUND_LAYERS,
            definition = "Stacking three distinct distance planes—near anchor detail, mid-scene subject, and distant atmospheric backdrop—within one photograph.",
            whyItWorks = "Layered depth prevents wide scenes from looking flat and gives viewers a tactile sense of stepping directly into the environment.",
            whenToUse = "Travel vistas, coastal cliffs, forests, busy street markets, and documentary storytelling.",
            cameraPositioning = "Get physically closer to an interesting near element (rocks, wildflowers, archway, table edge) so it fills the lower depth band without blocking the middle subject.",
            exampleUseCases = listOf(
                "Wet tidepool stones in the foreground, breaking waves in the middle, distant sea stacks behind.",
                "Warm lantern overhang near the camera, bustling street stall in the center, twilight skyline behind."
            ),
            commonMistakes = listOf(
                "Letting the foreground become so large and bright that it overpowers the true subject."
            ),
            practicalExercise = "Walk until you find three distinct distance layers and frame one anchor inside each horizontal zone."
        ),

        // 7. STREET PHOTOGRAPHY
        LearningLesson(
            id = "lesson_frame_within_frame",
            title = "Frame Within a Frame",
            category = LearningCategory.STREET,
            readTimeMinutes = 3,
            relatedGuide = CompositionGuideType.FRAME_WITHIN_FRAME,
            definition = "Using natural architectural or environmental borders—doorways, arches, windows, mirrors, or overhanging branches—to surround your primary subject.",
            whyItWorks = "Secondary inner borders hide clutter around frame edges, create immediate voyeuristic depth, and funnel attention squarely onto the subject.",
            whenToUse = "Historic alleyways, cafés, train windows, underpasses, balconies, and crowded street scenes.",
            cameraPositioning = "Use the Street or Travel preset and adjust step distance so the natural opening aligns cleanly inside the inner framing guide.",
            exampleUseCases = listOf(
                "Waiting patiently for a silhouette to walk through a sunlit archway.",
                "Shooting across a café window frame to isolate a quiet reader indoors."
            ),
            commonMistakes = listOf(
                "Exposing for the bright doorway exterior so the framing silhouette turns muddy rather than crisp dark or cleanly lit."
            ),
            practicalExercise = "Find one doorway or window shadow, expose for the bright opening beyond it, and wait for a subject to enter the inner rectangle."
        ),

        // 8. ARCHITECTURE PHOTOGRAPHY
        LearningLesson(
            id = "lesson_symmetry",
            title = "Architectural Symmetry",
            category = LearningCategory.ARCHITECTURE,
            readTimeMinutes = 3,
            relatedGuide = CompositionGuideType.SYMMETRY,
            definition = "Mirroring shapes, tones, columns, or reflections evenly across a central vertical or horizontal axis.",
            whyItWorks = "Human perception rewards visual order; precise symmetry feels monumental, calm, and unmistakably intentional.",
            whenToUse = "Cathedrals, metro stations, museum halls, bridges, spiral atriums, and puddle reflections.",
            cameraPositioning = "Use your phone's exact midline! Even a few centimeters left or right breaks symmetrical geometry. Verify with both the Symmetry guide and Horizon Level.",
            exampleUseCases = listOf(
                "A quiet station platform reflected crisply in rainwater.",
                "A symmetrical grand staircase centered beneath a skylight."
            ),
            commonMistakes = listOf(
                "Standing slightly off-center or tilting upward carelessly so verticals lean unpredictably."
            ),
            practicalExercise = "Activate the Architecture preset and align one building entrance or corridor symmetrically down the exact center axis."
        )
    )

    fun lessonsForCategory(category: LearningCategory): List<LearningLesson> =
        lessons.filter { it.category == category }

    fun lessonById(id: String): LearningLesson? =
        lessons.firstOrNull { it.id == id }

    fun lessonForGuide(guide: CompositionGuideType): LearningLesson? =
        lessons.firstOrNull { it.relatedGuide == guide }
}
