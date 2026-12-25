package com.example.ui.components

import com.example.data.KanjiLesson
import com.example.data.KanjiRepository

data class KanjiQuizQuestion(
  val id: String,
  val kanjiNumber: Int,
  val targetKanji: String,
  val lessonNumber: Int,
  val fullWord: String,
  val displayWord: String,
  val reading: String,
  val meaning: String,
  val isSingleKanjiWord: Boolean
)

/**
 * Generates cumulative, vocabulary-based Kanji quiz questions using the book's
 * authentic vocabulary words. Only Kanji learned up to the highest selected
 * lesson are displayed in Kanji form; unlearned Kanji are shown in hiragana.
 */
object KanjiQuizGenerator {

  private val excludedQuizWords = setOf(
    // Lesson 4
    "上がる",
    "上る",
    "下がる",
    "年下",
    "下車する",
    "一日中",
    "大きな",
    "小さな",
    "小川",
    "小人",
    "半ば",
    "分ける",
    "実力",
    "力学",
    // Lesson 5
    "明ける",
    "好かれる",
    "林業",
    "田畑"
  )

  private fun isKanjiChar(ch: Char): Boolean {
    val code = ch.code
    return code in 0x4E00..0x9FFF || code in 0x3400..0x4DBF
  }

  private fun shouldSkipMeaning(meaning: String): Boolean {
    val lower = meaning.lowercase()
    return lower.contains("japanese name") ||
      lower.contains("japanese surname") ||
      lower.contains("prefecture")
  }

  private fun cleanDisplayMeaning(meaning: String): String {
    val trimmed = meaning.trim()
    return if (trimmed.isNotEmpty()) {
      trimmed.replaceFirstChar { it.uppercaseChar() }
    } else {
      trimmed
    }
  }

  private fun primaryReading(rawReading: String): String {
    return rawReading
      .trim()
      .trimEnd('。')
      .substringBefore('／')
      .substringBefore('/')
      .trim()
  }

  fun formatReading(rawReading: String): String {
    return primaryReading(rawReading).replace("・", "")
  }

  /**
   * Masks any unlearned Kanji character in [word] with its hiragana reading
   * from the dot-separated (`・`) [rawReading] string.
   */
  fun maskUnlearnedKanji(
    word: String,
    rawReading: String,
    learnedKanji: Set<String>
  ): String? {
    val cleanWord = word.trim().trimEnd('。')
    if (cleanWord.isEmpty()) return null

    val kanjiChars = cleanWord.filter(::isKanjiChar)
    if (kanjiChars.isEmpty()) return null

    // Fast path: every Kanji character in this word has been learned.
    if (kanjiChars.all { learnedKanji.contains(it.toString()) }) {
      return cleanWord
    }

    val primary = primaryReading(rawReading)
    val parts = primary.split('・').filter { it.isNotEmpty() }

    // Exact 1:1 mapping between characters in word and reading segments (e.g., 電車 / でん・しゃ).
    if (parts.size == cleanWord.length) {
      val builder = StringBuilder(cleanWord.length * 2)
      for (i in cleanWord.indices) {
        val ch = cleanWord[i]
        val part = parts[i]
        if (isKanjiChar(ch)) {
          builder.append(if (learnedKanji.contains(ch.toString())) ch else part)
        } else {
          builder.append(ch)
        }
      }
      return builder.toString()
    }

    // Single-Kanji word with okurigana/katakana (e.g., 田んぼ, ナイル川, 生きる).
    if (kanjiChars.length == 1) {
      return if (learnedKanji.contains(kanjiChars.first().toString())) {
        cleanWord
      } else {
        primary.replace("・", "")
      }
    }

    // Fallback: never expose unlearned Kanji when segment alignment is ambiguous.
    return primary.replace("・", "")
  }

