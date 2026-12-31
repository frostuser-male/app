package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.DayKey
import com.example.data.MinutesValidationResult
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceLimeTint
import com.example.ui.theme.DeepGreenInk
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenPrimary
import com.example.ui.theme.HairlineBorder

fun activityIcon(type: ActivityType): ImageVector = when (type) {
  ActivityType.WALKING -> Icons.AutoMirrored.Rounded.DirectionsWalk
  ActivityType.CYCLING -> Icons.AutoMirrored.Rounded.DirectionsBike
  ActivityType.BADMINTON -> Icons.Rounded.SportsTennis
  ActivityType.GYM -> Icons.Rounded.FitnessCenter
  ActivityType.OTHER -> Icons.Rounded.Bolt
}

@Composable
fun validationErrorMessage(result: MinutesValidationResult): String? = when (result) {
  is MinutesValidationResult.Valid -> null
  MinutesValidationResult.Empty -> stringResource(R.string.error_minutes_empty)
  MinutesValidationResult.NotWholeNumber -> stringResource(R.string.error_minutes_whole)
  MinutesValidationResult.OutOfRange -> stringResource(R.string.error_minutes_range)
}

@Composable
fun ActivityEntryRow(
  entry: ActivityEntry,
  onDelete: (ActivityEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val label = stringResource(entry.type.labelRes)
  val formattedTime = DayKey.formatTime(entry.timestampMillis)
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .semantics(mergeDescendants = false) {}
      .testTag("activity_entry_row_${entry.id}"),
    shape = RoundedCornerShape(16.dp),
    color = CampusSurface,
    border = BorderStroke(1.dp, HairlineBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(CampusSurfaceLimeTint),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = activityIcon(entry.type),
          contentDescription = null,
          tint = DeepGreenPrimary,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.titleMedium,
          color = DeepGreenInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = formattedTime,
          style = MaterialTheme.typography.bodyMedium,
          color = DeepGreenMuted,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.entry_duration_format, entry.minutes),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = DeepGreenInk,
      )
      IconButton(
        onClick = { onDelete(entry) },
        modifier = Modifier.testTag("delete_entry_${entry.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = stringResource(R.string.delete_entry_content_desc, label, entry.minutes),
          tint = DeepGreenMuted,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}
