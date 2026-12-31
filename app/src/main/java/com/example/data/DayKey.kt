package com.example.data

import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Lightweight local-calendar date helper backed by [Calendar] so it works natively from API 24+
 * without requiring core library desugaring. Keys always use the strict `YYYY-MM-DD` format.
 */
object DayKey {
  private const val KEY_PATTERN = "yyyy-MM-dd"

  fun fromMillis(
    epochMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
  }

  fun parseToCalendar(
    dayKey: String,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): Calendar {
    val parts = dayKey.split("-")
    val calendar = Calendar.getInstance(timeZone)
    calendar.clear()
    if (parts.size == 3) {
      val year = parts[0].toIntOrNull()
      val month = parts[1].toIntOrNull()
      val day = parts[2].toIntOrNull()
      if (year != null && month != null && day != null) {
        calendar.set(year, month - 1, day, 12, 0, 0)
        return calendar
      }
    }
    calendar.time = Date()
    return calendar
  }

  fun addDays(
    dayKey: String,
    deltaDays: Int,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val calendar = parseToCalendar(dayKey, timeZone)
    calendar.add(Calendar.DAY_OF_YEAR, deltaDays)
    return fromMillis(calendar.timeInMillis, timeZone)
  }

  /** Returns the last 7 local calendar dates ordered oldest -> newest, ending on [todayKey]. */
  fun lastSevenDays(
    todayKey: String,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): List<String> = (6 downTo 0).map { offset -> addDays(todayKey, -offset, timeZone) }

  /** Formats a key like `Thursday, Dec 31`. */
  fun formatFullDate(
    dayKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val formatter = SimpleDateFormat("EEEE, MMM d", locale).apply { this.timeZone = timeZone }
    return formatter.format(parseToCalendar(dayKey, timeZone).time)
  }

  /** Formats a key like `Thu, Dec 31`. */
  fun formatMediumDate(
    dayKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val formatter = SimpleDateFormat("EEE, MMM d", locale).apply { this.timeZone = timeZone }
    return formatter.format(parseToCalendar(dayKey, timeZone).time)
  }

  /** Formats a key like `Thu`. */
  fun formatShortWeekday(
    dayKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val formatter = SimpleDateFormat("EEE", locale).apply { this.timeZone = timeZone }
    return formatter.format(parseToCalendar(dayKey, timeZone).time)
  }

  /** Returns just the day number, e.g. `31`. */
  fun formatDayNumber(
    dayKey: String,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String = parseToCalendar(dayKey, timeZone).get(Calendar.DAY_OF_MONTH).toString()

  /** Formats an entry timestamp to a concise local clock time. */
  fun formatTime(
    epochMillis: Long,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val formatter = DateFormat.getTimeInstance(DateFormat.SHORT, locale).apply {
      this.timeZone = timeZone
    }
    return formatter.format(Date(epochMillis))
  }

  /** Returns a safe positive delay until shortly after the next local midnight. */
  fun millisUntilNextMidnight(
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): Long {
    val nextMidnight = Calendar.getInstance(timeZone).apply {
      timeInMillis = nowMillis
      add(Calendar.DAY_OF_YEAR, 1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 100)
    }
    return (nextMidnight.timeInMillis - nowMillis).coerceAtLeast(1_000L)
  }

  fun isValidKey(dayKey: String): Boolean {
    if (dayKey.length != KEY_PATTERN.length) return false
    val parts = dayKey.split("-")
    if (parts.size != 3) return false
    return parts[0].length == 4 &&
      parts[1].length == 2 &&
      parts[2].length == 2 &&
      parts.all { part -> part.all(Char::isDigit) }
  }
}
