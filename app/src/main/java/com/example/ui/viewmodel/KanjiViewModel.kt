package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Kanji
import com.example.data.KanjiLesson
import com.example.data.KanjiRemoteSync
import com.example.data.KanjiRepository
import com.example.data.Vocabulary
import com.example.util.JapaneseTtsHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KanjiUiState(
  val isHomeScreenOpen: Boolean = true,
  val selectedLevel: String = "N5",
  val selectedFilter: String = "All", // "All", "To Learn", "Completed", "Starred"
  val hideOtherLessons: Boolean = false,
  val activeLessonNumber: Int = 1,
  val currentLessonId: String = "N5_L1",
  val allKanji: List<Kanji> = KanjiRepository.lesson1Kanji,
  val currentIndex: Int = 0,
  val bookmarkedIds: Set<Int> = emptySet(),
  val hiddenKanjiIds: Set<Int> = emptySet(),
  val hiddenQuizWords: Set<String> = emptySet(),
  val deletedQuizWords: Set<String> = emptySet(),
  val completedLessonIds: Set<String> = emptySet(),
  val lessonBestScores: Map<String, Int> = emptyMap(),
  val practicedKanjiIds: Set<Int> = emptySet(),
  val accuracyReadings: List<Int> = emptyList(),
  val previewLesson: KanjiLesson? = null,
  val isSearchSheetOpen: Boolean = false,
  val searchQuery: String = "",
  val currentlyPlayingText: String? = null,
  val isLessonCompleted: Boolean = false,
  val isPracticeWritingScreenOpen: Boolean = false,
  val isReadingScreenOpen: Boolean = false,
  val isQuizScreenOpen: Boolean = false,
  val showKanjiSelectorSheet: Boolean = false,
  val showHiddenKanjiSheet: Boolean = false,
  val hiddenSheetLessonId: String? = null,
  val isSyncingFromServer: Boolean = false,
  val syncMessage: String? = null,
  val contentVersion: Int = 0
) {
  val currentLesson: KanjiLesson
    get() = KanjiRepository.allLessons.find { it.id == currentLessonId } ?: KanjiRepository.allLessons.first()

  val lessonsForSelectedLevel: List<KanjiLesson>
    get() = KanjiRepository.getLessonsForLevel(selectedLevel)

  val filteredLessons: List<KanjiLesson>
    get() {
      val base = lessonsForSelectedLevel
      if (hideOtherLessons) {
        val currentOnly = base.filter { it.lessonNumber == activeLessonNumber }
        return currentOnly.ifEmpty { base.take(1) }
      }
      return when (selectedFilter) {
        "To Learn" -> base.filter { !completedLessonIds.contains(it.id) }
        "Completed" -> base.filter { completedLessonIds.contains(it.id) }
        "Starred" -> base.filter { lesson -> lesson.kanjiList.any { bookmarkedIds.contains(it.number) } }
        else -> base
      }
    }

  val totalKanjiInLevel: Int
    get() = lessonsForSelectedLevel.sumOf { it.kanjiList.size }

  val completedLessonsCountForLevel: Int
    get() = lessonsForSelectedLevel.count { completedLessonIds.contains(it.id) }

  val practicedKanjiCountForLevel: Int
    get() {
      val levelKanjiIds = lessonsForSelectedLevel.flatMap { it.kanjiList }.map { it.number }.toSet()
      return practicedKanjiIds.count { levelKanjiIds.contains(it) }
    }

  val formattedAccuracy: String
    get() = if (accuracyReadings.isEmpty()) "0%" else "${accuracyReadings.average().toInt()}%"

  val visibleKanjiList: List<Kanji>
    get() = allKanji.filterNot { hiddenKanjiIds.contains(it.number) }

  val isAllKanjiInCurrentLessonHidden: Boolean
    get() = allKanji.isNotEmpty() && visibleKanjiList.isEmpty()

  val currentLessonHiddenCount: Int
    get() = allKanji.count { hiddenKanjiIds.contains(it.number) }

  val hiddenKanjiInLevel: List<Pair<KanjiLesson, Kanji>>
    get() = lessonsForSelectedLevel.flatMap { lesson ->
      lesson.kanjiList
        .filter { hiddenKanjiIds.contains(it.number) }
        .map { lesson to it }
    }

  val hiddenKanjiCountForLevel: Int
    get() = hiddenKanjiInLevel.size

  val currentKanjiList: List<Kanji>
    get() = visibleKanjiList

  val currentKanji: Kanji
    get() {
      val list = visibleKanjiList.ifEmpty { allKanji }
      return list.getOrElse(currentIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))) { list.first() }
    }

  val currentVocabulary: List<Vocabulary>
    get() = KanjiRepository.getVocabularyForKanji(currentKanji.number)

  val isCurrentBookmarked: Boolean
    get() = bookmarkedIds.contains(currentKanji.number)

  val progress: Float
    get() = if (visibleKanjiList.isEmpty()) 0f else (currentIndex + 1).toFloat() / visibleKanjiList.size.toFloat()
}

