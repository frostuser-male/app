package com.example.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.DayKey
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceLimeTint
import com.example.ui.theme.CampusSurfaceSubtle
import com.example.ui.theme.CampusSurfaceWaterTint
import com.example.ui.theme.DeepGreenInk
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenPrimary
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeProgress
import com.example.ui.theme.LimeTrack
import com.example.ui.theme.WaterAccent
import kotlin.math.roundToInt

@Composable
fun TodayScreen(
  uiState: CampusFitUiState,
  onOpenLogSheet: () -> Unit,
  onOpenGoalDialog: () -> Unit,
  onAddWater: () -> Unit,
  onUndoWater: () -> Unit,
  onDeleteEntry: (ActivityEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val fullDate = DayKey.formatFullDate(uiState.todayKey)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .testTag("today_scroll_list"),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item(key = "header") {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.today_label),
            style = MaterialTheme.typography.headlineLarge,
            color = DeepGreenInk,
          )
          Text(
            text = fullDate,
            style = MaterialTheme.typography.bodyLarge,
            color = DeepGreenMuted,
            modifier = Modifier.testTag("today_date_text"),
          )
        }
      }

      item(key = "progress_card") {
        ProgressRingCard(
          activeMinutes = uiState.todaySummary.activeMinutes,
          goalMinutes = uiState.dailyGoalMinutes,
          progressCapped = uiState.goalProgressCapped,
          goalReached = uiState.goalReached,
          remainingMinutes = uiState.remainingMinutes,
          onEditGoal = onOpenGoalDialog,
        )
      }

      item(key = "log_button") {
        Button(
          onClick = onOpenLogSheet,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("log_activity_button"),
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = DeepGreenPrimary,
            contentColor = CampusSurface,
          ),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = LimeAccent,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_log_activity),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
        }
      }

      item(key = "water_card") {
        WaterCard(
          waterMl = uiState.todaySummary.waterMl,
          drinkCount = uiState.todaySummary.waterDrinkCount,
          canUndo = uiState.canUndoWaterToday,
          onAddWater = onAddWater,
          onUndoWater = onUndoWater,
        )
      }

      item(key = "entries_header") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.today_entries_title),
            style = MaterialTheme.typography.titleLarge,
            color = DeepGreenInk,
          )
          if (uiState.todaySummary.entries.isNotEmpty()) {
            Surface(
              shape = CircleShape,
              color = CampusSurfaceSubtle,
            ) {
              Text(
                text = uiState.todaySummary.entries.size.toString(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = DeepGreenPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      }

      if (uiState.todaySummary.entries.isEmpty()) {
        item(key = "empty_entries") {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("today_empty_state"),
            shape = RoundedCornerShape(20.dp),
            color = CampusSurface,
            border = BorderStroke(1.dp, HairlineBorder),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = stringResource(R.string.empty_today_title),
                style = MaterialTheme.typography.titleMedium,
                color = DeepGreenInk,
                textAlign = TextAlign.Center,
              )
              Text(
                text = stringResource(R.string.empty_today_body),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepGreenMuted,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(
          items = uiState.todaySummary.entries,
          key = { it.id },
        ) { entry ->
          ActivityEntryRow(
            entry = entry,
            onDelete = onDeleteEntry,
          )
        }
      }

      item(key = "bottom_spacer") {
        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun ProgressRingCard(
  activeMinutes: Int,
  goalMinutes: Int,
  progressCapped: Float,
  goalReached: Boolean,
  remainingMinutes: Int,
  onEditGoal: () -> Unit,
) {
  val animatedSweep by animateFloatAsState(
    targetValue = progressCapped.coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "progress_ring_sweep",
  )
  val percentLabel = (progressCapped * 100f).roundToInt().coerceIn(0, 100)
  val ringDescription = stringResource(
    R.string.progress_ring_content_desc,
    activeMinutes,
    goalMinutes,
    percentLabel,
  )
  val editGoalDescription = stringResource(R.string.edit_goal_content_desc, goalMinutes)

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = CampusSurface,
    border = BorderStroke(1.dp, HairlineBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Box(
        modifier = Modifier
          .size(216.dp)
          .semantics(mergeDescendants = true) {
            contentDescription = ringDescription
          }
          .testTag("progress_ring_container"),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val strokeWidth = 20.dp.toPx()
          val diameter = size.minDimension - strokeWidth
          val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
          val arcSize = Size(diameter, diameter)
          val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

          drawArc(
            color = LimeTrack,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke,
          )
          if (animatedSweep > 0f) {
            drawArc(
              color = if (goalReached) LimeProgress else LimeAccent,
              startAngle = -90f,
              sweepAngle = (animatedSweep.coerceIn(0f, 1f)) * 360f,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = stroke,
            )
          }
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = activeMinutes.toString(),
            style = MaterialTheme.typography.displayLarge,
            color = DeepGreenInk,
            modifier = Modifier.testTag("today_active_minutes_value"),
          )
          Text(
            text = stringResource(R.string.active_minutes_label),
            style = MaterialTheme.typography.bodyMedium,
            color = DeepGreenMuted,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = onEditGoal,
          shape = RoundedCornerShape(999.dp),
          color = CampusSurfaceSubtle,
          modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = editGoalDescription }
            .testTag("edit_goal_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = stringResource(R.string.goal_of_format, goalMinutes),
              style = MaterialTheme.typography.labelLarge,
              color = DeepGreenInk,
            )
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = null,
              tint = DeepGreenPrimary,
              modifier = Modifier.size(16.dp),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = if (goalReached) CampusSurfaceLimeTint else CampusSurface,
          border = if (goalReached) null else BorderStroke(1.dp, HairlineBorder),
          modifier = Modifier.testTag("goal_status_badge"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (goalReached) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = DeepGreenPrimary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.goal_reached),
                style = MaterialTheme.typography.labelLarge,
                color = DeepGreenInk,
              )
            } else {
              Text(
                text = stringResource(R.string.goal_remaining_format, remainingMinutes),
                style = MaterialTheme.typography.labelLarge,
                color = DeepGreenMuted,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun WaterCard(
  waterMl: Int,
  drinkCount: Int,
  canUndo: Boolean,
  onAddWater: () -> Unit,
  onUndoWater: () -> Unit,
) {
  val subtitle = when (drinkCount) {
    0 -> stringResource(R.string.water_drinks_zero)
    1 -> stringResource(R.string.water_drinks_one)
    else -> stringResource(R.string.water_drinks_many, drinkCount)
  }
  val undoDescription = stringResource(R.string.water_undo_content_desc)

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = CampusSurface,
    border = BorderStroke(1.dp, HairlineBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(CampusSurfaceWaterTint),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.WaterDrop,
            contentDescription = null,
            tint = WaterAccent,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = stringResource(R.string.water_title),
            style = MaterialTheme.typography.bodyMedium,
            color = DeepGreenMuted,
          )
          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = waterMl.toString(),
              style = MaterialTheme.typography.displayMedium,
              color = DeepGreenInk,
              modifier = Modifier.testTag("today_water_ml_value"),
            )
            Text(
              text = stringResource(R.string.unit_ml),
              style = MaterialTheme.typography.titleLarge,
              color = DeepGreenMuted,
              modifier = Modifier.padding(bottom = 5.dp),
            )
          }
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = DeepGreenMuted,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onAddWater,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("add_water_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = LimeAccent,
            contentColor = DeepGreenInk,
          ),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.water_add_250),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          )
        }

        OutlinedButton(
          onClick = onUndoWater,
          enabled = canUndo,
          modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = undoDescription }
            .testTag("undo_water_button"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, if (canUndo) DeepGreenPrimary else HairlineBorder),
          colors = ButtonDefaults.outlinedButtonColors(
            contentColor = DeepGreenPrimary,
            disabledContentColor = DeepGreenMuted.copy(alpha = 0.45f),
          ),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Undo,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.water_undo),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}
