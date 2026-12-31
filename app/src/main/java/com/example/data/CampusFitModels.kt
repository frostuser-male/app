package com.example.data

import com.example.R

const val DEFAULT_DAILY_GOAL_MINUTES = 30
const val MIN_MINUTES = 1
const val MAX_MINUTES = 1440
const val WATER_STEP_ML = 250

enum class ActivityType(val storageKey: String, val labelRes: Int) {
  WALKING("WALKING", R.string.activity_walking),
  CYCLING("CYCLING", R.string.activity_cycling),
  BADMINTON("BADMINTON", R.string.activity_badminton),
  GYM("GYM", R.string.activity_gym),
  OTHER("OTHER", R.string.activity_other);

  companion object {
    fun fromStorageKey(key: String?): ActivityType =
      entries.firstOrNull { it.storageKey == key } ?: OTHER
  }
}

data class ActivityEntry(
  val id: String,
  val type: ActivityType,
  val minutes: Int,
  val dateKey: String,
  val timestampMillis: Long,
)

data class WaterEntry(
  val id: String,
  val amountMl: Int,
  val dateKey: String,
  val timestampMillis: Long,
)

data class CampusFitSnapshot(
  val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
  val activities: List<ActivityEntry> = emptyList(),
  val waterEntries: List<WaterEntry> = emptyList(),
)

data class DaySummary(
  val dateKey: String,
  val isToday: Boolean,
  val activeMinutes: Int,
  val waterMl: Int,
  val waterDrinkCount: Int,
  val entries: List<ActivityEntry>,
)

data class WeeklySummary(
  val days: List<DaySummary>,
  val totalActiveMinutes: Int,
  val totalWaterMl: Int,
  val activeDayCount: Int,
  val maxDayMinutes: Int,
)

sealed interface MinutesValidationResult {
  data class Valid(val minutes: Int) : MinutesValidationResult
  data object Empty : MinutesValidationResult
  data object NotWholeNumber : MinutesValidationResult
  data object OutOfRange : MinutesValidationResult
}

fun validateMinutesInput(raw: String): MinutesValidationResult {
  val trimmed = raw.trim()
  if (trimmed.isEmpty()) return MinutesValidationResult.Empty
  if (trimmed.startsWith("-") || trimmed.startsWith("+")) {
    val unsigned = trimmed.drop(1)
    return if (unsigned.isNotEmpty() && unsigned.all(Char::isDigit)) {
      if (trimmed.startsWith("-")) {
        MinutesValidationResult.OutOfRange
      } else {
        MinutesValidationResult.NotWholeNumber
      }
    } else {
      MinutesValidationResult.NotWholeNumber
    }
  }
  if (!trimmed.all(Char::isDigit)) return MinutesValidationResult.NotWholeNumber
  val value = trimmed.toLongOrNull() ?: return MinutesValidationResult.OutOfRange
  if (value < MIN_MINUTES || value > MAX_MINUTES) return MinutesValidationResult.OutOfRange
  return MinutesValidationResult.Valid(value.toInt())
}

fun deriveDaySummary(
  snapshot: CampusFitSnapshot,
  dateKey: String,
  todayKey: String,
): DaySummary {
  val dayEntries = snapshot.activities
    .filter { it.dateKey == dateKey }
    .sortedByDescending { it.timestampMillis }
  val dayWater = snapshot.waterEntries.filter { it.dateKey == dateKey }
  return DaySummary(
    dateKey = dateKey,
    isToday = dateKey == todayKey,
    activeMinutes = dayEntries.sumOf { it.minutes },
    waterMl = dayWater.sumOf { it.amountMl },
    waterDrinkCount = dayWater.size,
    entries = dayEntries,
  )
}

fun deriveWeeklySummary(
  snapshot: CampusFitSnapshot,
  todayKey: String,
): WeeklySummary {
  val keys = DayKey.lastSevenDays(todayKey)
  val days = keys.map { key -> deriveDaySummary(snapshot, key, todayKey) }
  return WeeklySummary(
    days = days,
    totalActiveMinutes = days.sumOf { it.activeMinutes },
    totalWaterMl = days.sumOf { it.waterMl },
    activeDayCount = days.count { it.activeMinutes > 0 },
    maxDayMinutes = days.maxOfOrNull { it.activeMinutes } ?: 0,
  )
}
