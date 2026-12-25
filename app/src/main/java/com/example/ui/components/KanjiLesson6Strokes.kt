package com.example.ui.components

import androidx.compose.ui.geometry.Offset

/**
 * Bundled stroke-order coordinates (0..100 normalized grid) and guidance
 * for Basic Kanji Book Lesson 6 (#56 目 – #65 糸).
 * Used immediately offline/in preview; remote JSON cleanly overrides if updated.
 */
object KanjiLesson6Strokes {

  fun getStrokes(character: String): List<StrokeSegment>? = when (character) {
    "目" -> listOf(
      StrokeSegment(listOf(Offset(30f, 16f), Offset(30f, 84f)), "Left vertical side", "↓", 1),
      StrokeSegment(listOf(Offset(30f, 16f), Offset(70f, 16f), Offset(70f, 84f)), "Top & right side", "↴", 2),
      StrokeSegment(listOf(Offset(30f, 38f), Offset(70f, 38f)), "Upper inner bar", "→", 3),
      StrokeSegment(listOf(Offset(30f, 60f), Offset(70f, 60f)), "Lower inner bar", "→", 4),
      StrokeSegment(listOf(Offset(30f, 82f), Offset(70f, 82f)), "Bottom closing bar", "→", 5)
    )

    "耳" -> listOf(
      StrokeSegment(listOf(Offset(18f, 18f), Offset(82f, 18f)), "Top horizontal bar", "→", 1),
      StrokeSegment(listOf(Offset(32f, 18f), Offset(32f, 68f)), "Left vertical side", "↓", 2),
      StrokeSegment(listOf(Offset(32f, 35f), Offset(68f, 35f)), "Upper inner bar", "→", 3),
      StrokeSegment(listOf(Offset(32f, 52f), Offset(68f, 52f)), "Lower inner bar", "→", 4),
      StrokeSegment(listOf(Offset(16f, 74f), Offset(48f, 68f), Offset(80f, 62f)), "Bottom angled bar", "↗", 5),
      StrokeSegment(listOf(Offset(68f, 18f), Offset(68f, 88f)), "Right vertical pillar", "↓", 6)
    )

    "手" -> listOf(
      StrokeSegment(listOf(Offset(70f, 14f), Offset(50f, 20f), Offset(28f, 24f)), "Top sweep left", "↙", 1),
      StrokeSegment(listOf(Offset(24f, 38f), Offset(76f, 38f)), "Upper horizontal bar", "→", 2),
      StrokeSegment(listOf(Offset(14f, 56f), Offset(86f, 56f)), "Long lower bar", "→", 3),
      StrokeSegment(
        listOf(Offset(50f, 20f), Offset(52f, 46f), Offset(52f, 78f), Offset(50f, 86f), Offset(41f, 78f)),
        "Center stem & hook", "↓", 4
      )
    )

    "足" -> listOf(
      StrokeSegment(listOf(Offset(32f, 16f), Offset(36f, 38f)), "Top 口 left side", "↓", 1),
      StrokeSegment(listOf(Offset(32f, 16f), Offset(68f, 16f), Offset(64f, 38f)), "Top 口 top & right", "↴", 2),
      StrokeSegment(listOf(Offset(36f, 38f), Offset(64f, 38f)), "Top 口 close bottom", "→", 3),
      StrokeSegment(listOf(Offset(50f, 38f), Offset(50f, 78f)), "Center stem", "↓", 4),
      StrokeSegment(listOf(Offset(50f, 56f), Offset(72f, 56f)), "Short right arm", "→", 5),
      StrokeSegment(listOf(Offset(34f, 54f), Offset(26f, 72f), Offset(16f, 86f)), "Left leg sweep", "↙", 6),
      StrokeSegment(listOf(Offset(28f, 68f), Offset(50f, 78f), Offset(70f, 84f), Offset(88f, 86f)), "Right long foot sweep", "↘", 7)
    )

    "雨" -> listOf(
      StrokeSegment(listOf(Offset(20f, 18f), Offset(80f, 18f)), "Top sky bar", "→", 1),
      StrokeSegment(listOf(Offset(18f, 34f), Offset(18f, 84f)), "Left outer side", "↓", 2),
      StrokeSegment(listOf(Offset(18f, 34f), Offset(82f, 34f), Offset(82f, 82f), Offset(73f, 75f)), "Frame top, right & hook", "↴", 3),
      StrokeSegment(listOf(Offset(50f, 18f), Offset(50f, 84f)), "Center vertical spine", "↓", 4),
      StrokeSegment(listOf(Offset(28f, 46f), Offset(38f, 54f)), "Upper-left raindrop", "↘", 5),
      StrokeSegment(listOf(Offset(28f, 64f), Offset(38f, 72f)), "Lower-left raindrop", "↘", 6),
      StrokeSegment(listOf(Offset(60f, 46f), Offset(70f, 54f)), "Upper-right raindrop", "↘", 7),
      StrokeSegment(listOf(Offset(60f, 64f), Offset(70f, 72f)), "Lower-right raindrop", "↘", 8)
    )

    "竹" -> listOf(
      StrokeSegment(listOf(Offset(34f, 14f), Offset(24f, 36f), Offset(14f, 52f)), "Left top sweep", "↙", 1),
      StrokeSegment(listOf(Offset(24f, 36f), Offset(46f, 36f)), "Left horizontal bar", "→", 2),
      StrokeSegment(listOf(Offset(34f, 36f), Offset(34f, 86f)), "Left vertical stem", "↓", 3),
      StrokeSegment(listOf(Offset(68f, 14f), Offset(58f, 36f), Offset(48f, 52f)), "Right top sweep", "↙", 4),
      StrokeSegment(listOf(Offset(58f, 36f), Offset(86f, 36f)), "Right horizontal bar", "→", 5),
      StrokeSegment(listOf(Offset(72f, 36f), Offset(72f, 82f), Offset(70f, 88f), Offset(61f, 80f)), "Right stem & hook", "↓", 6)
    )

    "米" -> listOf(
      StrokeSegment(listOf(Offset(26f, 24f), Offset(36f, 36f)), "Upper-left dot", "↘", 1),
      StrokeSegment(listOf(Offset(74f, 22f), Offset(62f, 36f)), "Upper-right sweep", "↙", 2),
      StrokeSegment(listOf(Offset(16f, 48f), Offset(84f, 48f)), "Center horizontal bar", "→", 3),
      StrokeSegment(listOf(Offset(50f, 14f), Offset(50f, 88f)), "Center vertical trunk", "↓", 4),
      StrokeSegment(listOf(Offset(50f, 48f), Offset(34f, 68f), Offset(16f, 84f)), "Lower-left sweep", "↙", 5),
      StrokeSegment(listOf(Offset(50f, 48f), Offset(66f, 68f), Offset(84f, 84f)), "Lower-right sweep", "↘", 6)
    )

    "貝" -> listOf(
      StrokeSegment(listOf(Offset(28f, 16f), Offset(28f, 66f)), "Box left side", "↓", 1),
      StrokeSegment(listOf(Offset(28f, 16f), Offset(72f, 16f), Offset(72f, 66f)), "Box top & right", "↴", 2),
      StrokeSegment(listOf(Offset(28f, 32f), Offset(72f, 32f)), "Upper inner bar", "→", 3),
      StrokeSegment(listOf(Offset(28f, 49f), Offset(72f, 49f)), "Lower inner bar", "→", 4),
      StrokeSegment(listOf(Offset(28f, 66f), Offset(72f, 66f)), "Bottom closing bar", "→", 5),
      StrokeSegment(listOf(Offset(40f, 74f), Offset(28f, 82f), Offset(18f, 88f)), "Left leg sweep", "↙", 6),
      StrokeSegment(listOf(Offset(60f, 74f), Offset(72f, 82f), Offset(82f, 88f)), "Right leg sweep", "↘", 7)
    )

    "石" -> listOf(
      StrokeSegment(listOf(Offset(16f, 20f), Offset(84f, 20f)), "Top horizontal bar", "→", 1),
      StrokeSegment(listOf(Offset(46f, 20f), Offset(36f, 44f), Offset(24f, 62f), Offset(14f, 72f)), "Diagonal sweep left", "↙", 2),
      StrokeSegment(listOf(Offset(36f, 52f), Offset(36f, 84f)), "Lower 口 left side", "↓", 3),
      StrokeSegment(listOf(Offset(36f, 52f), Offset(78f, 52f), Offset(78f, 84f)), "Lower 口 top & right", "↴", 4),
      StrokeSegment(listOf(Offset(36f, 82f), Offset(78f, 82f)), "Lower 口 close bottom", "→", 5)
    )

    "糸" -> listOf(
      StrokeSegment(listOf(Offset(48f, 14f), Offset(36f, 28f), Offset(32f, 33f), Offset(48f, 32f)), "Upper coil bend", "↙", 1),
      StrokeSegment(listOf(Offset(62f, 22f), Offset(44f, 40f), Offset(28f, 54f), Offset(68f, 50f)), "Lower coil bend", "↙", 2),
      StrokeSegment(listOf(Offset(62f, 40f), Offset(74f, 56f)), "Right locking dot", "↘", 3),
      StrokeSegment(listOf(Offset(50f, 52f), Offset(50f, 88f)), "Center vertical stem", "↓", 4),
      StrokeSegment(listOf(Offset(34f, 64f), Offset(24f, 74f), Offset(18f, 82f)), "Bottom-left sweep", "↙", 5),
      StrokeSegment(listOf(Offset(66f, 64f), Offset(76f, 74f), Offset(82f, 82f)), "Bottom-right sweep", "↘", 6)
    )

    else -> null
  }