class KanjiViewModel(application: Application) : AndroidViewModel(application) {

  private val prefs = application.getSharedPreferences("kanji_module_prefs_v1", Context.MODE_PRIVATE)
  // Dedicated prefs excluded from Android Auto Backup so uninstall + reinstall restores deleted quiz cards.
  private val deletedQuizPrefs = application.getSharedPreferences("kanji_quiz_deleted_prefs_v1", Context.MODE_PRIVATE)

  private val _uiState = MutableStateFlow(
    KanjiUiState(
      hideOtherLessons = prefs.getBoolean("hide_other_lessons", false),
      activeLessonNumber = prefs.getInt("active_lesson_number", 1),
      hiddenKanjiIds = prefs.getStringSet("hidden_kanji_ids", emptySet())
        ?.mapNotNull { it.toIntOrNull() }
        ?.toSet()
        ?: emptySet(),
      hiddenQuizWords = prefs.getStringSet("hidden_quiz_words", emptySet())
        ?.toSet()
        ?: emptySet(),
      deletedQuizWords = deletedQuizPrefs.getStringSet("deleted_quiz_words", emptySet())
        ?.toSet()
        ?: emptySet()
    )
  )
  val uiState: StateFlow<KanjiUiState> = _uiState.asStateFlow()

  private val ttsHelper = JapaneseTtsHelper(application)

  init {
    val cached = KanjiRemoteSync.loadCached(application)
    if (cached.lessons.isNotEmpty() || cached.stories != null || cached.readingExercises != null) {
      KanjiRepository.applyRemoteSnapshot(cached)
      _uiState.update { state ->
        val updatedLesson = KanjiRepository.allLessons.find { it.id == state.currentLessonId }
        state.copy(
          allKanji = updatedLesson?.kanjiList ?: state.allKanji,
          contentVersion = state.contentVersion + 1
        )
      }
    }
    syncFromServer(userTriggered = false)
  }

  fun syncFromServer(userTriggered: Boolean = true) {
    if (_uiState.value.isSyncingFromServer) return
    viewModelScope.launch {
      _uiState.update { it.copy(isSyncingFromServer = true) }
      val result = KanjiRemoteSync.syncFromServer(getApplication())
      if (result.success) {
        KanjiRepository.applyRemoteSnapshot(result.snapshot)
      }
      _uiState.update { state ->
        val updatedLesson = KanjiRepository.allLessons.find { it.id == state.currentLessonId }
        state.copy(
          allKanji = updatedLesson?.kanjiList ?: state.allKanji,
          isSyncingFromServer = false,
          syncMessage = if (userTriggered) result.message else null,
          contentVersion = if (result.success) state.contentVersion + 1 else state.contentVersion
        )
      }
    }
  }

  fun clearSyncMessage() {
    _uiState.update { it.copy(syncMessage = null) }
  }

  fun toggleHideOtherLessons() {
    val next = !_uiState.value.hideOtherLessons
    prefs.edit().putBoolean("hide_other_lessons", next).apply()
    _uiState.update { it.copy(hideOtherLessons = next) }
  }

  fun selectLevel(level: String) {
    _uiState.update { state ->
      val lessonsInLevel = KanjiRepository.getLessonsForLevel(level)
      val nextActiveNum = if (lessonsInLevel.any { it.lessonNumber == state.activeLessonNumber }) {
        state.activeLessonNumber
      } else {
        lessonsInLevel.firstOrNull()?.lessonNumber ?: 1
      }
      state.copy(selectedLevel = level, activeLessonNumber = nextActiveNum)
    }
  }

