package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityType
import com.example.data.MinutesValidationResult
import com.example.data.validateMinutesInput
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceLimeTint
import com.example.ui.theme.CampusSurfaceSubtle
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepGreenInk
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenPrimary
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LimeAccent

private val QUICK_ACTIVITY_MINUTES = listOf(10, 15, 20, 30, 45, 60)
private val QUICK_GOAL_MINUTES = listOf(20, 30, 45, 60)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivitySheet(
  onDismiss: () -> Unit,
  onSave: (ActivityType, String) -> MinutesValidationResult,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTypeName by rememberSaveable { mutableStateOf(ActivityType.WALKING.name) }
  var minutesText by rememberSaveable { mutableStateOf("") }
  var validationResult by rememberSaveable { mutableStateOf<String?>(null) }
  var hasSaved by rememberSaveable { mutableStateOf(false) }

  val selectedType = ActivityType.valueOf(selectedTypeName)
  val currentError = validationResult?.let { code ->
    when (code) {
      "EMPTY" -> MinutesValidationResult.Empty
      "WHOLE" -> MinutesValidationResult.NotWholeNumber
      "RANGE" -> MinutesValidationResult.OutOfRange
      else -> null
    }
  }

  fun attemptSave() {
    if (hasSaved) return
    val result = onSave(selectedType, minutesText)
    if (result is MinutesValidationResult.Valid) {
      hasSaved = true
      onDismiss()
    } else {
      validationResult = when (result) {
        MinutesValidationResult.Empty -> "EMPTY"
        MinutesValidationResult.NotWholeNumber -> "WHOLE"
        MinutesValidationResult.OutOfRange -> "RANGE"
        is MinutesValidationResult.Valid -> null
      }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CampusSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    modifier = Modifier.testTag("log_activity_sheet"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.sheet_log_title),
          style = MaterialTheme.typography.headlineMedium,
          color = DeepGreenInk,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("sheet_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.action_close),
            tint = DeepGreenMuted,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = stringResource(R.string.sheet_type_label),
          style = MaterialTheme.typography.labelLarge,
          color = DeepGreenMuted,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ActivityType.entries.forEach { type ->
            val isSelected = type == selectedType
            FilterChip(
              selected = isSelected,
              onClick = { selectedTypeName = type.name },
              label = {
                Text(
                  text = stringResource(type.labelRes),
                  style = MaterialTheme.typography.labelLarge,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = activityIcon(type),
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = CampusSurfaceSubtle,
                labelColor = DeepGreenInk,
                iconColor = DeepGreenMuted,
                selectedContainerColor = LimeAccent,
                selectedLabelColor = DeepGreenInk,
                selectedLeadingIconColor = DeepGreenInk,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = isSelected,
                borderColor = HairlineBorder,
                selectedBorderColor = DeepGreenPrimary,
                selectedBorderWidth = 1.dp,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("activity_type_chip_${type.storageKey.lowercase()}"),
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = minutesText,
          onValueChange = { newValue ->
            minutesText = newValue
            if (validationResult != null) {
              validationResult = null
            }
          },
          label = { Text(stringResource(R.string.sheet_minutes_label)) },
          placeholder = { Text(stringResource(R.string.sheet_minutes_placeholder)) },
          isError = currentError != null,
          supportingText = {
            val errorMsg = currentError?.let { validationErrorMessage(it) }
            if (errorMsg != null) {
              Text(
                text = errorMsg,
                color = DangerRed,
                modifier = Modifier.testTag("sheet_minutes_error"),
              )
            }
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(onDone = { attemptSave() }),
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DeepGreenPrimary,
            unfocusedBorderColor = HairlineBorder,
            focusedLabelColor = DeepGreenPrimary,
            cursorColor = DeepGreenPrimary,
            errorBorderColor = DangerRed,
            errorLabelColor = DangerRed,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sheet_minutes_input"),
        )

        Text(
          text = stringResource(R.string.sheet_quick_pick),
          style = MaterialTheme.typography.labelMedium,
          color = DeepGreenMuted,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QUICK_ACTIVITY_MINUTES.forEach { preset ->
            val isPicked = minutesText.trim() == preset.toString()
            OutlinedButton(
              onClick = {
                minutesText = preset.toString()
                validationResult = null
              },
              shape = RoundedCornerShape(999.dp),
              border = BorderStroke(1.dp, if (isPicked) DeepGreenPrimary else HairlineBorder),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isPicked) CampusSurfaceLimeTint else CampusSurface,
                contentColor = DeepGreenInk,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("quick_minute_$preset"),
            ) {
              Text(
                text = "$preset",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(2.dp))

      Button(
        onClick = { attemptSave() },
        enabled = !hasSaved,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("sheet_save_button"),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = DeepGreenPrimary,
          contentColor = CampusSurface,
        ),
      ) {
        Text(
          text = stringResource(R.string.sheet_save),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditGoalDialog(
  currentGoalMinutes: Int,
  onDismiss: () -> Unit,
  onSave: (String) -> MinutesValidationResult,
) {
  var goalInput by rememberSaveable { mutableStateOf(currentGoalMinutes.toString()) }
  var errorCode by rememberSaveable { mutableStateOf<String?>(null) }

  val errorResult = errorCode?.let { code ->
    when (code) {
      "EMPTY" -> MinutesValidationResult.Empty
      "WHOLE" -> MinutesValidationResult.NotWholeNumber
      "RANGE" -> MinutesValidationResult.OutOfRange
      else -> null
    }
  }

  fun attemptSave() {
    val result = onSave(goalInput)
    if (result is MinutesValidationResult.Valid) {
      onDismiss()
    } else {
      errorCode = when (result) {
        MinutesValidationResult.Empty -> "EMPTY"
        MinutesValidationResult.NotWholeNumber -> "WHOLE"
        MinutesValidationResult.OutOfRange -> "RANGE"
        is MinutesValidationResult.Valid -> null
      }
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CampusSurface,
    shape = RoundedCornerShape(24.dp),
    title = {
      Text(
        text = stringResource(R.string.dialog_goal_title),
        style = MaterialTheme.typography.headlineMedium,
        color = DeepGreenInk,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = stringResource(R.string.dialog_goal_body),
          style = MaterialTheme.typography.bodyMedium,
          color = DeepGreenMuted,
        )
        OutlinedTextField(
          value = goalInput,
          onValueChange = { updated ->
            goalInput = updated
            if (errorCode != null) errorCode = null
          },
          label = { Text(stringResource(R.string.dialog_goal_label)) },
          isError = errorResult != null,
          supportingText = {
            val msg = errorResult?.let { validationErrorMessage(it) }
            if (msg != null) {
              Text(
                text = msg,
                color = DangerRed,
                modifier = Modifier.testTag("goal_dialog_error"),
              )
            }
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(onDone = { attemptSave() }),
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DeepGreenPrimary,
            unfocusedBorderColor = HairlineBorder,
            focusedLabelColor = DeepGreenPrimary,
            cursorColor = DeepGreenPrimary,
            errorBorderColor = DangerRed,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_dialog_input"),
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QUICK_GOAL_MINUTES.forEach { preset ->
            val selected = validateMinutesInput(goalInput) == MinutesValidationResult.Valid(preset)
            OutlinedButton(
              onClick = {
                goalInput = preset.toString()
                errorCode = null
              },
              shape = RoundedCornerShape(999.dp),
              border = BorderStroke(1.dp, if (selected) DeepGreenPrimary else HairlineBorder),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (selected) CampusSurfaceLimeTint else CampusSurface,
                contentColor = DeepGreenInk,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("goal_preset_$preset"),
            ) {
              Text(text = "$preset min")
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { attemptSave() },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = DeepGreenPrimary,
          contentColor = CampusSurface,
        ),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("goal_dialog_save_button"),
      ) {
        Text(stringResource(R.string.action_save))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("goal_dialog_cancel_button"),
      ) {
        Text(
          text = stringResource(R.string.action_cancel),
          color = DeepGreenMuted,
        )
      }
    },
  )
}

@Composable
fun ClearAllDialog(
  onDismiss: () -> Unit,
  onConfirmClear: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CampusSurface,
    shape = RoundedCornerShape(24.dp),
    title = {
      Text(
        text = stringResource(R.string.dialog_clear_title),
        style = MaterialTheme.typography.headlineMedium,
        color = DeepGreenInk,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.dialog_clear_body),
        style = MaterialTheme.typography.bodyMedium,
        color = DeepGreenMuted,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirmClear,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = DangerRed,
          contentColor = CampusSurface,
        ),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("confirm_clear_all_button"),
      ) {
        Text(stringResource(R.string.action_confirm_clear))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("cancel_clear_all_button"),
      ) {
        Text(
          text = stringResource(R.string.action_cancel),
          color = DeepGreenMuted,
        )
      }
    },
  )
}
