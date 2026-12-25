package com.example.data

/**
 * Bundled Basic Kanji Book Lesson 6 (#56 目 – #65 糸) from user-provided CSV.
 * Matches CSV readings and examples verbatim with no lesson subtitle.
 */
object KanjiLesson6Data {

  val lesson6Kanji: List<Kanji> = listOf(
    Kanji(
      number = 56,
      character = "目",
      meaning = "Eye · Item",
      level = "N5",
      kunReadings = listOf("め"),
      onReadings = listOf("モク"),
      onReadingsDisplay = listOf("もく"),
      strokeCount = 5,
      strokeDescriptions = listOf(
        "1. Left vertical side top to bottom",
        "2. Top bar across and right vertical side down",
        "3. Upper inner horizontal bar",
        "4. Lower inner horizontal bar",
        "5. Bottom closing horizontal bar"
      )
    ),
    Kanji(
      number = 57,
      character = "耳",
      meaning = "Ear",
      level = "N5",
      kunReadings = listOf("みみ"),
      onReadings = listOf("ジ"),
      onReadingsDisplay = listOf("じ"),
      strokeCount = 6,
      strokeDescriptions = listOf(
        "1. Wide top horizontal bar",
        "2. Left vertical side down",
        "3. Upper inner horizontal bar",
        "4. Lower inner horizontal bar",
        "5. Bottom angled bar sweeping up-right",
        "6. Long right vertical pillar through bottom bar"
      )
    ),
    Kanji(
      number = 58,
      character = "手",
      meaning = "Hand",
      level = "N5",
      kunReadings = listOf("て", "た"),
      onReadings = listOf("ズ"),
      onReadingsDisplay = listOf("ず"),
      strokeCount = 4,
      strokeDescriptions = listOf(
        "1. Top short sweep from right to left",
        "2. Middle shorter horizontal bar",
        "3. Wide lower horizontal bar",
        "4. Center curved vertical stem with bottom-left hook"
      )
    ),
    Kanji(
      number = 59,
      character = "足",
      meaning = "Leg · Pair · Suffice",
      level = "N5",
      kunReadings = listOf("あし", "た-りる"),
      onReadings = emptyList(),
      onReadingsDisplay = emptyList(),
      strokeCount = 7,
      strokeDescriptions = listOf(
        "1. Top 口: left side slanted slightly inward",
        "2. Top 口: top bar and right side down",
        "3. Top 口: bottom closing bar",
        "4. Center vertical stem straight down",
        "5. Short horizontal arm to the right",
        "6. Left short curved sweep downward",
        "7. Long sweeping right leg from left to right"
      )
    ),
    Kanji(
      number = 60,
      character = "雨",
      meaning = "Rain",
      level = "N5",
      kunReadings = listOf("あめ"),
      onReadings = listOf("ウ"),
      onReadingsDisplay = listOf("う"),
      strokeCount = 8,
      strokeDescriptions = listOf(
        "1. Top horizontal sky bar",
        "2. Left vertical outer frame",
        "3. Upper frame bar, right pillar & bottom hook",
        "4. Center vertical spine down",
        "5. Upper-left raindrop",
        "6. Lower-left raindrop",
        "7. Upper-right raindrop",
        "8. Lower-right raindrop"
      )
    ),
    Kanji(
      number = 61,
      character = "竹",
      meaning = "Bamboo",
      level = "N5",
      kunReadings = listOf("たけ"),
      onReadings = emptyList(),
      onReadingsDisplay = emptyList(),
      strokeCount = 6,
      strokeDescriptions = listOf(
        "1. Left half: diagonal sweep down-left",
        "2. Left half: short horizontal branch",
        "3. Left half: vertical stem straight down",
        "4. Right half: diagonal sweep down-left",
        "5. Right half: short horizontal branch",
        "6. Right half: vertical stem with bottom-left hook"
      )
    ),
    Kanji(
      number = 62,
      character = "米",
      meaning = "Rice · (For America)",
      level = "N5",
      kunReadings = listOf("こめ"),
      onReadings = listOf("ベイ"),
      onReadingsDisplay = listOf("べい"),
      strokeCount = 6,
      strokeDescriptions = listOf(
        "1. Upper-left short angled stroke",
        "2. Upper-right short diagonal sweep",
        "3. Wide center horizontal bar",
        "4. Center vertical trunk top to bottom",
        "5. Lower-left curved sweep",
        "6. Lower-right curved sweep"
      )
    ),
    Kanji(
      number = 63,
      character = "貝",
      meaning = "Shellfish",
      level = "N5",
      kunReadings = listOf("かい"),
      onReadings = emptyList(),
      onReadingsDisplay = emptyList(),
      strokeCount = 7,
      strokeDescriptions = listOf(
        "1. Box left vertical side",
        "2. Box top bar and right vertical side",
        "3. Box upper inner bar",
        "4. Box lower inner bar",
        "5. Box bottom closing bar",
        "6. Lower-left sweeping leg",
        "7. Lower-right angled leg"
      )
    ),
    Kanji(
      number = 64,
      character = "石",
      meaning = "Stone",
      level = "N5",
      kunReadings = listOf("いし"),
      onReadings = listOf("セキ"),
      onReadingsDisplay = listOf("せき"),
      strokeCount = 5,
      strokeDescriptions = listOf(
        "1. Wide top horizontal bar",
        "2. Long curved diagonal sweep down-left",
        "3. Lower 口: left vertical side",
        "4. Lower 口: top bar and right vertical side",
        "5. Lower 口: bottom closing bar"
      )
    ),
    Kanji(
      number = 65,
      character = "糸",
      meaning = "Thread · String",
      level = "N5",
      kunReadings = listOf("いと"),
      onReadings = emptyList(),
      onReadingsDisplay = emptyList(),
      strokeCount = 6,
      strokeDescriptions = listOf(
        "1. Upper angled coil down-left then across",
        "2. Lower wider coil down-left then across",
        "3. Small right locking dot downward",
        "4. Center vertical stem straight down",
        "5. Lower-left short sweeping stroke",
        "6. Lower-right short dot/sweep"
      )
    )
  )