  fun selectFilter(filter: String) {
    _uiState.update { it.copy(selectedFilter = filter) }
  }

  fun openHomeScreen() {
    _uiState.update {
      it.copy(
        isHomeScreenOpen = true,
        isLessonCompleted = false,
        isPracticeWritingScreenOpen = false,
        isReadingScreenOpen = false,
        isQuizScreenOpen = false
      )
    }
  }

  fun openReadingScreen() {
    _uiState.update {
      it.copy(
        isHomeScreenOpen = false,
        isReadingScreenOpen = true,
        isQuizScreenOpen = false,
        isLessonCompleted = false,
        isPracticeWritingScreenOpen = false
      )
    }
  }

  fun closeReadingScreen() {
    _uiState.update {
      it.copy(
        isReadingScreenOpen = false,
        isHomeScreenOpen = true
      )
    }
  }

  fun openQuizScreen() {
    _uiState.update {
      it.copy(
        isHomeScreenOpen = false,
        isQuizScreenOpen = true,
        isReadingScreenOpen = false,
        isLessonCompleted = false,
        isPracticeWritingScreenOpen = false
      )
    }
  }

  fun closeQuizScreen() {
    _uiState.update {
      it.copy(
        isQuizScreenOpen = false,
        isHomeScreenOpen = true
      )
    }
  }

  fun recordQuizResult(scorePercent: Int, practicedIds: Set<Int>) {
    _uiState.update { state ->
      state.copy(
        accuracyReadings = state.accuracyReadings + scorePercent,
        practicedKanjiIds = state.practicedKanjiIds + practicedIds
      )
    }
  }

  fun startLesson(lesson: KanjiLesson, startKanjiIndex: Int = 0) {
    prefs.edit().putInt("active_lesson_number", lesson.lessonNumber).apply()
    val requestedKanji = lesson.kanjiList.getOrNull(startKanjiIndex)
    _uiState.update { state ->
      val visible = lesson.kanjiList.filterNot { state.hiddenKanjiIds.contains(it.number) }
      val resolvedIndex = if (requestedKanji != null && visible.any { it.number == requestedKanji.number }) {
        visible.indexOfFirst { it.number == requestedKanji.number }.coerceAtLeast(0)
      } else {
        0
      }
      val firstVisibleId = visible.getOrNull(resolvedIndex)?.number
      state.copy(
        isHomeScreenOpen = false,
        activeLessonNumber = lesson.lessonNumber,
        currentLessonId = lesson.id,
        selectedLevel = lesson.level,
        allKanji = lesson.kanjiList,
        currentIndex = resolvedIndex,
        isLessonCompleted = false,
        isPracticeWritingScreenOpen = false,
        previewLesson = null,
        isSearchSheetOpen = false,
        practicedKanjiIds = if (firstVisibleId != null) state.practicedKanjiIds + firstVisibleId else state.practicedKanjiIds
      )
    }
  }

  fun openLessonPreview(lesson: KanjiLesson) {
    _uiState.update { it.copy(previewLesson = lesson) }
  }

  fun closeLessonPreview() {
    _uiState.update { it.copy(previewLesson = null) }
  }

