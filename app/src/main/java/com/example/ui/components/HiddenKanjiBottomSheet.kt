package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Kanji
import com.example.data.KanjiLesson
import com.example.ui.theme.BorderOutline
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleLight
import com.example.ui.theme.BrandPurpleVeryLight
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftPurpleBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenKanjiBottomSheet(
  level: String,
  items: List<Pair<KanjiLesson, Kanji>>,
  scopedLessonTitle: String? = null,
  onUnhide: (Int) -> Unit,
  onUnhideAll: () -> Unit,
  onToggleScope: (() -> Unit)? = null,
  isScopedToLesson: Boolean = false,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CardSurface,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp)
    ) {
      // Header row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Hidden Kanji (${items.size})",
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PrimaryText
          )
          Text(
            text = if (isScopedToLesson && scopedLessonTitle != null) {
              "$scopedLessonTitle · Hidden cards skip in lessons"
            } else {
              "$level · Hidden cards skip in lessons"
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = SecondaryText
          )
        }

        if (items.isNotEmpty()) {
          TextButton(
            onClick = onUnhideAll,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("hidden_kanji_unhide_all_button")
          ) {
            Text(
              text = "Unhide All",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = BrandPurple
            )
          }
        }

        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("hidden_kanji_close_button")
        ) {
          Icon(
            Icons.Default.Close,
            contentDescription = "Close",
            tint = SecondaryText
          )
        }
      }

      if (onToggleScope != null && scopedLessonTitle != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            onClick = { if (!isScopedToLesson) onToggleScope() },
            shape = RoundedCornerShape(12.dp),
            color = if (isScopedToLesson) BrandPurpleLight else CardSurfaceElevated,
            border = BorderStroke(1.dp, if (isScopedToLesson) BrandPurple.copy(alpha = 0.4f) else BorderOutline),
            modifier = Modifier.heightIn(min = 36.dp)
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = scopedLessonTitle,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isScopedToLesson) BrandPurple else SecondaryText
              )
            }
          }

          Surface(
            onClick = { if (isScopedToLesson) onToggleScope() },
            shape = RoundedCornerShape(12.dp),
            color = if (!isScopedToLesson) BrandPurpleLight else CardSurfaceElevated,
            border = BorderStroke(1.dp, if (!isScopedToLesson) BrandPurple.copy(alpha = 0.4f) else BorderOutline),
            modifier = Modifier.heightIn(min = 36.dp)
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = "All $level",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (!isScopedToLesson) BrandPurple else SecondaryText
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (items.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp),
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
              Icons.Default.VisibilityOff,
              contentDescription = null,
              tint = BrandPurple,
              modifier = Modifier.size(26.dp)
            )
          }

          Text(
            text = "No hidden Kanji",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryText
          )
          Text(
            text = "Tap the eye-off icon inside any lesson card to hide it until you restore it here.",
            fontSize = 13.sp,
            color = SecondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 8.dp)
        ) {
          items(items, key = { (_, kanji) -> kanji.number }) { (lesson, kanji) ->
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("hidden_kanji_row_${kanji.number}"),
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = CardSurfaceElevated),
              border = BorderStroke(1.dp, BorderOutline)
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrandPurpleVeryLight)
                    .border(1.dp, SoftPurpleBorder, RoundedCornerShape(10.dp)),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = kanji.character,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                  )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = kanji.meaning,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "${lesson.title} · ${(kanji.kunReadings + kanji.onReadingsDisplay).take(2).joinToString(", ")}",
                    fontSize = 12.sp,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                  onClick = { onUnhide(kanji.number) },
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("unhide_kanji_button_${kanji.number}"),
                  shape = RoundedCornerShape(20.dp),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                  border = BorderStroke(1.dp, BrandPurple.copy(alpha = 0.5f)),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardSurface,
                    contentColor = BrandPurple
                  )
                ) {
                  Icon(
                    Icons.Default.Visibility,
                    contentDescription = "Unhide ${kanji.character}",
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = "Unhide",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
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