  val lesson6Vocabulary: List<Vocabulary> = listOf(
    Vocabulary(56, "目", "め", "an eye"),
    Vocabulary(56, "目上", "め・うえ", "one’s superiors"),
    Vocabulary(56, "目次", "もく・じ", "a table of contents"),
    Vocabulary(57, "耳", "みみ", "an ear"),
    Vocabulary(57, "耳鼻科", "じ・び・か", "study of the nose and ears (otorhinology)"),
    Vocabulary(58, "手", "て", "a hand"),
    Vocabulary(58, "手紙", "て・がみ", "a letter"),
    Vocabulary(58, "上手", "じょう・ず", "skillful"),
    Vocabulary(58, "下手", "へ・た", "unskillful"),
    Vocabulary(59, "足", "あし", "a leg"),
    Vocabulary(59, "足りる", "た・りる", "to be enough"),
    Vocabulary(60, "雨", "あめ", "rain"),
    Vocabulary(60, "雨天", "う・てん", "rainy weather"),
    Vocabulary(61, "竹", "たけ", "a bamboo"),
    Vocabulary(61, "竹田", "たけ・だ", "Japanese name"),
    Vocabulary(62, "米", "こめ", "rice"),
    Vocabulary(62, "米国", "べい・こく", "U.S.A."),
    Vocabulary(63, "貝", "かい", "a shellfish"),
    Vocabulary(64, "石", "いし", "a stone"),
    Vocabulary(64, "石川", "いし・かわ", "Japanese name"),
    Vocabulary(64, "石油", "せき・ゆ", "petroleum, oil"),
    Vocabulary(65, "糸", "いと", "thread")
  )
}