  /**
   * Builds the deduplicated list of quiz questions for [selectedLessons],
   * cumulatively unlocking Kanji from earlier lessons in [allLessonsForLevel].
   */
  fun buildQuestions(
    allLessonsForLevel: List<KanjiLesson>,
    selectedLessons: List<KanjiLesson>
  ): List<KanjiQuizQuestion> {
    if (selectedLessons.isEmpty()) return emptyList()

    val maxLessonNumber = selectedLessons.maxOf { it.lessonNumber }
    val learnedKanji = allLessonsForLevel
      .filter { it.lessonNumber <= maxLessonNumber }
      .flatMap { it.kanjiList }
      .map { it.character }
      .toSet()

    val seenFullWords = mutableSetOf<String>()
    val questions = mutableListOf<KanjiQuizQuestion>()

    for (lesson in selectedLessons.sortedBy { it.lessonNumber }) {
      for (kanji in lesson.kanjiList) {
        val vocabItems = KanjiRepository.getVocabularyForKanji(kanji.number)
        var addedForKanji = 0

        for (vocab in vocabItems) {
          val cleanWord = vocab.word.trim().trimEnd('。')
          if (cleanWord.isEmpty() || cleanWord in seenFullWords || cleanWord in excludedQuizWords) continue
          if (shouldSkipMeaning(vocab.meaning)) continue

          val masked = maskUnlearnedKanji(cleanWord, vocab.reading, learnedKanji) ?: continue
          // Ensure at least one learned Kanji character is actually tested.
          if (masked.none(::isKanjiChar)) continue

          val formattedReading = formatReading(vocab.reading)
          val displayMeaning = cleanDisplayMeaning(vocab.meaning)
          if (formattedReading.isEmpty() || displayMeaning.isEmpty()) continue

          seenFullWords.add(cleanWord)
          questions.add(
            KanjiQuizQuestion(
              id = "${lesson.lessonNumber}_${kanji.number}_$cleanWord",
              kanjiNumber = kanji.number,
              targetKanji = kanji.character,
              lessonNumber = lesson.lessonNumber,
              fullWord = cleanWord,
              displayWord = masked,
              reading = formattedReading,
              meaning = displayMeaning,
              isSingleKanjiWord = cleanWord.length == 1 && isKanjiChar(cleanWord.first())
            )
          )
          addedForKanji++
        }

        // Safety fallback: if a Kanji had only proper-name examples, keep the Kanji itself.
        if (addedForKanji == 0 && kanji.character !in seenFullWords) {
          val fallbackReading = kanji.kunReadings.firstOrNull()
            ?: kanji.onReadingsDisplay.firstOrNull()
            ?: ""
          val fallbackMeaning = cleanDisplayMeaning(kanji.meaning)
          if (fallbackMeaning.isNotEmpty()) {
            seenFullWords.add(kanji.character)
            questions.add(
              KanjiQuizQuestion(
                id = "${lesson.lessonNumber}_${kanji.number}_${kanji.character}",
                kanjiNumber = kanji.number,
                targetKanji = kanji.character,
                lessonNumber = lesson.lessonNumber,
                fullWord = kanji.character,
                displayWord = kanji.character,
                reading = formatReading(fallbackReading),
                meaning = fallbackMeaning,
                isSingleKanjiWord = true
              )
            )
          }
        }
      }
    }

    return questions
  }

  /**
   * Builds the full distractor meaning pool from all vocabulary items across
   * [allLessonsForLevel], excluding proper names.
   */
  fun buildDistractorPool(allLessonsForLevel: List<KanjiLesson>): List<String> {
    val meanings = mutableListOf<String>()
    val seenNormalized = mutableSetOf<String>()

    fun addCandidate(raw: String) {
      if (shouldSkipMeaning(raw)) return
      val cleaned = cleanDisplayMeaning(raw)
      if (cleaned.isEmpty()) return
      val norm = normalizeMeaning(cleaned)
      if (norm.isNotEmpty() && seenNormalized.add(norm)) {
        meanings.add(cleaned)
      }
    }

    for (lesson in allLessonsForLevel) {
      for (kanji in lesson.kanjiList) {
        for (vocab in KanjiRepository.getVocabularyForKanji(kanji.number)) {
          addCandidate(vocab.meaning)
        }
      }
    }

    // Fallback to single-Kanji meanings across all levels if pool is still small.
    if (meanings.size < 12) {
      for (kanji in KanjiRepository.allKanjiAcrossLevels) {
        addCandidate(kanji.meaning)
      }
    }

    return meanings
  }

  fun pickOptions(
    correctMeaning: String,
    preferredPool: List<String>,
    fallbackPool: List<String>
  ): List<String> {
    val correctTokens = meaningTermSet(correctMeaning)
    val correctNorm = normalizeMeaning(correctMeaning)

    fun conflictsWith(candidate: String, usedNorms: Set<String>, usedTokens: List<Set<String>>): Boolean {
      val candNorm = normalizeMeaning(candidate)
      if (candNorm.isEmpty() || candNorm == correctNorm || candNorm in usedNorms) return true
      val candTokens = meaningTermSet(candidate)
      if (candTokens.isNotEmpty() && correctTokens.isNotEmpty() && candTokens.intersect(correctTokens).isNotEmpty()) {
        return true
      }
      if (candTokens.isNotEmpty() && usedTokens.any { it.intersect(candTokens).isNotEmpty() }) {
        return true
      }
      return false
    }

    val chosen = mutableListOf<String>()
    val usedNorms = mutableSetOf<String>()
    val usedTokens = mutableListOf<Set<String>>()

    for (candidate in preferredPool.shuffled() + fallbackPool.shuffled()) {
      if (chosen.size >= 3) break
      if (!conflictsWith(candidate, usedNorms, usedTokens)) {
        chosen.add(candidate)
        usedNorms.add(normalizeMeaning(candidate))
        usedTokens.add(meaningTermSet(candidate))
      }
    }

    return (chosen + correctMeaning).shuffled()
  }

  private fun normalizeMeaning(meaning: String): String {
    return meaning.lowercase()
      .replace(Regex("\\([^)]*\\)"), " ")
      .replace(Regex("\\b(a|an|the)\\b"), " ")
      .replace(Regex("[^a-z0-9 ]"), " ")
      .replace(Regex("\\s+"), " ")
      .trim()
  }

  private fun meaningTermSet(meaning: String): Set<String> {
    return meaning.lowercase()
      .replace(Regex("\\([^)]*\\)"), " ")
      .split(Regex("[,;/]"))
      .map { segment ->
        segment
          .replace(Regex("\\b(a|an|the|to|of)\\b"), " ")
          .replace(Regex("[^a-z0-9 ]"), " ")
          .replace(Regex("\\s+"), " ")
          .trim()
      }
      .filter { it.isNotEmpty() }
      .toSet()
  }
}
