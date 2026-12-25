package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.KanjiLesson
import com.example.data.KanjiRepository
import com.example.ui.components.HiddenQuizWordsBottomSheet
import com.example.ui.components.InteractiveStoryParagraph
import com.example.ui.components.KanjiQuizGenerator
import com.example.ui.components.KanjiQuizQuestion
import com.example.ui.components.StoryKanjiBottomSheet
import com.example.ui.components.StoryKanjiLookupResult
import com.example.ui.components.buildStoryKanjiIndex
import com.example.ui.theme.BorderOutline
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleLight
import com.example.ui.theme.BrandPurpleVeryLight
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.MainBackground
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftPurpleBorder
import com.example.ui.theme.SoftPurplePillBg
import com.example.ui.theme.isKanjiDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val QuizGreen = Color(0xFF009D73)
private val QuizOrange = Color(0xFFFF9900)

@Composable
fun KanjiReadingScreen(
  selectedLevel: String,
  lessonsForLevel: List<KanjiLesson>,
  contentVersion: Int = 0,
  onBack: () -> Unit,
  onPlayAudio: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val readingLessons = remember(selectedLevel, lessonsForLevel, contentVersion) {
    KanjiRepository.getReadingLessonsForLevel(selectedLevel)
  }
  val storiesInLevel = remember(selectedLevel, readingLessons, contentVersion) {
    KanjiRepository.getStoriesForLevel(selectedLevel)
  }
  val exercisesInLevel = remember(selectedLevel, readingLessons, contentVersion) {
    KanjiRepository.getReadingExercisesForLevel(selectedLevel)
  }

  // Step 1: Lesson Selection state (user can pick 1 lesson, multiple lessons, or All Lessons)
  var selectedLessonIds by remember(selectedLevel, readingLessons) {
    mutableStateOf(readingLessons.map { it.id }.toSet())
  }
  var isReadingStarted by remember { mutableStateOf(false) }

  BackHandler {
    if (isReadingStarted) {
      isReadingStarted = false
    } else {
      onBack()
    }
  }

  val allLessonIds = remember(readingLessons) { readingLessons.map { it.id }.toSet() }
  val isAllSelected = selectedLessonIds.size == allLessonIds.size && allLessonIds.isNotEmpty()

  val selectedLessons = remember(readingLessons, selectedLessonIds) {
    readingLessons.filter { selectedLessonIds.contains(it.id) }
  }

  // Step 1 UI: Lesson Selector Screen for Reading (matching image_be2f43df.png)
  if (!isReadingStarted) {
    Scaffold(
      modifier = modifier
        .fillMaxSize()
        .background(MainBackground),
      containerColor = MainBackground,
      bottomBar = {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
          color = CardSurface,
          shadowElevation = 8.dp,
          border = BorderStroke(1.dp, BorderOutline)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp)
          ) {
            Button(
              onClick = {
                if (selectedLessons.isNotEmpty()) {
                  isReadingStarted = true
                }
              },
              enabled = selectedLessons.isNotEmpty(),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("start_selected_lessons_reading_button"),
              shape = RoundedCornerShape(25.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = BrandPurple,
                contentColor = Color.White,
                disabledContainerColor = BorderOutline,
                disabledContentColor = SecondaryText
              )
            ) {
              val buttonLabel = when {
                selectedLessons.isEmpty() -> "Select at least 1 lesson"
                isAllSelected -> "Start Reading · All Lessons"
                selectedLessons.size == 1 -> "Start ${selectedLessons.first().title} Reading"
                else -> "Start Reading · ${selectedLessons.size} Lessons"
              }
              Text(
                text = buttonLabel,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp
              )
            }
          }
        }
      }
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .statusBarsPadding()
      ) {
        // Top Bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("reading_back_button")
          ) {
            Icon(
              Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = PrimaryText
            )
          }

          Spacer(modifier = Modifier.width(4.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "$selectedLevel Kanji Reading",
              fontSize = 20.sp,
              fontWeight = FontWeight.Bold,
              color = PrimaryText
            )
            Text(
              text = "Select lessons for reading or choose All Lessons",
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = SecondaryText
            )
          }
        }

        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp)
        ) {
          // 1. "All Lessons" Selection Card
          item {
            val allSubtitle = buildList {
              if (storiesInLevel.isNotEmpty()) {
                add(if (storiesInLevel.size == 1) "1 story" else "${storiesInLevel.size} stories")
              }
              if (exercisesInLevel.isNotEmpty()) {
                add(if (exercisesInLevel.size == 1) "1 sentence" else "${exercisesInLevel.size} sentences")
              }
            }.let { parts ->
              if (parts.isNotEmpty()) {
                "Read from $selectedLevel (${parts.joinToString(" · ")})"
              } else {
                "Select lessons from $selectedLevel for reading"
              }
            }
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  selectedLessonIds = if (isAllSelected) {
                    emptySet()
                  } else {
                    allLessonIds
                  }
                }
                .testTag("reading_select_all_lessons_card"),
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isAllSelected) BrandPurpleVeryLight else CardSurface
              ),
              border = BorderStroke(
                width = if (isAllSelected) 1.6.dp else 1.dp,
                color = if (isAllSelected) BrandPurple else BorderOutline
              )
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isAllSelected) BrandPurple else CardSurface)
                    .border(
                      1.5.dp,
                      if (isAllSelected) BrandPurple else Color(0xFFC5C6D0),
                      CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  if (isAllSelected) {
                    Icon(
                      Icons.Default.Check,
                      contentDescription = "Selected",
                      tint = Color.White,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "All Lessons (${readingLessons.size} Lessons)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = allSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                  )
                }

                OutlinedButton(
                  onClick = {
                    selectedLessonIds = allLessonIds
                    isReadingStarted = true
                  },
                  modifier = Modifier.heightIn(min = 38.dp),
                  border = BorderStroke(1.dp, BrandPurple),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isAllSelected) BrandPurple else CardSurface,
                    contentColor = if (isAllSelected) Color.White else BrandPurple
                  )
                ) {
                  Text(
                    text = "Start All",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
          }

          // Section Header: Individual Lessons
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Select Lessons (${selectedLessons.size}/${readingLessons.size} selected)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
              )

              Text(
                text = if (selectedLessonIds.isNotEmpty()) "Clear" else "Select All",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = BrandPurple,
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable {
                    selectedLessonIds = if (selectedLessonIds.isNotEmpty()) emptySet() else allLessonIds
                  }
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }

          // 2. Lesson Cards
          items(readingLessons, key = { it.id }) { lesson ->
            val isLessonSelected = selectedLessonIds.contains(lesson.id)
            val lessonStories = storiesInLevel.filter { it.lessonNumber == lesson.lessonNumber }
            val lessonExercises = exercisesInLevel.filter { it.lessonNumber == lesson.lessonNumber }
            val badgeText = when {
              lessonStories.isNotEmpty() && lessonExercises.isNotEmpty() -> {
                val sLabel = if (lessonStories.size == 1) "1 story" else "${lessonStories.size} stories"
                val eLabel = if (lessonExercises.size == 1) "1 sentence" else "${lessonExercises.size} sentences"
                "$sLabel · $eLabel"
              }
              lessonStories.isNotEmpty() -> {
                if (lessonStories.size == 1) "1 story" else "${lessonStories.size} stories"
              }
              lessonExercises.isNotEmpty() -> {
                if (lessonExercises.size == 1) "1 sentence" else "${lessonExercises.size} sentences"
              }
              lesson.kanjiList.isNotEmpty() -> "${lesson.kanjiList.size} kanji"
              else -> "Reading"
            }
            val previewText = when {
              lessonStories.isNotEmpty() -> lessonStories.first().title
              lesson.kanjiList.isNotEmpty() -> lesson.kanjiList.joinToString(" ") { it.character }
              else -> lesson.subtitle
            }

            Card(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  selectedLessonIds = if (isLessonSelected) {
                    selectedLessonIds - lesson.id
                  } else {
                    selectedLessonIds + lesson.id
                  }
                }
                .testTag("reading_lesson_card_${lesson.id}"),
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isLessonSelected) BrandPurpleVeryLight else CardSurface
              ),
              border = BorderStroke(
                width = if (isLessonSelected) 1.5.dp else 1.dp,
                color = if (isLessonSelected) BrandPurple else BorderOutline
              )
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isLessonSelected) BrandPurple else CardSurface)
                    .border(
                      1.5.dp,
                      if (isLessonSelected) BrandPurple else SecondaryText.copy(alpha = 0.5f),
                      CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  if (isLessonSelected) {
                    Icon(
                      Icons.Default.Check,
                      contentDescription = "Selected",
                      tint = Color.White,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Text(
                      text = lesson.title,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = PrimaryText
                    )
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = BrandPurpleLight
                    ) {
                      Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPurple,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(4.dp))

                  Text(
                    text = previewText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                  onClick = {
                    selectedLessonIds = setOf(lesson.id)
                    isReadingStarted = true
                  },
                  modifier = Modifier.heightIn(min = 38.dp),
                  border = BorderStroke(1.dp, BorderOutline),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardSurface,
                    contentColor = BrandPurple
                  )
                ) {
                  Text(
                    text = "Read",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
          }
        }
      }
    }
    return
  }

  // Step 2 UI: Two buttons at top ("Story Reading" and "Sentence") with smart auto-tab routing:
  // If selected lesson(s) have a Story (or both), open "Story" first; if only Sentences exist, open "Sentence" directly.
  val selectedLessonNumbers = remember(selectedLessons) {
    selectedLessons.map { it.lessonNumber }.toSet()
  }
  val storiesForSelection = remember(selectedLevel, selectedLessonNumbers, contentVersion) {
    KanjiRepository.getStoriesForLevel(selectedLevel)
      .filter { selectedLessonNumbers.contains(it.lessonNumber) }
  }
  val exercises = remember(selectedLevel, selectedLessonNumbers, contentVersion) {
    KanjiRepository.getReadingExercisesForLevel(selectedLevel)
      .filter { selectedLessonNumbers.contains(it.lessonNumber) }
  }
  val defaultReadingMode = remember(storiesForSelection, exercises) {
    when {
      storiesForSelection.isNotEmpty() -> "Story"
      exercises.isNotEmpty() -> "Sentence"
      else -> "Story"
    }
  }
  var readingMode by remember(selectedLessonIds, defaultReadingMode) {
    mutableStateOf(defaultReadingMode)
  }

  val currentStory = storiesForSelection.firstOrNull()
  var currentPageIndex by remember(currentStory?.id) { mutableIntStateOf(0) }
  val totalPages = currentStory?.pages?.size?.coerceAtLeast(1) ?: 0
  val currentPage = currentStory?.pages?.getOrElse(currentPageIndex.coerceIn(0, (totalPages - 1).coerceAtLeast(0))) {
    currentStory.pages.first()
  }

  var showTranslation by remember(currentStory?.id) { mutableStateOf(false) }
  var showSentenceTranslation by remember(selectedLessonIds) { mutableStateOf(false) }
  var isVocabExpanded by remember(currentStory?.id) { mutableStateOf(false) }
  var isKanjiPopupEnabled by rememberSaveable { mutableStateOf(true) }
  var selectedKanjiLookup by remember { mutableStateOf<StoryKanjiLookupResult?>(null) }
  var selectedParagraphIndex by remember { mutableStateOf<Int?>(null) }
  var selectedCharIndex by remember { mutableStateOf<Int?>(null) }

  LaunchedEffect(currentStory?.id, currentPageIndex, showTranslation, showSentenceTranslation, readingMode, selectedLessonIds) {
    selectedKanjiLookup = null
    selectedParagraphIndex = null
    selectedCharIndex = null
  }

  val lessonsWithReading = remember(readingLessons, storiesInLevel, exercisesInLevel) {
    readingLessons.filter { lesson ->
      storiesInLevel.any { it.lessonNumber == lesson.lessonNumber } ||
        exercisesInLevel.any { it.lessonNumber == lesson.lessonNumber }
    }
  }
  val storyAnchorLessonNumber = if (selectedLessonNumbers.size == 1) {
    selectedLessonNumbers.first()
  } else {
    currentStory?.lessonNumber
  }
  val storyLessonPos = remember(lessonsWithReading, storyAnchorLessonNumber) {
    if (storyAnchorLessonNumber != null) {
      lessonsWithReading.indexOfFirst { it.lessonNumber == storyAnchorLessonNumber }
    } else {
      -1
    }
  }
  val previousLessonForStory = if (storyLessonPos > 0) lessonsWithReading[storyLessonPos - 1] else null
  val nextLessonForStory = if (storyLessonPos in 0 until lessonsWithReading.lastIndex) {
    lessonsWithReading[storyLessonPos + 1]
  } else {
    null
  }

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .background(MainBackground),
    containerColor = MainBackground,
    bottomBar = {
      if (readingMode == "Story" && currentStory != null) {
        val canGoPrevious = currentPageIndex > 0 || previousLessonForStory != null
        val canGoNext = currentPageIndex < totalPages - 1 || nextLessonForStory != null
        val previousLabel = when {
          currentPageIndex > 0 -> "Previous"
          previousLessonForStory != null -> previousLessonForStory.title
          else -> "Previous"
        }
        val nextLabel = when {
          currentPageIndex < totalPages - 1 -> "Next"
          nextLessonForStory != null -> nextLessonForStory.title
          else -> "Next"
        }

        // Bottom Navigation Bar: [ < Previous / Lesson X ]   1 / 2   [ Next / Lesson Y > ]
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
          color = MainBackground
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // < Previous pill button (previous page, or previous lesson when on Page 1)
            Surface(
              onClick = {
                if (currentPageIndex > 0) {
                  currentPageIndex--
                } else if (previousLessonForStory != null) {
                  selectedLessonIds = setOf(previousLessonForStory.id)
                }
              },
              enabled = canGoPrevious,
              shape = RoundedCornerShape(24.dp),
              color = SoftPurplePillBg,
              border = BorderStroke(
                1.dp,
                if (canGoPrevious) BrandPurple.copy(alpha = 0.45f) else SoftPurpleBorder
              ),
              modifier = Modifier
                .width(128.dp)
                .height(48.dp)
                .testTag("story_previous_button")
            ) {
              Row(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                  contentDescription = null,
                  tint = if (canGoPrevious) BrandPurple else BrandPurple.copy(alpha = 0.45f),
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                  text = previousLabel,
                  fontSize = 14.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (canGoPrevious) BrandPurple else BrandPurple.copy(alpha = 0.45f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }

            // Center page indicator: 1 / 2
            Text(
              text = "${currentPageIndex + 1} / $totalPages",
              fontSize = 16.sp,
              fontWeight = FontWeight.ExtraBold,
              color = PrimaryText
            )

            // Next > pill button (next page, or next lesson when on last page)
            Button(
              onClick = {
                if (currentPageIndex < totalPages - 1) {
                  currentPageIndex++
                } else if (nextLessonForStory != null) {
                  selectedLessonIds = setOf(nextLessonForStory.id)
                }
              },
              enabled = canGoNext,
              shape = RoundedCornerShape(24.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = BrandPurple,
                contentColor = Color.White,
                disabledContainerColor = BrandPurple.copy(alpha = 0.45f),
                disabledContentColor = Color.White
              ),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
              modifier = Modifier
                .width(128.dp)
                .height(48.dp)
                .testTag("story_next_button")
            ) {
              Text(
                text = nextLabel,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .statusBarsPadding()
    ) {
      // Top Bar with Back Arrow + Two Buttons: [ Story Reading ] and [ Sentence ] + Page Counter "1 / 2"
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { isReadingStarted = false },
          modifier = Modifier.testTag("reading_active_back_button")
        ) {
          Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back to Lesson Selection",
            tint = PrimaryText
          )
        }

        // Two mode buttons: [ Story Reading ] and [ Sentence ]
        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          val isStorySelected = readingMode == "Story"
          Surface(
            onClick = { readingMode = "Story" },
            shape = RoundedCornerShape(12.dp),
            color = if (isStorySelected) BrandPurple else CardSurface,
            border = BorderStroke(
              1.2.dp,
              if (isStorySelected) BrandPurple else BorderOutline
            ),
            modifier = Modifier.testTag("tab_story_reading")
          ) {
            Text(
              text = "Story Reading",
              fontSize = 14.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = if (isStorySelected) Color.White else PrimaryText,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
          }

          val isSentenceSelected = readingMode == "Sentence"
          Surface(
            onClick = { readingMode = "Sentence" },
            shape = RoundedCornerShape(12.dp),
            color = if (isSentenceSelected) BrandPurple else CardSurface,
            border = BorderStroke(
              1.2.dp,
              if (isSentenceSelected) BrandPurple else BorderOutline
            ),
            modifier = Modifier.testTag("tab_sentence_reading")
          ) {
            Text(
              text = "Sentence",
              fontSize = 14.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = if (isSentenceSelected) Color.White else PrimaryText,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
          }
        }

        if (readingMode == "Story" && currentStory != null) {
          Text(
            text = "${currentPageIndex + 1} / $totalPages",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryText,
            modifier = Modifier.padding(end = 6.dp)
          )
        }
      }

      if (readingMode == "Story") {
        if (currentStory != null && currentPage != null) {
          // STORY READING VIEW
          val storyScrollState = rememberScrollState()
          LaunchedEffect(currentStory.id, currentPageIndex) {
            storyScrollState.scrollTo(0)
          }

          val allLessonsForLookup = KanjiRepository.allLessons
          val storyKanjiIndex = remember(currentStory.id, allLessonsForLookup) {
            buildStoryKanjiIndex(allLessonsForLookup, currentStory)
          }

          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(storyScrollState)
              .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            // 1. Main Story Card
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("story_reading_card"),
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = CardSurface),
              border = BorderStroke(1.dp, SoftPurpleBorder)
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                // Lavender Title Strip at top of card: 📖 プラニーさんのはなし
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandPurpleVeryLight)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = PrimaryText,
                    modifier = Modifier.size(22.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = currentStory.title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryText
                  )
                }

                HorizontalDivider(color = SoftPurpleBorder, thickness = 1.dp)

                // Story Content Area
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                  verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                  val paragraphsToShow = if (currentPageIndex == 0 && !showTranslation) {
                    currentStory.fullPlainParagraphs
                  } else {
                    currentPage.plainParagraphs
                  }

                  paragraphsToShow.forEachIndexed { paragraphIndex, paragraph ->
                    InteractiveStoryParagraph(
                      text = paragraph,
                      kanjiIndex = storyKanjiIndex,
                      isKanjiPopupEnabled = isKanjiPopupEnabled,
                      selectedCharIndex = if (selectedParagraphIndex == paragraphIndex) selectedCharIndex else null,
                      onKanjiTap = { charIndex, lookup ->
                        selectedParagraphIndex = paragraphIndex
                        selectedCharIndex = charIndex
                        selectedKanjiLookup = lookup
                      }
                    )
                  }

                  Spacer(modifier = Modifier.height(2.dp))

                  // Bottom action row: [ 文A えいごの いみを みる ] + [ 👁 Eye Toggle ]
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Surface(
                      onClick = { showTranslation = !showTranslation },
                      modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("toggle_translation_button"),
                      shape = RoundedCornerShape(24.dp),
                      color = if (showTranslation) BrandPurple else CardSurface,
                      border = BorderStroke(
                        1.2.dp,
                        if (showTranslation) BrandPurple else BrandPurple.copy(alpha = 0.65f)
                      )
                    ) {
                      Row(
                        modifier = Modifier
                          .fillMaxSize()
                          .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        if (showTranslation) {
                          Icon(
                            Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                          )
                        } else {
                          Text(
                            text = "文A",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandPurple
                          )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                          text = if (showTranslation) "えいごの いみ" else "えいごの いみを みる",
                          fontSize = 13.5.sp,
                          fontWeight = FontWeight.Bold,
                          color = if (showTranslation) Color.White else BrandPurple,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                      }
                    }

                    // Eye Toggle Button: turns tap-to-inspect Kanji popup ON / OFF
                    Surface(
                      onClick = {
                        isKanjiPopupEnabled = !isKanjiPopupEnabled
                        if (!isKanjiPopupEnabled) {
                          selectedKanjiLookup = null
                          selectedParagraphIndex = null
                          selectedCharIndex = null
                        }
                      },
                      modifier = Modifier
                        .size(48.dp)
                        .testTag("story_kanji_popup_eye_toggle"),
                      shape = CircleShape,
                      color = if (isKanjiPopupEnabled) BrandPurpleVeryLight else CardSurface,
                      border = BorderStroke(
                        1.2.dp,
                        if (isKanjiPopupEnabled) BrandPurple.copy(alpha = 0.65f) else BorderOutline
                      )
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = if (isKanjiPopupEnabled) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                          contentDescription = if (isKanjiPopupEnabled) {
                            "Turn Kanji popup off"
                          } else {
                            "Turn Kanji popup on"
                          },
                          tint = if (isKanjiPopupEnabled) BrandPurple else SecondaryText,
                          modifier = Modifier.size(22.dp)
                        )
                      }
                    }
                  }

                  // English Translation Box (shown when showTranslation == true)
                  if (showTranslation) {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(BrandPurpleLight)
                        .padding(16.dp)
                    ) {
                      Text(
                        text = currentPage.englishLines.joinToString("\n"),
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryText
                      )
                    }
                  }
                }
              }
            }

            // Compact Kanji Inspector Bottom Sheet
            val activeLookup = selectedKanjiLookup
            if (isKanjiPopupEnabled && activeLookup != null) {
              StoryKanjiBottomSheet(
                lookupResult = activeLookup,
                onDismiss = {
                  selectedKanjiLookup = null
                  selectedParagraphIndex = null
                  selectedCharIndex = null
                }
              )
            }

            // 2. Collapsible Story Vocabulary Card: 📖 このはなしの たんご (Vocabulary)
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("story_vocabulary_card"),
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = CardSurface),
              border = BorderStroke(1.dp, SoftPurpleBorder)
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isVocabExpanded = !isVocabExpanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = PrimaryText,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = "このはなしの たんご (Vocabulary)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryText,
                    modifier = Modifier.weight(1f)
                  )
                  Icon(
                    imageVector = if (isVocabExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isVocabExpanded) "Collapse Vocabulary" else "Expand Vocabulary",
                    tint = PrimaryText,
                    modifier = Modifier.size(22.dp)
                  )
                }

                if (isVocabExpanded) {
                  HorizontalDivider(color = BorderOutline, thickness = 1.dp)

                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 16.dp, vertical = 6.dp)
                  ) {
                    currentStory.vocabulary.forEachIndexed { idx, vocab ->
                      Row(
                        modifier = Modifier
                          .fillMaxWidth()
                          .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Text(
                          text = vocab.wordWithReading,
                          fontSize = 14.5.sp,
                          fontWeight = FontWeight.SemiBold,
                          color = PrimaryText,
                          modifier = Modifier.weight(1.15f)
                        )

                        Text(
                          text = vocab.meaning,
                          fontSize = 14.sp,
                          fontWeight = FontWeight.Medium,
                          color = SecondaryText,
                          modifier = Modifier.weight(1f)
                        )

                        Box(
                          modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SoftPurplePillBg)
                            .border(1.dp, SoftPurpleBorder, CircleShape)
                            .clickable { onPlayAudio(vocab.audioText) },
                          contentAlignment = Alignment.Center
                        ) {
                          Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Listen ${vocab.wordWithReading}",
                            tint = BrandPurple,
                            modifier = Modifier.size(18.dp)
                          )
                        }
                      }

                      if (idx < currentStory.vocabulary.lastIndex) {
                        HorizontalDivider(color = BorderOutline, thickness = 0.8.dp)
                      }
                    }
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
          }
        } else {
          // Empty state when selected lesson(s) do not have a story yet
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            contentAlignment = Alignment.Center
          ) {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("story_empty_state_card"),
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = CardSurface),
              border = BorderStroke(1.dp, SoftPurpleBorder)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(BrandPurpleVeryLight),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = BrandPurple,
                    modifier = Modifier.size(28.dp)
                  )
                }

                Text(
                  text = "No story added for this lesson yet",
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold,
                  color = PrimaryText,
                  textAlign = TextAlign.Center
                )

                val firstAvailableStory = storiesInLevel.firstOrNull()
                Text(
                  text = if (firstAvailableStory != null) {
                    "Lesson ${firstAvailableStory.lessonNumber} (${firstAvailableStory.title}) is available to read."
                  } else {
                    "Story reading material will be added here soon."
                  },
                  fontSize = 14.sp,
                  color = SecondaryText,
                  textAlign = TextAlign.Center
                )

                if (firstAvailableStory != null) {
                  val targetLesson = readingLessons.firstOrNull { it.lessonNumber == firstAvailableStory.lessonNumber }
                  if (targetLesson != null) {
                    Button(
                      onClick = { selectedLessonIds = setOf(targetLesson.id) },
                      shape = RoundedCornerShape(22.dp),
                      colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPurple,
                        contentColor = Color.White
                      ),
                      modifier = Modifier
                        .padding(top = 4.dp)
                        .testTag("open_lesson_story_button")
                    ) {
                      Text(
                        text = "Open ${targetLesson.title} Story",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                      )
                    }
                  }
                }
              }
            }
          }
        }
      } else {
        // SENTENCE READING VIEW (empty until user provides book sentence material)
        if (exercises.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            contentAlignment = Alignment.Center
          ) {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("sentence_empty_state_card"),
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = CardSurface),
              border = BorderStroke(1.dp, SoftPurpleBorder)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(BrandPurpleVeryLight),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = BrandPurple,
                    modifier = Modifier.size(28.dp)
                  )
                }

                Text(
                  text = "No sentences added yet",
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold,
                  color = PrimaryText,
                  textAlign = TextAlign.Center
                )

                Text(
                  text = "Sentence reading material will appear here once added.",
                  fontSize = 14.sp,
                  color = SecondaryText,
                  textAlign = TextAlign.Center
                )
              }
            }
          }
        } else {
          // SENTENCE READING VIEW — unified clean Story-style card with interactive Kanji popup, Eye toggle, and all translations grouped below
          val sentenceScrollState = rememberScrollState()
          LaunchedEffect(selectedLessonIds) {
            sentenceScrollState.scrollTo(0)
          }

          val allLessonsForSentenceLookup = KanjiRepository.allLessons
          val sentenceKanjiIndex = remember(selectedLessonIds, allLessonsForSentenceLookup) {
            buildStoryKanjiIndex(allLessonsForSentenceLookup, story = null)
          }

          val distinctLessonNumbers = remember(exercises) {
            exercises.map { it.lessonNumber }.distinct().sorted()
          }
          val sentenceHeaderTitle = when {
            distinctLessonNumbers.size == 1 -> "Lesson ${distinctLessonNumbers.first()} · Sentences"
            distinctLessonNumbers.size <= 3 -> "Lessons ${distinctLessonNumbers.joinToString(", ")} · Sentences"
            else -> "$selectedLevel Reading Sentences"
          }

          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(sentenceScrollState)
              .navigationBarsPadding()
              .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("sentence_reading_card"),
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = CardSurface),
              border = BorderStroke(1.dp, SoftPurpleBorder)
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                // Lavender Title Strip matching Story Reading card
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandPurpleVeryLight)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = PrimaryText,
                    modifier = Modifier.size(22.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = sentenceHeaderTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryText,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BrandPurpleLight
                  ) {
                    Text(
                      text = "${exercises.size}",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = BrandPurple,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }

                HorizontalDivider(color = SoftPurpleBorder, thickness = 1.dp)

                // Sentences Content Area
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                  verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                  exercises.forEachIndexed { idx, exercise ->
                    if (distinctLessonNumbers.size > 1 && (idx == 0 || exercises[idx - 1].lessonNumber != exercise.lessonNumber)) {
                      if (idx > 0) {
                        HorizontalDivider(
                          color = BorderOutline,
                          thickness = 0.8.dp,
                          modifier = Modifier.padding(vertical = 2.dp)
                        )
                      }
                      Text(
                        text = "Lesson ${exercise.lessonNumber}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPurple
                      )
                    }

                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reading_sentence_row_${exercise.id}"),
                      verticalAlignment = Alignment.Top
                    ) {
                      Text(
                        text = "${idx + 1}.",
                        fontSize = 15.5.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPurple,
                        modifier = Modifier.width(28.dp)
                      )
                      InteractiveStoryParagraph(
                        text = exercise.sentenceWithKanji,
                        kanjiIndex = sentenceKanjiIndex,
                        isKanjiPopupEnabled = isKanjiPopupEnabled,
                        selectedCharIndex = if (selectedParagraphIndex == idx) selectedCharIndex else null,
                        onKanjiTap = { charIndex, lookup ->
                          selectedParagraphIndex = idx
                          selectedCharIndex = charIndex
                          selectedKanjiLookup = lookup
                        },
                        modifier = Modifier.weight(1f)
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(2.dp))

                  // Bottom Action Row matching Story Reading: [ 文A えいごの いみを みる ] + [ 👁 Eye Toggle ]
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Surface(
                      onClick = { showSentenceTranslation = !showSentenceTranslation },
                      modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("toggle_sentence_translation_button"),
                      shape = RoundedCornerShape(24.dp),
                      color = if (showSentenceTranslation) BrandPurple else CardSurface,
                      border = BorderStroke(
                        1.2.dp,
                        if (showSentenceTranslation) BrandPurple else BrandPurple.copy(alpha = 0.65f)
                      )
                    ) {
                      Row(
                        modifier = Modifier
                          .fillMaxSize()
                          .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        if (showSentenceTranslation) {
                          Icon(
                            Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                          )
                        } else {
                          Text(
                            text = "文A",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandPurple
                          )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                          text = if (showSentenceTranslation) "えいごの いみ" else "えいごの いみを みる",
                          fontSize = 13.5.sp,
                          fontWeight = FontWeight.Bold,
                          color = if (showSentenceTranslation) Color.White else BrandPurple,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                      }
                    }

                    // Eye Toggle Button: turns tap-to-inspect Kanji popup ON / OFF
                    Surface(
                      onClick = {
                        isKanjiPopupEnabled = !isKanjiPopupEnabled
                        if (!isKanjiPopupEnabled) {
                          selectedKanjiLookup = null
                          selectedParagraphIndex = null
                          selectedCharIndex = null
                        }
                      },
                      modifier = Modifier
                        .size(48.dp)
                        .testTag("sentence_kanji_popup_eye_toggle"),
                      shape = CircleShape,
                      color = if (isKanjiPopupEnabled) BrandPurpleVeryLight else CardSurface,
                      border = BorderStroke(
                        1.2.dp,
                        if (isKanjiPopupEnabled) BrandPurple.copy(alpha = 0.65f) else BorderOutline
                      )
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = if (isKanjiPopupEnabled) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                          contentDescription = if (isKanjiPopupEnabled) {
                            "Turn Kanji popup off"
                          } else {
                            "Turn Kanji popup on"
                          },
                          tint = if (isKanjiPopupEnabled) BrandPurple else SecondaryText,
                          modifier = Modifier.size(22.dp)
                        )
                      }
                    }
                  }

                  // All English Translations Together Down Below (shown when showSentenceTranslation == true)
                  if (showSentenceTranslation) {
                    Column(
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(BrandPurpleLight)
                        .padding(16.dp)
                        .testTag("sentence_translations_box"),
                      verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      exercises.forEachIndexed { idx, exercise ->
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          verticalAlignment = Alignment.Top
                        ) {
                          Text(
                            text = "${idx + 1}.",
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPurple,
                            modifier = Modifier.width(24.dp)
                          )
                          Text(
                            text = exercise.translation,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryText,
                            modifier = Modifier.weight(1f)
                          )
                        }
                      }
                    }
                  }
                }
              }
            }

            // Previous / Next Lesson Navigation below the Sentence card
            val currentLessonNumber = if (distinctLessonNumbers.size == 1) distinctLessonNumbers.first() else null
            val lessonsWithReading = remember(readingLessons, storiesInLevel, exercisesInLevel) {
              readingLessons.filter { lesson ->
                storiesInLevel.any { it.lessonNumber == lesson.lessonNumber } ||
                  exercisesInLevel.any { it.lessonNumber == lesson.lessonNumber }
              }
            }
            val currentReadingPos = if (currentLessonNumber != null) {
              lessonsWithReading.indexOfFirst { it.lessonNumber == currentLessonNumber }
            } else {
              -1
            }
            val previousReadingLesson = if (currentReadingPos > 0) {
              lessonsWithReading[currentReadingPos - 1]
            } else {
              null
            }
            val nextReadingLesson = if (currentReadingPos in 0 until lessonsWithReading.lastIndex) {
              lessonsWithReading[currentReadingPos + 1]
            } else {
              null
            }

            if (previousReadingLesson != null || nextReadingLesson != null) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                if (previousReadingLesson != null) {
                  Surface(
                    onClick = { selectedLessonIds = setOf(previousReadingLesson.id) },
                    shape = RoundedCornerShape(26.dp),
                    color = SoftPurplePillBg,
                    border = BorderStroke(1.dp, SoftPurpleBorder),
                    modifier = Modifier
                      .weight(if (nextReadingLesson != null) 0.9f else 1f)
                      .height(50.dp)
                      .testTag("sentence_previous_lesson_button")
                  ) {
                    Row(
                      modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                      horizontalArrangement = Arrangement.Center,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = BrandPurple,
                        modifier = Modifier.size(20.dp)
                      )
                      Spacer(modifier = Modifier.width(2.dp))
                      Text(
                        text = if (nextReadingLesson != null) {
                          previousReadingLesson.title
                        } else {
                          "Previous · ${previousReadingLesson.title}"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPurple,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    }
                  }
                }

                if (nextReadingLesson != null) {
                  Button(
                    onClick = { selectedLessonIds = setOf(nextReadingLesson.id) },
                    modifier = Modifier
                      .weight(if (previousReadingLesson != null) 1.35f else 1f)
                      .height(50.dp)
                      .testTag("sentence_next_lesson_button"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = BrandPurple,
                      contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                  ) {
                    Text(
                      text = "Next Lesson · ${nextReadingLesson.title}",
                      fontSize = 14.5.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                      contentDescription = null,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                }
              }
            }

            // Compact Kanji Inspector Bottom Sheet
            val activeLookup = selectedKanjiLookup
            if (isKanjiPopupEnabled && activeLookup != null) {
              StoryKanjiBottomSheet(
                lookupResult = activeLookup,
                onDismiss = {
                  selectedKanjiLookup = null
                  selectedParagraphIndex = null
                  selectedCharIndex = null
                }
              )
            }

            Spacer(modifier = Modifier.height(16.dp))
          }
        }
      }
    }
  }
}