  fun getGuidance(character: String): KanjiGuidance? = when (character) {
    "目" -> KanjiGuidance(
      rule = "Draw the outer frame first, fill the two inner bars, close the bottom last",
      tips = listOf("Keep all three horizontal spaces evenly sized", "1. Left side → 2. Top & right → 3-4. Inner bars → 5. Close")
    )
    "耳" -> KanjiGuidance(
      rule = "Top bar, left side & inner bars first, rising base bar, long right pillar last",
      tips = listOf("Tilt stroke 5 slightly upward to the right", "Extend stroke 6 past the bottom angled bar")
    )
    "手" -> KanjiGuidance(
      rule = "Draw the top sweep and both horizontal bars first, then finish with the curved hooked stem",
      tips = listOf("Stroke 3 is the widest horizontal bar", "Curve stroke 4 slightly and finish with a crisp upward-left hook")
    )
    "足" -> KanjiGuidance(
      rule = "Complete top 口 (1-3), center stem & side arm (4-5), then left & long right foot (6-7)",
      tips = listOf("Keep the upper 口 compact in the top third", "Glide stroke 7 smoothly out to the bottom-right corner")
    )
    "雨" -> KanjiGuidance(
      rule = "Sky bar, window frame, center spine, then four raindrops (left top-bottom, right top-bottom)",
      tips = listOf("Draw both left raindrops (5-6) before the right raindrops (7-8)", "Keep raindrops angled evenly down-right")
    )
    "竹" -> KanjiGuidance(
      rule = "Complete the left bamboo stalk (1-3), then the taller right stalk ending in a hook (4-6)",
      tips = listOf("Keep the right stalk slightly longer with a hook at the bottom", "Start both horizontal bars from the sweep line")
    )
    "米" -> KanjiGuidance(
      rule = "Upper two grains first (1-2), then draw 木 below them (3-6)",
      tips = listOf("Keep the upper grains above the horizontal bar", "Balance left and right bottom sweeps symmetrically")
    )
    "貝" -> KanjiGuidance(
      rule = "Complete the upper 目 frame (1-5), then add two wide legs underneath (6-7)",
      tips = listOf("Steps 1-5 are identical to 目", "Keep strokes 6 and 7 separated and symmetric")
    )
    "石" -> KanjiGuidance(
      rule = "Top bar & cliff sweep first (1-2), then tuck 口 beneath the overhang (3-5)",
      tips = listOf("Start stroke 2 near the center of stroke 1", "Keep the lower 口 nested neatly inside the right half")
    )
    "糸" -> KanjiGuidance(
      rule = "Wind the two top thread loops (1-2), lock with the dot (3), then draw 小 below (4-6)",
      tips = listOf("Keep the upper coil smaller than the lower coil", "Tilt stroke 2 slightly upward as it crosses right")
    )
    else -> null
  }
}