  fun setSearchSheetOpen(open: Boolean) {
    _uiState.update { it.copy(isSearchSheetOpen = open, searchQuery = if (!open) "" else it.searchQuery) }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun selectKanjiFromSearch(kanji: Kanji, openWritingDirectly: Boolean = false) {
    val lesson = KanjiRepository.allLessons.find { l -> l.kanjiList.any { it.number == kanji.number } }
      ?: KanjiRepository.allLessons.first()
    prefs.edit().putInt("active_lesson_number", lesson.lessonNumber).apply()
    _uiState.update { state ->
      // If user explicitly searched and tapped a hidden Kanji, restore it so it opens smoothly.
      val updatedHidden = if (state.hiddenKanjiIds.contains(kanji.number)) {
        val next = state.hiddenKanjiIds - kanji.number
        persistHiddenKanjiIds(next)
        next
      } else {
        state.hiddenKanjiIds
      }
      val visible = lesson.kanjiList.filterNot { updatedHidden.contains(it.number) }
      val idx = visible.indexOfFirst { it.number == kanji.number }.coerceAtLeast(0)
      state.copy(
        isHomeScreenOpen = false,
        isSearchSheetOpen = false,
        previewLesson = null,
        hiddenKanjiIds = updatedHidden,
        activeLessonNumber = lesson.lessonNumber,
        currentLessonId = lesson.id,
        selectedLevel = lesson.level,
        allKanji = lesson.kanjiList,
        currentIndex = idx,
        isLessonCompleted = false,
        isPracticeWritingScreenOpen = openWritingDirectly,
        practicedKanjiIds = state.practicedKanjiIds + kanji.number
      )
    }
  }

  fun selectKanji(index: Int) {
    _uiState.update { state ->
      val visible = state.visibleKanjiList
      if (visible.isEmpty()) return@update state
      val safeIndex = index.coerceIn(0, visible.size - 1)
      val kanjiId = visible.getOrNull(safeIndex)?.number
      state.copy(
        currentIndex = safeIndex,
        isLessonCompleted = false,
        isPracticeWritingScreenOpen = false,
        practicedKanjiIds = if (kanjiId != null) state.practicedKanjiIds + kanjiId else state.practicedKanjiIds
      )
    }
  }

  fun nextKanji() {
    _uiState.update { state ->
      val visible = state.visibleKanjiList
      if (visible.isEmpty()) return@update state
      if (state.currentIndex < visible.size - 1) {
        val nextIdx = state.currentIndex + 1
        val nextId = visible.getOrNull(nextIdx)?.number
        state.copy(
          currentIndex = nextIdx,
          practicedKanjiIds = if (nextId != null) state.practicedKanjiIds + nextId else state.practicedKanjiIds,
          accuracyReadings = if (state.isPracticeWritingScreenOpen) state.accuracyReadings + 96 else state.accuracyReadings
        )
      } else {
        // Reached the end: mark lesson completed and show overview screen
        val allLessonKanjiIds = visible.map { it.number }.toSet()
        val prevBest = state.lessonBestScores[state.currentLessonId] ?: 0
        val newBest = maxOf(prevBest, 98)
        state.copy(
          isLessonCompleted = true,
          isPracticeWritingScreenOpen = false,
          completedLessonIds = state.completedLessonIds + state.currentLessonId,
          lessonBestScores = state.lessonBestScores + (state.currentLessonId to newBest),
          practicedKanjiIds = state.practicedKanjiIds + allLessonKanjiIds,
          accuracyReadings = state.accuracyReadings + 98
        )
      }
    }
  }

  fun previousKanji() {
    _uiState.update { state ->
      if (state.currentIndex > 0) {
        state.copy(currentIndex = state.currentIndex - 1)
      } else {
        state
      }
    }
  }

  fun completeLesson() {
    _uiState.update { state ->
      val allLessonKanjiIds = state.allKanji.map { it.number }.toSet()
      val prevBest = state.lessonBestScores[state.currentLessonId] ?: 0
      val newBest = maxOf(prevBest, 98)
      state.copy(
        isLessonCompleted = true,
        isPracticeWritingScreenOpen = false,
        completedLessonIds = state.completedLessonIds + state.currentLessonId,
        lessonBestScores = state.lessonBestScores + (state.currentLessonId to newBest),
        practicedKanjiIds = state.practicedKanjiIds + allLessonKanjiIds,
        accuracyReadings = state.accuracyReadings + 98
      )
    }
  }

  fun restartLesson() {
    _uiState.update { it.copy(isLessonCompleted = false, currentIndex = 0, isPracticeWritingScreenOpen = false) }
  }

  fun returnToLesson() {
    _uiState.update { it.copy(isLessonCompleted = false, isPracticeWritingScreenOpen = false) }
  }

  fun openPracticeWriting() {
    _uiState.update { state ->
      state.copy(
        isPracticeWritingScreenOpen = true,
        practicedKanjiIds = state.practicedKanjiIds + state.currentKanji.number
      )
    }
  }

  fun closePracticeWriting() {
    _uiState.update { it.copy(isPracticeWritingScreenOpen = false) }
  }

  fun startNextLesson() {
    _uiState.update { state ->
      val lessons = KanjiRepository.allLessons
      val currentIdx = lessons.indexOfFirst { it.id == state.currentLessonId }
      val nextLesson = if (currentIdx >= 0 && currentIdx < lessons.size - 1) {
        lessons[currentIdx + 1]
      } else {
        lessons.firstOrNull() ?: state.currentLesson
      }
      prefs.edit().putInt("active_lesson_number", nextLesson.lessonNumber).apply()
      state.copy(
        activeLessonNumber = nextLesson.lessonNumber,
        selectedLevel = nextLesson.level,
        currentLessonId = nextLesson.id,
        allKanji = nextLesson.kanjiList,
        isLessonCompleted = false,
        currentIndex = 0,
        isPracticeWritingScreenOpen = false,
        practicedKanjiIds = state.practicedKanjiIds + (nextLesson.kanjiList.firstOrNull()?.number ?: 1)
      )
    }
  }

  fun toggleBookmarkForKanji(kanjiNumber: Int) {
    _uiState.update { state ->
      val updated = if (state.bookmarkedIds.contains(kanjiNumber)) {
        state.bookmarkedIds - kanjiNumber
      } else {
        state.bookmarkedIds + kanjiNumber
      }
      state.copy(bookmarkedIds = updated)
    }
  }

  fun toggleBookmark() {
    toggleBookmarkForKanji(_uiState.value.currentKanji.number)
  }

  fun setKanjiSelectorVisible(visible: Boolean) {
    _uiState.update { it.copy(showKanjiSelectorSheet = visible) }
  }

  fun openHiddenKanjiSheet(lessonId: String? = null) {
    _uiState.update {
      it.copy(
        showHiddenKanjiSheet = true,
        hiddenSheetLessonId = lessonId
      )
    }
  }

  fun closeHiddenKanjiSheet() {
    _uiState.update {
      it.copy(
        showHiddenKanjiSheet = false,
        hiddenSheetLessonId = null
      )
    }
  }

  fun toggleHiddenSheetScope(lessonId: String) {
    _uiState.update { state ->
      state.copy(
        hiddenSheetLessonId = if (state.hiddenSheetLessonId == null) lessonId else null
      )
    }
  }

  fun hideKanji(kanjiNumber: Int) {
    _uiState.update { state ->
      val updated = state.hiddenKanjiIds + kanjiNumber
      persistHiddenKanjiIds(updated)
      val nextVisible = state.allKanji.filterNot { updated.contains(it.number) }
      val nextIndex = if (nextVisible.isEmpty()) 0 else state.currentIndex.coerceIn(0, nextVisible.lastIndex)
      state.copy(
        hiddenKanjiIds = updated,
        currentIndex = nextIndex,
        isPracticeWritingScreenOpen = if (nextVisible.isEmpty()) false else state.isPracticeWritingScreenOpen
      )
    }
  }

  fun unhideKanji(kanjiNumber: Int) {
    _uiState.update { state ->
      val updated = state.hiddenKanjiIds - kanjiNumber
      persistHiddenKanjiIds(updated)
      val nextVisible = state.allKanji.filterNot { updated.contains(it.number) }
      val nextIndex = if (nextVisible.isEmpty()) 0 else state.currentIndex.coerceIn(0, nextVisible.lastIndex)
      state.copy(
        hiddenKanjiIds = updated,
        currentIndex = nextIndex
      )
    }
  }

  fun toggleHideKanji(kanjiNumber: Int) {
    if (_uiState.value.hiddenKanjiIds.contains(kanjiNumber)) {
      unhideKanji(kanjiNumber)
    } else {
      hideKanji(kanjiNumber)
    }
  }

  fun unhideAllKanji(lessonId: String? = null) {
    _uiState.update { state ->
      val idsToRestore = if (lessonId != null) {
        KanjiRepository.allLessons
          .find { it.id == lessonId }
          ?.kanjiList
          ?.map { it.number }
          ?.toSet()
          ?: emptySet()
      } else {
        state.lessonsForSelectedLevel
          .flatMap { it.kanjiList }
          .map { it.number }
          .toSet()
      }
      val updated = state.hiddenKanjiIds - idsToRestore
      persistHiddenKanjiIds(updated)
      val nextVisible = state.allKanji.filterNot { updated.contains(it.number) }
      val nextIndex = if (nextVisible.isEmpty()) 0 else state.currentIndex.coerceIn(0, nextVisible.lastIndex)
      state.copy(
        hiddenKanjiIds = updated,
        currentIndex = nextIndex
      )
    }
  }

  private fun persistHiddenKanjiIds(ids: Set<Int>) {
    prefs.edit()
      .putStringSet("hidden_kanji_ids", ids.map { it.toString() }.toSet())
      .apply()
  }

  fun hideQuizWord(fullWord: String) {
    val clean = fullWord.trim()
    if (clean.isEmpty()) return
    _uiState.update { state ->
      val updated = state.hiddenQuizWords + clean
      persistHiddenQuizWords(updated)
      state.copy(hiddenQuizWords = updated)
    }
  }

  fun unhideQuizWord(fullWord: String) {
    val clean = fullWord.trim()
    if (clean.isEmpty()) return
    _uiState.update { state ->
      val updated = state.hiddenQuizWords - clean
      persistHiddenQuizWords(updated)
      state.copy(hiddenQuizWords = updated)
    }
  }

  fun unhideAllQuizWords(wordsToRestore: Set<String>? = null) {
    _uiState.update { state ->
      val updated = if (wordsToRestore == null) {
        emptySet()
      } else {
        state.hiddenQuizWords - wordsToRestore
      }
      persistHiddenQuizWords(updated)
      state.copy(hiddenQuizWords = updated)
    }
  }

  private fun persistHiddenQuizWords(words: Set<String>) {
    prefs.edit()
      .putStringSet("hidden_quiz_words", words)
      .apply()
  }

  fun deleteQuizWord(fullWord: String) {
    val clean = fullWord.trim()
    if (clean.isEmpty()) return
    _uiState.update { state ->
      val updatedDeleted = state.deletedQuizWords + clean
      deletedQuizPrefs.edit()
        .putStringSet("deleted_quiz_words", updatedDeleted)
        .apply()
      val updatedHidden = if (state.hiddenQuizWords.contains(clean)) {
        val next = state.hiddenQuizWords - clean
        persistHiddenQuizWords(next)
        next
      } else {
        state.hiddenQuizWords
      }
      state.copy(
        deletedQuizWords = updatedDeleted,
        hiddenQuizWords = updatedHidden
      )
    }
  }

  fun playAudio(text: String, highlightKey: String = text) {
    val trimmed = text.trim()
    if (trimmed.isBlank()) return
    val resolvedSpeech = if (trimmed.length == 1) {
      val matchedKanji = KanjiRepository.allKanjiAcrossLevels.find { it.character == trimmed }
      matchedKanji?.let { resolvePrimaryReading(it) } ?: trimmed
    } else {
      trimmed
    }
    ttsHelper.speak(resolvedSpeech)
    viewModelScope.launch {
      _uiState.update { it.copy(currentlyPlayingText = highlightKey) }
      delay(1200)
      _uiState.update {
        if (it.currentlyPlayingText == highlightKey) it.copy(currentlyPlayingText = null) else it
      }
    }
  }

  fun playVocabAudio(vocab: Vocabulary) {
    val speech = vocab.reading.ifBlank { vocab.word }
    playAudio(text = speech, highlightKey = vocab.word)
  }

  private fun resolvePrimaryReading(kanji: Kanji): String {
    val primaryKun = kanji.kunReadings.firstOrNull { r ->
      val t = r.trim()
      t.isNotEmpty() && !t.startsWith("（") && !t.startsWith("(")
    }
    val primaryOn = kanji.onReadingsDisplay.firstOrNull { it.isNotBlank() }
    val fallbackKun = kanji.kunReadings.firstOrNull { it.isNotBlank() }
    return primaryKun ?: primaryOn ?: fallbackKun ?: kanji.character
  }

  fun playAllKunReadings() {
    val kanji = _uiState.value.currentKanji
    if (kanji.kunReadings.isEmpty()) return
    val text = kanji.kunReadings.joinToString("、")
    playAudio(text)
  }

  fun playAllOnReadings() {
    val kanji = _uiState.value.currentKanji
    if (kanji.onReadingsDisplay.isEmpty()) return
    val text = kanji.onReadingsDisplay.joinToString("、")
    playAudio(text)
  }

  override fun onCleared() {
    super.onCleared()
    ttsHelper.shutdown()
  }
}