@Composable
fun KanjiQuizScreen(
  selectedLevel: String,
  lessonsForLevel: List<KanjiLesson>,
  contentVersion: Int = 0,
  hiddenQuizWords: Set<String> = emptySet(),
  deletedQuizWords: Set<String> = emptySet(),
  onHideQuizWord: (String) -> Unit = {},
  onUnhideQuizWord: (String) -> Unit = {},
  onUnhideAllQuizWords: (Set<String>?) -> Unit = {},
  onDeleteQuizWord: (String) -> Unit = {},
  onBack: () -> Unit,
  onPlayAudio: (String) -> Unit,
  onQuizCompleted: (Int, Set<Int>) -> Unit,
  modifier: Modifier = Modifier
) {
  val coroutineScope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  // Step 1: Lesson Selection state (user can pick 1 lesson, multiple lessons, or All Lessons)
  var selectedLessonIds by remember(selectedLevel, lessonsForLevel) {
    mutableStateOf(lessonsForLevel.map { it.id }.toSet())
  }
  var isQuizStarted by remember { mutableStateOf(false) }

  // Hidden quiz words sheet & Delete confirmation dialog state
  var showHiddenWordsSheet by remember { mutableStateOf(false) }
  var isHiddenSheetScoped by remember { mutableStateOf(false) }
  var pendingDeleteQuestion by remember { mutableStateOf<KanjiQuizQuestion?>(null) }

  // Quiz session state
  var quizSessionKey by remember { mutableIntStateOf(0) }
  var currentQuestionIndex by remember { mutableIntStateOf(0) }
  var isFinished by remember { mutableStateOf(false) }

  // Per-question state tracking keyed by question.id so hiding a word never shifts score/state
  val selectedOptionsMap = remember(quizSessionKey) { mutableStateMapOf<String, String>() }
  val meaningRevealedMap = remember(quizSessionKey) { mutableStateMapOf<String, Boolean>() }
  val readingRevealedMap = remember(quizSessionKey) { mutableStateMapOf<String, Boolean>() }
  // questionResultMap: true = correct, false = wrong
  val questionResultMap = remember(quizSessionKey) { mutableStateMapOf<String, Boolean>() }
  var pendingAutoAdvanceQuestionId by remember(quizSessionKey) { mutableStateOf<String?>(null) }

  // "Hide Options" / "Options Hidden" mode & Recall Timer (3s / 5s) matching Vocab Start Drill
  var hideMcqOptions by remember { mutableStateOf(false) }
  var timerSeconds by remember { mutableStateOf<Int?>(null) }
  var timerRemainingSeconds by remember { mutableIntStateOf(0) }
  var timerPaused by remember { mutableStateOf(false) }

  fun resetQuizSession() {
    quizSessionKey++
    currentQuestionIndex = 0
    isFinished = false
    timerPaused = false
  }

  BackHandler {
    if (isQuizStarted) {
      isQuizStarted = false
      isFinished = false
      currentQuestionIndex = 0
    } else {
      onBack()
    }
  }

  val allLessonIds = remember(lessonsForLevel) { lessonsForLevel.map { it.id }.toSet() }
  val isAllSelected = selectedLessonIds.size == allLessonIds.size && allLessonIds.isNotEmpty()

  val selectedLessons = remember(lessonsForLevel, selectedLessonIds) {
    lessonsForLevel.filter { selectedLessonIds.contains(it.id) }
  }

  val selectedRawQuizPool = remember(lessonsForLevel, selectedLessons, contentVersion) {
    KanjiQuizGenerator.buildQuestions(lessonsForLevel, selectedLessons)
  }

  val selectedAvailableQuizPool = remember(selectedRawQuizPool, deletedQuizWords) {
    selectedRawQuizPool.filterNot { deletedQuizWords.contains(it.fullWord) }
  }

  val selectedQuizPool = remember(selectedAvailableQuizPool, hiddenQuizWords) {
    selectedAvailableQuizPool.filterNot { hiddenQuizWords.contains(it.fullWord) }
  }

  val selectedHiddenQuestions = remember(selectedAvailableQuizPool, hiddenQuizWords) {
    selectedAvailableQuizPool.filter { hiddenQuizWords.contains(it.fullWord) }
  }

  val lessonRawQuestions = remember(lessonsForLevel, contentVersion, deletedQuizWords) {
    lessonsForLevel.associate { lesson ->
      val nonDeleted = KanjiQuizGenerator.buildQuestions(lessonsForLevel, listOf(lesson))
        .filterNot { deletedQuizWords.contains(it.fullWord) }
      lesson.id to nonDeleted
    }
  }

  val allLevelQuizPool = remember(lessonsForLevel, contentVersion) {
    KanjiQuizGenerator.buildQuestions(lessonsForLevel, lessonsForLevel)
  }

  val allLevelAvailableQuizPool = remember(allLevelQuizPool, deletedQuizWords) {
    allLevelQuizPool.filterNot { deletedQuizWords.contains(it.fullWord) }
  }

  val allLevelHiddenQuestions = remember(allLevelAvailableQuizPool, hiddenQuizWords) {
    allLevelAvailableQuizPool.filter { hiddenQuizWords.contains(it.fullWord) }
  }

  val allLevelVisibleCount = (allLevelAvailableQuizPool.size - allLevelHiddenQuestions.size).coerceAtLeast(0)

  val levelDistractorPool = remember(lessonsForLevel, contentVersion) {
    KanjiQuizGenerator.buildDistractorPool(lessonsForLevel)
  }

  val selectedLessonsSummary = remember(selectedLessons, isAllSelected) {
    when {
      isAllSelected -> "All Lessons"
      selectedLessons.size == 1 -> selectedLessons.first().title
      else -> selectedLessons.joinToString(", ") { "L${it.lessonNumber}" }
    }
  }

  @Composable
  fun RenderHiddenQuizSheet() {
    if (!showHiddenWordsSheet) return
    val canScope = !isAllSelected && selectedLessons.isNotEmpty()
    val effectiveScoped = canScope && isHiddenSheetScoped
    val itemsToShow = if (effectiveScoped) selectedHiddenQuestions else allLevelHiddenQuestions
    HiddenQuizWordsBottomSheet(
      level = selectedLevel,
      items = itemsToShow,
      scopedLabel = if (canScope) selectedLessonsSummary else null,
      isScoped = effectiveScoped,
      onToggleScope = if (canScope) {
        { isHiddenSheetScoped = !isHiddenSheetScoped }
      } else {
        null
      },
      onUnhide = { word -> onUnhideQuizWord(word) },
      onUnhideAll = {
        if (effectiveScoped) {
          onUnhideAllQuizWords(selectedHiddenQuestions.map { it.fullWord }.toSet())
        } else {
          onUnhideAllQuizWords(allLevelHiddenQuestions.map { it.fullWord }.toSet())
        }
      },
      onDismiss = { showHiddenWordsSheet = false }
    )
  }

  // Step 1 UI: Lesson Selector Screen before starting the quiz
  if (!isQuizStarted) {
    Scaffold(
      modifier = modifier
        .fillMaxSize()
        .background(MainBackground),
      containerColor = MainBackground,
      bottomBar = {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
          color = CardSurface,
          shadowElevation = 8.dp,
          border = BorderStroke(1.dp, BorderOutline)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp)
          ) {
            Button(
              onClick = {
                if (selectedQuizPool.isNotEmpty()) {
                  resetQuizSession()
                  isQuizStarted = true
                }
              },
              enabled = selectedQuizPool.isNotEmpty(),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("start_selected_lessons_quiz_button"),
              shape = RoundedCornerShape(25.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = BrandPurple,
                contentColor = Color.White,
                disabledContainerColor = BorderOutline,
                disabledContentColor = SecondaryText
              )
            ) {
              val buttonLabel = when {
                selectedLessons.isEmpty() -> "Select at least 1 lesson"
                selectedQuizPool.isEmpty() && selectedHiddenQuestions.isNotEmpty() -> "All words hidden · Unhide to start"
                selectedQuizPool.isEmpty() && selectedAvailableQuizPool.isEmpty() -> "All words deleted on this device"
                isAllSelected -> "Start Quiz · All Lessons (${selectedQuizPool.size} Words)"
                selectedLessons.size == 1 -> "Start ${selectedLessons.first().title} Quiz (${selectedQuizPool.size} Words)"
                else -> "Start Quiz · ${selectedLessons.size} Lessons (${selectedQuizPool.size} Words)"
              }
              Text(
                text = buttonLabel,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp
              )
            }
          }
        }
      }
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .statusBarsPadding()
      ) {
        // Top Bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("quiz_back_button")
          ) {
            Icon(
              Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = PrimaryText
            )
          }

          Spacer(modifier = Modifier.width(4.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "$selectedLevel Kanji Quiz",
              fontSize = 20.sp,
              fontWeight = FontWeight.Bold,
              color = PrimaryText
            )
            Text(
              text = "Select lessons for your quiz or choose All Lessons",
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = SecondaryText
            )
          }

          val hiddenTotal = allLevelHiddenQuestions.size
          Surface(
            onClick = {
              isHiddenSheetScoped = false
              showHiddenWordsSheet = true
            },
            shape = RoundedCornerShape(18.dp),
            color = if (hiddenTotal > 0) BrandPurpleLight else CardSurface,
            border = BorderStroke(
              1.dp,
              if (hiddenTotal > 0) BrandPurple.copy(alpha = 0.45f) else BorderOutline
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("quiz_setup_hidden_chip")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
              Icon(
                imageVector = Icons.Default.VisibilityOff,
                contentDescription = "Manage hidden quiz words",
                tint = if (hiddenTotal > 0) BrandPurple else SecondaryText,
                modifier = Modifier.size(16.dp)
              )
              Text(
                text = "Hidden ($hiddenTotal)",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (hiddenTotal > 0) BrandPurple else SecondaryText,
                maxLines = 1
              )
            }
          }
        }

        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp)
        ) {
          // 1. "All Lessons" Selection Card
          item {
            val totalKanjiInLevel = lessonsForLevel.sumOf { it.kanjiList.size }
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  selectedLessonIds = if (isAllSelected) {
                    emptySet()
                  } else {
                    allLessonIds
                  }
                }
                .testTag("quiz_select_all_lessons_card"),
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isAllSelected) BrandPurpleVeryLight else CardSurface
              ),
              border = BorderStroke(
                width = if (isAllSelected) 1.6.dp else 1.dp,
                color = if (isAllSelected) BrandPurple else BorderOutline
              )
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isAllSelected) BrandPurple else CardSurface)
                    .border(
                      1.5.dp,
                      if (isAllSelected) BrandPurple else Color(0xFFC5C6D0),
                      CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  if (isAllSelected) {
                    Icon(
                      Icons.Default.Check,
                      contentDescription = "Selected",
                      tint = Color.White,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "All Lessons (${lessonsForLevel.size} Lessons)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = if (allLevelHiddenQuestions.isNotEmpty()) {
                      "Mix $allLevelVisibleCount words (${allLevelHiddenQuestions.size} hidden) in $selectedLevel"
                    } else {
                      "Mix $allLevelVisibleCount words across $totalKanjiInLevel Kanji in $selectedLevel"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                  )
                }

                OutlinedButton(
                  onClick = {
                    if (allLevelVisibleCount > 0) {
                      selectedLessonIds = allLessonIds
                      resetQuizSession()
                      isQuizStarted = true
                    } else if (allLevelHiddenQuestions.isNotEmpty()) {
                      isHiddenSheetScoped = false
                      showHiddenWordsSheet = true
                    }
                  },
                  enabled = allLevelVisibleCount > 0 || allLevelHiddenQuestions.isNotEmpty(),
                  modifier = Modifier.heightIn(min = 48.dp),
                  border = BorderStroke(1.dp, if (allLevelVisibleCount > 0 || allLevelHiddenQuestions.isNotEmpty()) BrandPurple else BorderOutline),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isAllSelected) BrandPurple else CardSurface,
                    contentColor = if (isAllSelected) Color.White else BrandPurple
                  )
                ) {
                  Text(
                    text = when {
                      allLevelVisibleCount > 0 -> "Start All"
                      allLevelHiddenQuestions.isNotEmpty() -> "Unhide"
                      else -> "Empty"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
          }

          // Section Header: Individual Lessons
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Select Lessons (${selectedLessons.size}/${lessonsForLevel.size} selected)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
              )

              Text(
                text = if (selectedLessonIds.isNotEmpty()) "Clear" else "Select All",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = BrandPurple,
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable {
                    selectedLessonIds = if (selectedLessonIds.isNotEmpty()) emptySet() else allLessonIds
                  }
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }

          // 2. Lesson Cards
          items(lessonsForLevel, key = { it.id }) { lesson ->
            val isLessonSelected = selectedLessonIds.contains(lesson.id)
            val kanjiPreview = lesson.kanjiList.joinToString(" ") { it.character }

            Card(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  selectedLessonIds = if (isLessonSelected) {
                    selectedLessonIds - lesson.id
                  } else {
                    selectedLessonIds + lesson.id
                  }
                }
                .testTag("quiz_lesson_card_${lesson.id}"),
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isLessonSelected) BrandPurpleVeryLight else CardSurface
              ),
              border = BorderStroke(
                width = if (isLessonSelected) 1.5.dp else 1.dp,
                color = if (isLessonSelected) BrandPurple else BorderOutline
              )
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isLessonSelected) BrandPurple else CardSurface)
                    .border(
                      1.5.dp,
                      if (isLessonSelected) BrandPurple else SecondaryText.copy(alpha = 0.5f),
                      CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  if (isLessonSelected) {
                    Icon(
                      Icons.Default.Check,
                      contentDescription = "Selected",
                      tint = Color.White,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Text(
                      text = lesson.title,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = PrimaryText
                    )
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = BrandPurpleLight
                    ) {
                      val rawForLesson = lessonRawQuestions[lesson.id].orEmpty()
                      val hiddenForLesson = rawForLesson.count { hiddenQuizWords.contains(it.fullWord) }
                      val visibleForLesson = (rawForLesson.size - hiddenForLesson).coerceAtLeast(0)
                      val badgeLabel = when {
                        rawForLesson.isEmpty() -> "All deleted"
                        hiddenForLesson > 0 -> "$visibleForLesson words · $hiddenForLesson hidden"
                        else -> "${lesson.kanjiList.size} kanji · $visibleForLesson words"
                      }
                      Text(
                        text = badgeLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPurple,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(4.dp))

                  Text(
                    text = kanjiPreview,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val rawForLessonBtn = lessonRawQuestions[lesson.id].orEmpty()
                val visibleForLessonBtn = rawForLessonBtn.count { !hiddenQuizWords.contains(it.fullWord) }
                val hiddenForLessonBtn = rawForLessonBtn.count { hiddenQuizWords.contains(it.fullWord) }
                OutlinedButton(
                  onClick = {
                    selectedLessonIds = setOf(lesson.id)
                    if (visibleForLessonBtn > 0) {
                      resetQuizSession()
                      isQuizStarted = true
                    } else if (hiddenForLessonBtn > 0) {
                      isHiddenSheetScoped = true
                      showHiddenWordsSheet = true
                    }
                  },
                  enabled = visibleForLessonBtn > 0 || hiddenForLessonBtn > 0,
                  modifier = Modifier.heightIn(min = 48.dp),
                  border = BorderStroke(1.dp, BorderOutline),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardSurface,
                    contentColor = BrandPurple
                  )
                ) {
                  Text(
                    text = when {
                      visibleForLessonBtn > 0 -> "Quiz"
                      hiddenForLessonBtn > 0 -> "Unhide"
                      else -> "Empty"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
          }
        }
      }
    }
    RenderHiddenQuizSheet()
    return
  }

  // Step 2 UI: Active Quiz for the selected lesson(s)
  // Keep shuffle order stable for the session even as user hides or unhides words.
  val sessionQuestions = remember(quizSessionKey, selectedLessons, contentVersion) {
    selectedRawQuizPool.shuffled()
  }

  val questions = remember(sessionQuestions, hiddenQuizWords, deletedQuizWords) {
    sessionQuestions.filterNot {
      deletedQuizWords.contains(it.fullWord) || hiddenQuizWords.contains(it.fullWord)
    }
  }

  // Graceful empty state when every word in the active quiz selection has been hidden or deleted
  if (questions.isEmpty()) {
    val hasHiddenInSelection = selectedHiddenQuestions.isNotEmpty()
    Scaffold(
      modifier = modifier
        .fillMaxSize()
        .background(MainBackground),
      containerColor = MainBackground,
      snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .statusBarsPadding()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_all_words_hidden_card"),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = CardSurface),
          border = BorderStroke(1.dp, BorderOutline)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(if (hasHiddenInSelection) BrandPurpleVeryLight else Color(0xFFFEE2E2)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = if (hasHiddenInSelection) Icons.Default.VisibilityOff else Icons.Default.DeleteOutline,
                contentDescription = null,
                tint = if (hasHiddenInSelection) BrandPurple else Color(0xFFEF4444),
                modifier = Modifier.size(28.dp)
              )
            }
            Text(
              text = if (hasHiddenInSelection) {
                "All words in this quiz are hidden"
              } else {
                "No quiz words left"
              },
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = PrimaryText,
              textAlign = TextAlign.Center
            )
            Text(
              text = if (hasHiddenInSelection) {
                "Unhide words anytime when they become relevant again."
              } else {
                "You deleted these quiz cards on this device. Reinstall the app to restore them."
              },
              fontSize = 13.5.sp,
              color = SecondaryText,
              textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (hasHiddenInSelection) {
              Button(
                onClick = {
                  isHiddenSheetScoped = !isAllSelected
                  showHiddenWordsSheet = true
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("quiz_manage_hidden_empty_button"),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = BrandPurple,
                  contentColor = Color.White
                )
              ) {
                Text(
                  text = "Manage Hidden Words (${allLevelHiddenQuestions.size})",
                  fontWeight = FontWeight.Bold
                )
              }
            }
            OutlinedButton(
              onClick = {
                isQuizStarted = false
                isFinished = false
                currentQuestionIndex = 0
              },
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
              shape = RoundedCornerShape(24.dp),
              border = BorderStroke(1.dp, BorderOutline)
            ) {
              Text(
                text = "Back to Lessons",
                color = PrimaryText,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }
      }
    }
    RenderHiddenQuizSheet()
    return
  }

  val safeQuestionIndex = currentQuestionIndex.coerceIn(0, questions.lastIndex)
  if (safeQuestionIndex != currentQuestionIndex) {
    LaunchedEffect(safeQuestionIndex) {
      currentQuestionIndex = safeQuestionIndex
    }
  }

  val currentQuestion = questions[safeQuestionIndex]
  val currentQuestionId = currentQuestion.id
  val selectedOption = selectedOptionsMap[currentQuestionId]
  val isMeaningRevealed = meaningRevealedMap[currentQuestionId] == true
  val isQuestionAnswered = questionResultMap.containsKey(currentQuestionId)
  val isAnsweredWrong = selectedOption != null && selectedOption != currentQuestion.meaning

  val activeQuestionIds = remember(questions) { questions.map { it.id }.toSet() }
  val correctCount = questionResultMap.count { it.key in activeQuestionIds && it.value }
  val wrongCount = questionResultMap.count { it.key in activeQuestionIds && !it.value }

  val options = remember(quizSessionKey, currentQuestionId, levelDistractorPool) {
    KanjiQuizGenerator.pickOptions(
      correctMeaning = currentQuestion.meaning,
      preferredPool = selectedRawQuizPool.map { it.meaning }.distinct(),
      fallbackPool = levelDistractorPool
    )
  }

  fun advanceToNextOrFinish(countUnansweredRecallAsCorrect: Boolean) {
    if (countUnansweredRecallAsCorrect && hideMcqOptions && !questionResultMap.containsKey(currentQuestionId)) {
      questionResultMap[currentQuestionId] = !isMeaningRevealed
    }
    if (safeQuestionIndex < questions.size - 1) {
      currentQuestionIndex = safeQuestionIndex + 1
    } else {
      val finalCorrect = questionResultMap.count { it.key in activeQuestionIds && it.value }
      val scorePercent = ((finalCorrect.toFloat() / questions.size.toFloat()) * 100).toInt()
      onQuizCompleted(scorePercent, questions.map { it.kanjiNumber }.toSet())
      isFinished = true
    }
  }

  // Auto-advance directly to the next question only right after actively choosing the CORRECT option
  LaunchedEffect(pendingAutoAdvanceQuestionId, currentQuestionId, quizSessionKey, hideMcqOptions) {
    if (hideMcqOptions) return@LaunchedEffect
    if (pendingAutoAdvanceQuestionId != currentQuestionId) return@LaunchedEffect
    delay(300)
    if (pendingAutoAdvanceQuestionId == currentQuestionId) {
      pendingAutoAdvanceQuestionId = null
      advanceToNextOrFinish(countUnansweredRecallAsCorrect = false)
    }
  }

  // Recall Timer (3s or 5s) when Options Hidden is active
  LaunchedEffect(currentQuestionId, hideMcqOptions, timerSeconds, quizSessionKey, isFinished) {
    val secs = timerSeconds
    if (!hideMcqOptions || secs == null || isFinished) {
      timerRemainingSeconds = 0
      return@LaunchedEffect
    }
    timerRemainingSeconds = secs
    timerPaused = false
  }

  LaunchedEffect(
    currentQuestionId,
    hideMcqOptions,
    timerSeconds,
    timerPaused,
    isMeaningRevealed,
    isQuestionAnswered,
    isFinished
  ) {
    val secs = timerSeconds
    if (!hideMcqOptions || secs == null || timerPaused || isMeaningRevealed || isQuestionAnswered || isFinished) {
      return@LaunchedEffect
    }
    while (timerRemainingSeconds > 0) {
      delay(1000)
      if (timerPaused || isMeaningRevealed || isQuestionAnswered || !hideMcqOptions) return@LaunchedEffect
      timerRemainingSeconds--
      if (timerRemainingSeconds <= 0) {
        // Timer reached 0: auto-advance (counts as known unless meaning was checked)
        advanceToNextOrFinish(countUnansweredRecallAsCorrect = true)
        return@LaunchedEffect
      }
    }
  }

  val scrollState = rememberScrollState()
  LaunchedEffect(currentQuestionId) {
    scrollState.scrollTo(0)
  }

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .background(MainBackground),
    containerColor = MainBackground,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    bottomBar = {
      if (!isFinished) {
        val showNextButton = hideMcqOptions || isQuestionAnswered
        // Unified clean bottom bar: [ ← Prev ]   [ Next → ]
        Surface(
          shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
          color = CardSurface,
          border = BorderStroke(1.dp, BorderOutline)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedButton(
              onClick = {
                if (safeQuestionIndex > 0) {
                  pendingAutoAdvanceQuestionId = null
                  currentQuestionIndex = safeQuestionIndex - 1
                }
              },
              enabled = safeQuestionIndex > 0,
              shape = RoundedCornerShape(24.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_previous_question"),
              border = BorderStroke(
                1.dp,
                if (safeQuestionIndex > 0) BorderOutline else BorderOutline.copy(alpha = 0.6f)
              ),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CardSurface,
                contentColor = PrimaryText,
                disabledContentColor = SecondaryText.copy(alpha = 0.4f)
              )
            ) {
              Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("Prev", fontWeight = FontWeight.SemiBold)
            }

            if (showNextButton) {
              Button(
                onClick = {
                  pendingAutoAdvanceQuestionId = null
                  advanceToNextOrFinish(countUnansweredRecallAsCorrect = hideMcqOptions)
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = BrandPurple,
                  contentColor = Color.White
                ),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag(if (hideMcqOptions) "btn_next_question" else "quiz_next_question_button")
              ) {
                Text(
                  text = if (safeQuestionIndex == questions.lastIndex) "Finish" else "Next",
                  fontWeight = FontWeight.Bold
                )
                if (safeQuestionIndex < questions.lastIndex) {
                  Spacer(modifier = Modifier.width(4.dp))
                  Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            }
          }
        }
      }
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .statusBarsPadding()
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // 1. Top Bar: <- Lessons | CHAPTER / LEVEL | Lessons button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = {
            isQuizStarted = false
            isFinished = false
            currentQuestionIndex = 0
          },
          modifier = Modifier.testTag("quiz_active_back_button")
        ) {
          Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back to Lesson Selection",
            tint = PrimaryText
          )
        }

        Spacer(modifier = Modifier.width(4.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "$selectedLevel Quiz · $selectedLessonsSummary",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = if (isFinished) "Quiz Completed" else "Question ${safeQuestionIndex + 1} of ${questions.size}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrandPurple
          )
        }

        OutlinedButton(
          onClick = {
            isQuizStarted = false
            isFinished = false
            currentQuestionIndex = 0
          },
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, BorderOutline),
          colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CardSurface,
            contentColor = BrandPurple
          )
        ) {
          Text(
            text = "Lessons",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      if (isFinished) {
        val scorePercent = ((correctCount.toFloat() / questions.size.toFloat()) * 100).toInt()
        Spacer(modifier = Modifier.height(12.dp))
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = CardSurface),
          border = BorderStroke(1.dp, BorderOutline)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              Icons.Default.CheckCircle,
              contentDescription = null,
              tint = BrandPurple,
              modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "Quiz Complete!",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.ExtraBold,
              color = PrimaryText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "$selectedLevel · $selectedLessonsSummary",
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium,
              color = SecondaryText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "You scored $correctCount / ${questions.size} ($scorePercent%)",
              fontSize = 16.sp,
              fontWeight = FontWeight.SemiBold,
              color = BrandPurple
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = { resetQuizSession() },
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp),
                border = BorderStroke(1.dp, BorderOutline),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = CardSurface,
                  contentColor = BrandPurple
                )
              ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Retry", fontWeight = FontWeight.SemiBold)
              }

              Button(
                onClick = {
                  isQuizStarted = false
                  isFinished = false
                  currentQuestionIndex = 0
                },
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = BrandPurple,
                  contentColor = Color.White
                )
              ) {
                Text("Change Lessons", fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }
      } else {
        // 2. Progress Bar
        LinearProgressIndicator(
          progress = { (safeQuestionIndex + 1).toFloat() / questions.size.toFloat() },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
          color = BrandPurple,
          trackColor = BorderOutline,
          strokeCap = StrokeCap.Round
        )

        // 3. Subtitle Row: Lesson name on left, optional Hidden (N) pill in middle, "1 of 30" on right
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = selectedLessonsSummary,
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText
          )
          if (allLevelHiddenQuestions.isNotEmpty()) {
            Surface(
              onClick = {
                isHiddenSheetScoped = !isAllSelected && selectedHiddenQuestions.isNotEmpty()
                showHiddenWordsSheet = true
              },
              shape = RoundedCornerShape(14.dp),
              color = BrandPurpleLight,
              border = BorderStroke(1.dp, BrandPurple.copy(alpha = 0.35f)),
              modifier = Modifier
                .heightIn(min = 32.dp)
                .testTag("quiz_active_hidden_chip")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.VisibilityOff,
                  contentDescription = "Manage hidden quiz words",
                  tint = BrandPurple,
                  modifier = Modifier.size(13.dp)
                )
                Text(
                  text = "Hidden (${allLevelHiddenQuestions.size})",
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = BrandPurple
                )
              }
            }
          }
          Text(
            text = "${safeQuestionIndex + 1} of ${questions.size}",
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText
          )
        }

        // 4. [ Hide Options / Options Hidden ] toggle button + Live Score (✓ 0   × 0)
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          OutlinedButton(
            onClick = {
              hideMcqOptions = !hideMcqOptions
              if (!hideMcqOptions) {
                timerSeconds = null
                timerPaused = true
              }
            },
            modifier = Modifier.testTag("toggle_hide_options_button"),
            border = BorderStroke(1.dp, BorderOutline),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = CardSurface,
              contentColor = BrandPurple
            )
          ) {
            Icon(
              imageVector = if (hideMcqOptions) Icons.Default.VisibilityOff else Icons.Default.Visibility,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = BrandPurple
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (hideMcqOptions) "Options Hidden" else "Hide Options",
              fontWeight = FontWeight.SemiBold
            )
          }

          Text(
            text = "✓ $correctCount   × $wrongCount",
            color = QuizGreen,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
          )
        }

        // 5. Timer selector row ("Timer": [ 3s ] [ 5s ]) when Options Hidden is active
        if (hideMcqOptions && timerSeconds == null) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Timer",
              style = MaterialTheme.typography.labelMedium,
              color = SecondaryText
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              listOf(3, 5).forEach { seconds ->
                OutlinedButton(
                  onClick = {
                    timerSeconds = seconds
                    timerRemainingSeconds = seconds
                    timerPaused = false
                  },
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("select_timer_$seconds"),
                  border = BorderStroke(1.dp, BorderOutline),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardSurface,
                    contentColor = BrandPurple
                  )
                ) {
                  Text(
                    text = "${seconds}s",
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
          }
        }

        // 6. Main Kanji Prompt Card (matching screenshot 2 when Options Hidden, or clean card when MCQ)
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_question_prompt"),
          shape = RoundedCornerShape(28.dp),
          colors = CardDefaults.cardColors(containerColor = CardSurface),
          border = BorderStroke(1.dp, BorderOutline)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(
                start = 20.dp,
                end = 20.dp,
                top = 10.dp,
                bottom = if (hideMcqOptions) 26.dp else 22.dp
              ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            // Top control row inside prompt card: Lesson badge / Timer on left, Hide button on right
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              if (hideMcqOptions && timerSeconds != null) {
                TextButton(
                  onClick = {
                    timerSeconds = null
                    timerPaused = true
                  },
                  modifier = Modifier.heightIn(min = 48.dp)
                ) {
                  Text(
                    text = "Change timer (${timerSeconds}s)",
                    fontSize = 12.sp,
                    color = SecondaryText
                  )
                }
              } else {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = CardSurfaceElevated,
                  border = BorderStroke(1.dp, BorderOutline)
                ) {
                  Text(
                    text = "Lesson ${currentQuestion.lessonNumber}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SecondaryText,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                  )
                }
              }

              Row(verticalAlignment = Alignment.CenterVertically) {
                if (hideMcqOptions && timerSeconds != null) {
                  Text(
                    text = if (isMeaningRevealed || isQuestionAnswered) {
                      "Timer stopped"
                    } else {
                      "${timerRemainingSeconds.coerceAtLeast(1)}s"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BrandPurple,
                    modifier = Modifier.testTag("recall_countdown")
                  )
                  IconButton(
                    onClick = { timerPaused = !timerPaused },
                    enabled = !isMeaningRevealed && !isQuestionAnswered,
                    modifier = Modifier.testTag("toggle_timer_pause")
                  ) {
                    Icon(
                      imageVector = if (timerPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                      contentDescription = if (timerPaused) "Resume timer" else "Pause timer",
                      tint = PrimaryText
                    )
                  }
                }

                // Hide this word from Kanji Quiz (with Undo snackbar)
                IconButton(
                  onClick = {
                    val hiddenWord = currentQuestion
                    val restoreIndex = safeQuestionIndex
                    if (pendingAutoAdvanceQuestionId == hiddenWord.id) {
                      pendingAutoAdvanceQuestionId = null
                    }
                    onHideQuizWord(hiddenWord.fullWord)
                    if (safeQuestionIndex >= questions.size - 1 && safeQuestionIndex > 0) {
                      currentQuestionIndex = safeQuestionIndex - 1
                    }
                    coroutineScope.launch {
                      snackbarHostState.currentSnackbarData?.dismiss()
                      val result = snackbarHostState.showSnackbar(
                        message = "Hidden '${hiddenWord.displayWord}' from quiz",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                      )
                      if (result == SnackbarResult.ActionPerformed) {
                        onUnhideQuizWord(hiddenWord.fullWord)
                        currentQuestionIndex = restoreIndex
                      }
                    }
                  },
                  modifier = Modifier.testTag("quiz_hide_word_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.VisibilityOff,
                    contentDescription = "Hide ${currentQuestion.displayWord} from quiz",
                    tint = SecondaryText,
                    modifier = Modifier.size(20.dp)
                  )
                }

                // Delete this card locally on this device only (restored only if app is reinstalled)
                IconButton(
                  onClick = {
                    timerPaused = true
                    pendingDeleteQuestion = currentQuestion
                  },
                  modifier = Modifier.testTag("quiz_delete_word_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete ${currentQuestion.displayWord} from quiz",
                    tint = Color(0xFFEF4444).copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                  )
                }
              }
            }

            Text(
              text = "What does this Japanese word mean?",
              style = MaterialTheme.typography.bodyMedium,
              textAlign = TextAlign.Center,
              color = SecondaryText
            )

            val wordFontSize = when {
              currentQuestion.displayWord.length <= 1 -> if (hideMcqOptions) 58.sp else 52.sp
              currentQuestion.displayWord.length <= 3 -> if (hideMcqOptions) 44.sp else 38.sp
              currentQuestion.displayWord.length <= 5 -> if (hideMcqOptions) 34.sp else 30.sp
              else -> if (hideMcqOptions) 28.sp else 25.sp
            }

            if (hideMcqOptions) {
              Text(
                text = currentQuestion.displayWord,
                fontSize = wordFontSize,
                fontWeight = FontWeight.ExtraBold,
                color = PrimaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("text_prompt_main")
              )
            } else {
              Box(
                modifier = Modifier
                  .widthIn(min = 104.dp)
                  .heightIn(min = 96.dp)
                  .clip(RoundedCornerShape(20.dp))
                  .background(BrandPurpleVeryLight)
                  .border(1.5.dp, SoftPurpleBorder, RoundedCornerShape(20.dp))
                  .clickable { onPlayAudio(currentQuestion.fullWord) }
                  .padding(horizontal = 24.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = currentQuestion.displayWord,
                  fontSize = wordFontSize,
                  fontWeight = FontWeight.Bold,
                  color = PrimaryText,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.testTag("text_prompt_main")
                )
              }
            }

            val isReadingRevealed = readingRevealedMap[currentQuestionId] == true
            Surface(
              onClick = {
                readingRevealedMap[currentQuestionId] = !isReadingRevealed
              },
              shape = RoundedCornerShape(18.dp),
              color = if (isReadingRevealed) BrandPurpleVeryLight else CardSurfaceElevated,
              border = BorderStroke(
                1.dp,
                if (isReadingRevealed) SoftPurpleBorder else BorderOutline
              ),
              modifier = Modifier
                .heightIn(min = 36.dp)
                .testTag("toggle_reading_visibility_button")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Icon(
                  imageVector = if (isReadingRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                  contentDescription = if (isReadingRevealed) "Hide reading" else "Show reading",
                  tint = if (isReadingRevealed) BrandPurple.copy(alpha = 0.7f) else BrandPurple,
                  modifier = Modifier.size(15.dp)
                )
                Text(
                  text = if (isReadingRevealed) {
                    if (hideMcqOptions) "[${currentQuestion.reading}]" else currentQuestion.reading
                  } else {
                    "Show reading"
                  },
                  fontSize = if (isReadingRevealed) 15.sp else 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = BrandPurple,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.testTag("text_prompt_subtext")
                )
              }
            }

            TextButton(
              onClick = { onPlayAudio(currentQuestion.fullWord) }
            ) {
              Icon(
                Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = null,
                tint = BrandPurple,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Listen Pronunciation",
                color = BrandPurple,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }

        // 7. Either Recall "Check Meaning" Card (when Options Hidden) OR Multiple-Choice Options
        if (hideMcqOptions) {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BorderOutline)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
              Text(
                text = "Know it? Tap Next. Check Meaning counts as wrong.",
                textAlign = TextAlign.Center,
                color = PrimaryText,
                style = MaterialTheme.typography.bodyMedium
              )

              if (isMeaningRevealed) {
                Text(
                  text = currentQuestion.meaning,
                  fontSize = 26.sp,
                  fontWeight = FontWeight.Bold,
                  color = PrimaryText,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.testTag("text_revealed_meaning")
                )
                Text(
                  text = "Added to mistakes",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFEF4444)
                )
              } else {
                Button(
                  onClick = {
                    meaningRevealedMap[currentQuestionId] = true
                    readingRevealedMap[currentQuestionId] = true
                    questionResultMap[currentQuestionId] = false
                    timerPaused = true
                  },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = QuizOrange,
                    contentColor = Color.White
                  ),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .heightIn(min = 46.dp)
                    .testTag("btn_check_meaning")
                ) {
                  Icon(
                    Icons.Default.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Check Meaning",
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }
        } else {
          // Answer Options (Multiple Choice)
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            val darkMode = isKanjiDarkTheme
            options.forEach { option ->
              val isSelected = selectedOption == option
              val isCorrect = option == currentQuestion.meaning
              val containerColor = when {
                selectedOption == null -> CardSurface
                isCorrect -> if (darkMode) Color(0xFF064E3B) else Color(0xFFECFDF5)
                isSelected -> if (darkMode) Color(0xFF7F1D1D) else Color(0xFFFEF2F2)
                else -> CardSurface
              }
              val borderColor = when {
                selectedOption == null -> BorderOutline
                isCorrect -> Color(0xFF10B981)
                isSelected -> Color(0xFFEF4444)
                else -> BorderOutline
              }

              Surface(
                onClick = {
                  if (selectedOption == null) {
                    selectedOptionsMap[currentQuestionId] = option
                    val isCorrectChoice = option == currentQuestion.meaning
                    questionResultMap[currentQuestionId] = isCorrectChoice
                    if (isCorrectChoice) {
                      pendingAutoAdvanceQuestionId = currentQuestionId
                    } else {
                      readingRevealedMap[currentQuestionId] = true
                    }
                  }
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 54.dp),
                shape = RoundedCornerShape(16.dp),
                color = containerColor,
                border = BorderStroke(1.2.dp, borderColor)
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = option,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText,
                    modifier = Modifier.weight(1f)
                  )

                  if (selectedOption != null) {
                    if (isCorrect) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isAnsweredWrong) {
                          Text(
                            text = "Correct",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                          )
                          Spacer(modifier = Modifier.width(6.dp))
                        }
                        Icon(
                          Icons.Default.Check,
                          contentDescription = "Correct",
                          tint = Color(0xFF10B981),
                          modifier = Modifier.size(20.dp)
                        )
                      }
                    } else if (isSelected) {
                      Icon(
                        Icons.Default.Close,
                        contentDescription = "Wrong",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(20.dp)
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  RenderHiddenQuizSheet()

  val toDelete = pendingDeleteQuestion
  if (toDelete != null) {
    Dialog(onDismissRequest = { pendingDeleteQuestion = null }) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("delete_quiz_word_dialog"),
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, BorderOutline)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
          Text(
            text = "Delete '${toDelete.displayWord}'?",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryText
          )

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "This card will be deleted from your quiz on this phone only. It won't show in Hidden Words — reinstall the app to bring it back.",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = SecondaryText,
            lineHeight = 20.sp
          )

          Spacer(modifier = Modifier.height(22.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedButton(
              onClick = { pendingDeleteQuestion = null },
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("delete_quiz_dialog_cancel_button"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.2.dp, BorderOutline),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CardSurfaceElevated,
                contentColor = PrimaryText
              )
            ) {
              Text(
                text = "Cancel",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              )
            }

            Button(
              onClick = {
                pendingDeleteQuestion = null
                if (pendingAutoAdvanceQuestionId == toDelete.id) {
                  pendingAutoAdvanceQuestionId = null
                }
                if (safeQuestionIndex >= questions.size - 1 && safeQuestionIndex > 0) {
                  currentQuestionIndex = safeQuestionIndex - 1
                }
                onDeleteQuizWord(toDelete.fullWord)
                coroutineScope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  snackbarHostState.showSnackbar(
                    message = "Deleted '${toDelete.displayWord}' from your device",
                    duration = SnackbarDuration.Short
                  )
                }
              },
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("delete_quiz_dialog_confirm_button"),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEF4444),
                contentColor = Color.White
              )
            ) {
              Text(
                text = "Delete",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }
  }
}
