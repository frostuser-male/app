package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.DayKey
import com.example.data.DaySummary
import com.example.data.WeeklySummary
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

@Composable
fun WeekScreen(
  uiState: CampusFitUiState,
  onSelectDay: (String) -> Unit,
  onDeleteEntry: (ActivityEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val weekly = uiState.weeklySummary
  val selectedDay = uiState.selectedWeekDaySummary
  val isWeekCompletelyEmpty = weekly.totalActiveMinutes == 0 && weekly.totalWaterMl == 0

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .testTag("week_scroll_list"),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item(key = "header") {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.week_title),
            style = MaterialTheme.typography.headlineLarge,
            color = DeepGreenInk,
          )
          val firstDay = weekly.days.firstOrNull()?.dateKey
          val lastDay = weekly.days.lastOrNull()?.dateKey
          if (firstDay != null && lastDay != null) {
            Text(
              text = "${DayKey.formatMediumDate(firstDay)} – ${DayKey.formatMediumDate(lastDay)}",
              style = MaterialTheme.typography.bodyLarge,
              color = DeepGreenMuted,
            )
          }
        }
      }

      item(key = "weekly_total_card") {
        WeeklyTotalCard(weekly = weekly)
      }

      item(key = "bar_chart_card") {
        WeeklyBarChartCard(
          days = weekly.days,
          selectedKey = uiState.selectedWeekDayKey,
          dailyGoalMinutes = uiState.dailyGoalMinutes,
          maxDayMinutes = weekly.maxDayMinutes,
          onSelectDay = onSelectDay,
        )
      }

      if (isWeekCompletelyEmpty) {
        item(key = "empty_week_banner") {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("week_empty_state"),
            shape = RoundedCornerShape(20.dp),
            color = CampusSurface,
            border = BorderStroke(1.dp, HairlineBorder),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(CampusSurfaceLimeTint),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.CalendarMonth,
                  contentDescription = null,
                  tint = DeepGreenPrimary,
                  modifier = Modifier.size(22.dp),
                )
              }
              Text(
                text = stringResource(R.string.week_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = DeepGreenInk,
                textAlign = TextAlign.Center,
              )
              Text(
                text = stringResource(R.string.week_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepGreenMuted,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }

      item(key = "selected_day_header") {
        SelectedDaySummaryCard(day = selectedDay)
      }

      if (selectedDay.entries.isEmpty()) {
        if (!isWeekCompletelyEmpty) {
          item(key = "selected_day_empty") {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("week_day_empty_state"),
              shape = RoundedCornerShape(16.dp),
              color = CampusSurface,
              border = BorderStroke(1.dp, HairlineBorder),
            ) {
              Text(
                text = stringResource(R.string.week_day_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepGreenMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 20.dp, vertical = 22.dp),
              )
            }
          }
        }
      } else {
        items(
          items = selectedDay.entries,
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
private fun WeeklyTotalCard(weekly: WeeklySummary) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = DeepGreenPrimary,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(R.string.week_total_label),
        style = MaterialTheme.typography.bodyMedium,
        color = CampusSurfaceLimeTint,
      )
      Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = weekly.totalActiveMinutes.toString(),
          style = MaterialTheme.typography.displayLarge,
          color = LimeAccent,
          modifier = Modifier.testTag("weekly_total_minutes"),
        )
        Text(
          text = stringResource(R.string.unit_min),
          style = MaterialTheme.typography.headlineMedium,
          color = CampusSurface,
          modifier = Modifier.padding(bottom = 8.dp),
        )
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = CampusSurface.copy(alpha = 0.14f),
        ) {
          Text(
            text = stringResource(R.string.week_active_days_format, weekly.activeDayCount),
            style = MaterialTheme.typography.labelMedium,
            color = CampusSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = CampusSurface.copy(alpha = 0.14f),
        ) {
          Text(
            text = stringResource(R.string.week_water_total_format, weekly.totalWaterMl),
            style = MaterialTheme.typography.labelMedium,
            color = CampusSurface,
            modifier = Modifier
              .padding(horizontal = 12.dp, vertical = 6.dp)
              .testTag("weekly_water_total"),
          )
        }
      }
    }
  }
}

