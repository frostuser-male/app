package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Offline local repository storing dated activity/water entries and the daily goal as JSON inside
 * Android [SharedPreferences]. Totals are always derived from these entries.
 */
class CampusFitRepository(
  private val prefs: SharedPreferences,
) {
  constructor(context: Context) : this(
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
  )

  fun load(): CampusFitSnapshot {
    val raw = prefs.getString(KEY_SNAPSHOT_JSON, null) ?: return CampusFitSnapshot()
    return decodeSnapshot(raw)
  }

  fun save(snapshot: CampusFitSnapshot) {
    val encoded = encodeSnapshot(snapshot)
    prefs.edit().putString(KEY_SNAPSHOT_JSON, encoded).apply()
  }

  fun clear() {
    prefs.edit().remove(KEY_SNAPSHOT_JSON).apply()
  }

  companion object {
    const val PREFS_NAME = "campusfit_prefs"
    const val KEY_SNAPSHOT_JSON = "campusfit_state_v1"

    private const val FIELD_GOAL = "dailyGoalMinutes"
    private const val FIELD_ACTIVITIES = "activities"
    private const val FIELD_WATER = "waterEntries"
    private const val FIELD_ID = "id"
    private const val FIELD_TYPE = "type"
    private const val FIELD_MINUTES = "minutes"
    private const val FIELD_AMOUNT_ML = "amountMl"
    private const val FIELD_DATE_KEY = "dateKey"
    private const val FIELD_TIMESTAMP = "timestampMillis"

    fun encodeSnapshot(snapshot: CampusFitSnapshot): String {
      val root = JSONObject()
      val safeGoal = snapshot.dailyGoalMinutes.coerceIn(MIN_MINUTES, MAX_MINUTES)
      root.put(FIELD_GOAL, safeGoal)

      val activitiesArray = JSONArray()
      snapshot.activities.forEach { entry ->
        activitiesArray.put(
          JSONObject().apply {
            put(FIELD_ID, entry.id)
            put(FIELD_TYPE, entry.type.storageKey)
            put(FIELD_MINUTES, entry.minutes)
            put(FIELD_DATE_KEY, entry.dateKey)
            put(FIELD_TIMESTAMP, entry.timestampMillis)
          },
        )
      }
      root.put(FIELD_ACTIVITIES, activitiesArray)

      val waterArray = JSONArray()
      snapshot.waterEntries.forEach { entry ->
        waterArray.put(
          JSONObject().apply {
            put(FIELD_ID, entry.id)
            put(FIELD_AMOUNT_ML, entry.amountMl)
            put(FIELD_DATE_KEY, entry.dateKey)
            put(FIELD_TIMESTAMP, entry.timestampMillis)
          },
        )
      }
      root.put(FIELD_WATER, waterArray)

      return root.toString()
    }

    fun decodeSnapshot(jsonString: String): CampusFitSnapshot {
      return try {
        val root = JSONObject(jsonString)
        val rawGoal = root.optInt(FIELD_GOAL, DEFAULT_DAILY_GOAL_MINUTES)
        val goal = if (rawGoal in MIN_MINUTES..MAX_MINUTES) rawGoal else DEFAULT_DAILY_GOAL_MINUTES

        val activities = mutableListOf<ActivityEntry>()
        val activitiesArray = root.optJSONArray(FIELD_ACTIVITIES) ?: JSONArray()
        for (i in 0 until activitiesArray.length()) {
          val obj = activitiesArray.optJSONObject(i) ?: continue
          val id = obj.optString(FIELD_ID, "").trim()
          val dateKey = obj.optString(FIELD_DATE_KEY, "").trim()
          val minutes = obj.optInt(FIELD_MINUTES, 0)
          val timestamp = obj.optLong(FIELD_TIMESTAMP, 0L)
          if (id.isNotEmpty() && DayKey.isValidKey(dateKey) && minutes in MIN_MINUTES..MAX_MINUTES) {
            activities.add(
              ActivityEntry(
                id = id,
                type = ActivityType.fromStorageKey(obj.optString(FIELD_TYPE, null)),
                minutes = minutes,
                dateKey = dateKey,
                timestampMillis = timestamp,
              ),
            )
          }
        }

        val waterEntries = mutableListOf<WaterEntry>()
        val waterArray = root.optJSONArray(FIELD_WATER) ?: JSONArray()
        for (i in 0 until waterArray.length()) {
          val obj = waterArray.optJSONObject(i) ?: continue
          val id = obj.optString(FIELD_ID, "").trim()
          val dateKey = obj.optString(FIELD_DATE_KEY, "").trim()
          val amount = obj.optInt(FIELD_AMOUNT_ML, 0)
          val timestamp = obj.optLong(FIELD_TIMESTAMP, 0L)
          if (id.isNotEmpty() && DayKey.isValidKey(dateKey) && amount > 0) {
            waterEntries.add(
              WaterEntry(
                id = id,
                amountMl = amount,
                dateKey = dateKey,
                timestampMillis = timestamp,
              ),
            )
          }
        }

        CampusFitSnapshot(
          dailyGoalMinutes = goal,
          activities = activities,
          waterEntries = waterEntries,
        )
      } catch (_: JSONException) {
        CampusFitSnapshot()
      }
    }
  }
}
