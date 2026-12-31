package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.CampusFitRepository
import com.example.data.CampusFitSnapshot
import com.example.data.DEFAULT_DAILY_GOAL_MINUTES
import com.example.data.DayKey
import com.example.data.DaySummary
import com.example.data.MinutesValidationResult
import com.example.data.WATER_STEP_ML
import com.example.data.WaterEntry
import com.example.data.WeeklySummary
import com.example.data.deriveDaySummary
import com.example.data.deriveWeeklySummary
import com.example.data.validateMinutesInput
import java.util.TimeZone
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DeletedActivityRecord(
  val entry: ActivityEntry,
  val originalIndex: Int,
)

data class CampusFitUiState(
  val todayKey: String,
  val selectedWeekDayKey: String,
  val dailyGoalMinutes: Int,
  val todaySummary: DaySummary,
  val weeklySummary: WeeklySummary,
  val selectedWeekDaySummary: DaySummary,
  val lastDeletedActivity: DeletedActivityRecord? = null,
) {
  val goalProgressCapped: Float
    get() = if (dailyGoalMinutes <= 0) 0f else (todaySummary.activeMinutes.toFloat() / dailyGoalMinutes).coerceIn(0f, 1f)

  val goalReached: Boolean
    get() = todaySummary.activeMinutes >= dailyGoalMinutes

  val remainingMinutes: Int
    get() = (dailyGoalMinutes - todaySummary.activeMinutes).coerceAtLeast(0)

  val canUndoWaterToday: Boolean
    get() = todaySummary.waterDrinkCount > 0
}

class CampusFitViewModel(
  private val repository: CampusFitRepository,
  private val nowMillis: () -> Long = System::currentTimeMillis,
  private val timeZoneProvider: () -> TimeZone = TimeZone::getDefault,
) : ViewModel() {

  private var snapshot: CampusFitSnapshot = repository.load()
  private var lastDeleted: DeletedActivityRecord? = null
  private var selectedWeekDayKey: String = currentDayKey()

  private val _uiState = MutableStateFlow(buildUiState(currentDayKey()))
  val uiState: StateFlow<CampusFitUiState> = _uiState.asStateFlow()

  private fun currentDayKey(): String = DayKey.fromMillis(nowMillis(), timeZoneProvider())

  private fun buildUiState(todayKey: String): CampusFitUiState {
    val weekly = deriveWeeklySummary(snapshot, todayKey)
    val validSelectedKey = if (weekly.days.any { it.dateKey == selectedWeekDayKey }) {
      selectedWeekDayKey
    } else {
      todayKey
    }
    selectedWeekDayKey = validSelectedKey
    val todaySummary = deriveDaySummary(snapshot, todayKey, todayKey)
    val selectedDaySummary = weekly.days.firstOrNull { it.dateKey == validSelectedKey } ?: todaySummary
    return CampusFitUiState(
      todayKey = todayKey,
      selectedWeekDayKey = validSelectedKey,
      dailyGoalMinutes = snapshot.dailyGoalMinutes,
      todaySummary = todaySummary,
      weeklySummary = weekly,
      selectedWeekDaySummary = selectedDaySummary,
      lastDeletedActivity = lastDeleted,
    )
  }

  private fun emitCurrentState() {
    _uiState.value = buildUiState(currentDayKey())
  }

  fun refreshDateIfNeeded() {
    val freshTodayKey = currentDayKey()
    if (freshTodayKey != _uiState.value.todayKey) {
      _uiState.value = buildUiState(freshTodayKey)
    }
  }

  fun logActivity(type: ActivityType, rawMinutes: String): MinutesValidationResult {
    val result = validateMinutesInput(rawMinutes)
    if (result !is MinutesValidationResult.Valid) return result

    val timestamp = nowMillis()
    val todayKey = DayKey.fromMillis(timestamp, timeZoneProvider())
    val entry = ActivityEntry(
      id = UUID.randomUUID().toString(),
      type = type,
      minutes = result.minutes,
      dateKey = todayKey,
      timestampMillis = timestamp,
    )
    snapshot = snapshot.copy(activities = snapshot.activities + entry)
    repository.save(snapshot)
    selectedWeekDayKey = todayKey
    _uiState.value = buildUiState(todayKey)
    return result
  }

  fun deleteActivity(entryId: String): ActivityEntry? {
    val index = snapshot.activities.indexOfFirst { it.id == entryId }
    if (index == -1) return null
    val removed = snapshot.activities[index]
    lastDeleted = DeletedActivityRecord(entry = removed, originalIndex = index)
    val updatedList = snapshot.activities.toMutableList().apply { removeAt(index) }
    snapshot = snapshot.copy(activities = updatedList)
    repository.save(snapshot)
    emitCurrentState()
    return removed
  }

  fun undoLastDeletedActivity(): Boolean {
    val record = lastDeleted ?: return false
    if (snapshot.activities.any { it.id == record.entry.id }) {
      lastDeleted = null
      emitCurrentState()
      return false
    }
    val updatedList = snapshot.activities.toMutableList().apply {
      add(record.originalIndex.coerceIn(0, size), record.entry)
    }
    lastDeleted = null
    snapshot = snapshot.copy(activities = updatedList)
    repository.save(snapshot)
    emitCurrentState()
    return true
  }

  fun clearDeletedActivityUndo() {
    if (lastDeleted != null) {
      lastDeleted = null
      emitCurrentState()
    }
  }

  fun addWater250() {
    val timestamp = nowMillis()
    val todayKey = DayKey.fromMillis(timestamp, timeZoneProvider())
    val entry = WaterEntry(
      id = UUID.randomUUID().toString(),
      amountMl = WATER_STEP_ML,
      dateKey = todayKey,
      timestampMillis = timestamp,
    )
    snapshot = snapshot.copy(waterEntries = snapshot.waterEntries + entry)
    repository.save(snapshot)
    _uiState.value = buildUiState(todayKey)
  }

  fun undoLastWaterToday(): Boolean {
    val todayKey = currentDayKey()
    val lastTodayIndex = snapshot.waterEntries.indexOfLast { it.dateKey == todayKey }
    if (lastTodayIndex == -1) return false
    val updatedWater = snapshot.waterEntries.toMutableList().apply { removeAt(lastTodayIndex) }
    snapshot = snapshot.copy(waterEntries = updatedWater)
    repository.save(snapshot)
    _uiState.value = buildUiState(todayKey)
    return true
  }

  fun updateDailyGoal(rawMinutes: String): MinutesValidationResult {
    val result = validateMinutesInput(rawMinutes)
    if (result !is MinutesValidationResult.Valid) return result
    snapshot = snapshot.copy(dailyGoalMinutes = result.minutes)
    repository.save(snapshot)
    emitCurrentState()
    return result
  }

  fun selectWeekDay(dateKey: String) {
    selectedWeekDayKey = dateKey
    emitCurrentState()
  }

  fun clearAllData() {
    lastDeleted = null
    snapshot = CampusFitSnapshot(dailyGoalMinutes = DEFAULT_DAILY_GOAL_MINUTES)
    repository.clear()
    selectedWeekDayKey = currentDayKey()
    emitCurrentState()
  }

  class Factory(private val repository: CampusFitRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      require(modelClass.isAssignableFrom(CampusFitViewModel::class.java)) {
        "Unknown ViewModel class: ${modelClass.name}"
      }
      return CampusFitViewModel(repository) as T
    }
  }
}