@Composable
private fun WeeklyBarChartCard(
  days: List<DaySummary>,
  selectedKey: String,
  dailyGoalMinutes: Int,
  maxDayMinutes: Int,
  onSelectDay: (String) -> Unit,
) {
  val chartScaleMax = maxOf(dailyGoalMinutes, maxDayMinutes, 10)
  val maxBarHeight = 124.dp

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = CampusSurface,
    border = BorderStroke(1.dp, HairlineBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        days.forEach { day ->
          val isSelected = day.dateKey == selectedKey
          val weekdayLabel = DayKey.formatShortWeekday(day.dateKey)
          val dayNumber = DayKey.formatDayNumber(day.dateKey)
          val fullDateLabel = DayKey.formatFullDate(day.dateKey)
          val stateLabel = if (isSelected) {
            stringResource(R.string.week_bar_selected)
          } else {
            stringResource(R.string.week_bar_tap_hint)
          }
          val barDescription = stringResource(
            R.string.week_bar_content_desc,
            fullDateLabel,
            day.activeMinutes,
            stateLabel,
          )
          val barFraction = if (day.activeMinutes == 0) {
            0f
          } else {
            (day.activeMinutes.toFloat() / chartScaleMax.toFloat()).coerceIn(0.08f, 1f)
          }
          val barColor = when {
            day.activeMinutes == 0 -> LimeTrack
            isSelected -> LimeAccent
            day.activeMinutes >= dailyGoalMinutes -> LimeProgress
            else -> DeepGreenPrimary
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(if (isSelected) CampusSurfaceLimeTint.copy(alpha = 0.7f) else CampusSurface)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                role = Role.Button,
                onClick = { onSelectDay(day.dateKey) },
              )
              .semantics(mergeDescendants = true) {
                selected = isSelected
                contentDescription = barDescription
              }
              .padding(vertical = 8.dp, horizontal = 2.dp)
              .testTag("week_bar_${day.dateKey}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
          ) {
            Text(
              text = day.activeMinutes.toString(),
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected || day.activeMinutes > 0) FontWeight.Bold else FontWeight.Medium,
              ),
              color = if (day.activeMinutes > 0) DeepGreenInk else DeepGreenMuted,
              textAlign = TextAlign.Center,
              modifier = Modifier.testTag("week_bar_value_${day.dateKey}"),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(maxBarHeight),
              contentAlignment = Alignment.BottomCenter,
            ) {
              val barHeight = if (day.activeMinutes == 0) 6.dp else maxBarHeight * barFraction
              Box(
                modifier = Modifier
                  .fillMaxWidth(0.68f)
                  .height(barHeight)
                  .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                  .background(barColor),
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = weekdayLabel.take(3),
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              ),
              color = if (isSelected) DeepGreenInk else DeepGreenMuted,
              maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
              modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                  when {
                    isSelected -> DeepGreenPrimary
                    day.isToday -> CampusSurfaceSubtle
                    else -> CampusSurface
                  },
                ),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = dayNumber,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Normal,
                ),
                color = if (isSelected) CampusSurface else DeepGreenInk,
              )
            }
          }
        }
      }
      HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Goal: $dailyGoalMinutes min",
          style = MaterialTheme.typography.labelSmall,
          color = DeepGreenMuted,
        )
        Text(
          text = "Tap any day to inspect",
          style = MaterialTheme.typography.labelSmall,
          color = DeepGreenMuted,
        )
      }
    }
  }
}

@Composable
private fun SelectedDaySummaryCard(day: DaySummary) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("week_selected_day_summary"),
    shape = RoundedCornerShape(18.dp),
    color = CampusSurfaceSubtle,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = DayKey.formatMediumDate(day.dateKey),
            style = MaterialTheme.typography.titleLarge,
            color = DeepGreenInk,
          )
          if (day.isToday) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = LimeAccent,
            ) {
              Text(
                text = stringResource(R.string.week_today_badge),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = DeepGreenInk,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }
        Text(
          text = "${day.activeMinutes} min active",
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = DeepGreenMuted,
          modifier = Modifier.testTag("week_selected_day_minutes"),
        )
      }

      Surface(
        shape = RoundedCornerShape(999.dp),
        color = CampusSurfaceWaterTint,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.WaterDrop,
            contentDescription = null,
            tint = WaterAccent,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = stringResource(R.string.week_day_water_format, day.waterMl),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = DeepGreenInk,
            modifier = Modifier.testTag("week_selected_day_water"),
          )
        }
      }
    }
  }
}
