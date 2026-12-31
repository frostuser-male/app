package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActivityType
import com.example.data.CampusFitRepository
import com.example.data.DayKey
import com.example.data.MinutesValidationResult
import com.example.data.validateMinutesInput
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CampusFitRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Context
  private lateinit var repository: CampusFitRepository
  private val utcZone: TimeZone = TimeZone.getTimeZone("UTC")
  private var fakeNowMillis: Long = 0L

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    val prefs = context.getSharedPreferences(CampusFitRepository.PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().clear().commit()
    repository = CampusFitRepository(prefs)
    fakeNowMillis = millisForUtc(2026, 12, 31, 10, 15)
  }

  private fun millisForUtc(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
    return Calendar.getInstance(utcZone).apply {
      clear()
      set(year, month - 1, day, hour, minute, 0)
    }.timeInMillis
  }

  private fun createViewModel(): CampusFitViewModel = CampusFitViewModel(
    repository = repository,
    nowMillis = { fakeNowMillis },
    timeZoneProvider = { utcZone },
  )

  @Test
  fun walkingPlusBadmintonReachesGoalAndDeletingWalkLeaves18() {
    val vm = createViewModel()
    assertEquals(0, vm.uiState.value.todaySummary.activeMinutes)
    assertEquals(30, vm.uiState.value.dailyGoalMinutes)

    val walkResult = vm.logActivity(ActivityType.WALKING, "12")
    assertTrue(walkResult is MinutesValidationResult.Valid)
    fakeNowMillis += 60_000L
    val badmintonResult = vm.logActivity(ActivityType.BADMINTON, "18")
    assertTrue(badmintonResult is MinutesValidationResult.Valid)

    val afterBoth = vm.uiState.value
    assertEquals(30, afterBoth.todaySummary.activeMinutes)
    assertEquals(1.0f, afterBoth.goalProgressCapped, 0.0001f)
    assertTrue(afterBoth.goalReached)

    val walkEntry = afterBoth.todaySummary.entries.first { it.type == ActivityType.WALKING }
    vm.deleteActivity(walkEntry.id)

    val afterDelete = vm.uiState.value
    assertEquals(18, afterDelete.todaySummary.activeMinutes)
    assertEquals(0.6f, afterDelete.goalProgressCapped, 0.0001f)
    assertFalse(afterDelete.goalReached)

    assertTrue(vm.undoLastDeletedActivity())
    assertEquals(30, vm.uiState.value.todaySummary.activeMinutes)
    assertTrue(vm.uiState.value.goalReached)
  }

  @Test
  fun twoWaterTapsThenUndoLeaves250Ml() {
    val vm = createViewModel()
    assertEquals(0, vm.uiState.value.todaySummary.waterMl)
    assertFalse(vm.uiState.value.canUndoWaterToday)

    vm.addWater250()
    fakeNowMillis += 1_000L
    vm.addWater250()
    assertEquals(500, vm.uiState.value.todaySummary.waterMl)
    assertEquals(2, vm.uiState.value.todaySummary.waterDrinkCount)
    assertTrue(vm.uiState.value.canUndoWaterToday)

    assertTrue(vm.undoLastWaterToday())
    assertEquals(250, vm.uiState.value.todaySummary.waterMl)
    assertEquals(1, vm.uiState.value.todaySummary.waterDrinkCount)
    assertTrue(vm.uiState.value.canUndoWaterToday)
  }

  @Test
  fun exceedingGoalShowsActualTotalAndCapsRingAt100Percent() {
    val vm = createViewModel()
    vm.logActivity(ActivityType.GYM, "45")
    assertEquals(45, vm.uiState.value.todaySummary.activeMinutes)
    assertEquals(30, vm.uiState.value.dailyGoalMinutes)
    assertEquals(1.0f, vm.uiState.value.goalProgressCapped, 0.0001f)
    assertTrue(vm.uiState.value.goalReached)
    assertEquals(0, vm.uiState.value.remainingMinutes)
  }

  @Test
  fun invalidMinuteInputsAreRejected() {
    assertEquals(MinutesValidationResult.Empty, validateMinutesInput(""))
    assertEquals(MinutesValidationResult.Empty, validateMinutesInput("   "))
    assertEquals(MinutesValidationResult.OutOfRange, validateMinutesInput("0"))
    assertEquals(MinutesValidationResult.OutOfRange, validateMinutesInput("-5"))
    assertEquals(MinutesValidationResult.OutOfRange, validateMinutesInput("1441"))
    assertEquals(MinutesValidationResult.NotWholeNumber, validateMinutesInput("12.5"))
    assertEquals(MinutesValidationResult.NotWholeNumber, validateMinutesInput("abc"))
    assertEquals(MinutesValidationResult.NotWholeNumber, validateMinutesInput("+15"))
    assertEquals(MinutesValidationResult.Valid(1), validateMinutesInput("1"))
    assertEquals(MinutesValidationResult.Valid(1440), validateMinutesInput("1440"))
  }

  @Test
  fun dataPersistsAcrossRelaunchAndCorruptJsonFallsBackCleanly() {
    val vm1 = createViewModel()
    vm1.updateDailyGoal("45")
    vm1.logActivity(ActivityType.CYCLING, "20")
    vm1.addWater250()

    val vm2 = createViewModel()
    assertEquals(45, vm2.uiState.value.dailyGoalMinutes)
    assertEquals(20, vm2.uiState.value.todaySummary.activeMinutes)
    assertEquals(250, vm2.uiState.value.todaySummary.waterMl)

    val prefs = context.getSharedPreferences(CampusFitRepository.PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString(CampusFitRepository.KEY_SNAPSHOT_JSON, "{not valid json").commit()
    val vmCorrupt = createViewModel()
    assertEquals(30, vmCorrupt.uiState.value.dailyGoalMinutes)
    assertEquals(0, vmCorrupt.uiState.value.todaySummary.activeMinutes)
    assertEquals(0, vmCorrupt.uiState.value.todaySummary.waterMl)
  }

  @Test
  fun midnightRolloverUpdatesTodayAndPreservesPreviousDayInWeek() {
    val vm = createViewModel()
    vm.logActivity(ActivityType.WALKING, "15")
    val firstDayKey = vm.uiState.value.todayKey

    // Advance past midnight into next local calendar day
    fakeNowMillis = millisForUtc(2027, 1, 1, 0, 5)
    vm.refreshDateIfNeeded()

    val newDayKey = vm.uiState.value.todayKey
    assertEquals("2026-12-31", firstDayKey)
    assertEquals("2027-01-01", newDayKey)
    assertEquals(0, vm.uiState.value.todaySummary.activeMinutes)
    assertEquals(7, vm.uiState.value.weeklySummary.days.size)
    assertEquals(15, vm.uiState.value.weeklySummary.totalActiveMinutes)
    assertEquals(15, vm.uiState.value.weeklySummary.days.first { it.dateKey == firstDayKey }.activeMinutes)
    assertEquals(0, vm.uiState.value.weeklySummary.days.first { it.dateKey == newDayKey }.activeMinutes)

    // Verify helper midnight delay is positive
    val delay = DayKey.millisUntilNextMidnight(millisForUtc(2026, 12, 31, 23, 50), utcZone)
    assertTrue("Expected ~10 minutes delay, got $delay", delay in 590_000L..610_000L)
  }

  @Test
  fun composeEndToEndFlowMatchesPromptChecks() {
    val vm = createViewModel()
    composeTestRule.setContent {
      CampusFitTheme {
        CampusFitApp(viewModel = vm)
      }
    }
    composeTestRule.waitForIdle()

    // Starts empty at 0
    composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true).assertTextEquals("0")
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("today_water_ml_value"))
    composeTestRule.onNodeWithTag("today_water_ml_value").assertTextEquals("0")
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("today_empty_state"))
    composeTestRule.onNodeWithTag("today_empty_state").assertIsDisplayed()

    // Open sheet, verify invalid input (0) is rejected inline, then log 12 min Walking
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("log_activity_button"))
    composeTestRule.onNodeWithTag("log_activity_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("activity_type_chip_walking").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("sheet_minutes_input").performScrollTo().performTextInput("0")
    composeTestRule.onNodeWithTag("sheet_save_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("sheet_minutes_input").performScrollTo()
    composeTestRule.onNodeWithTag("sheet_minutes_error", useUnmergedTree = true)
      .assertTextEquals(context.getString(R.string.error_minutes_range))
    composeTestRule.onNodeWithTag("sheet_minutes_input").performScrollTo().performTextClearance()
    composeTestRule.onNodeWithTag("sheet_minutes_input").performScrollTo().performTextInput("12")
    composeTestRule.onNodeWithTag("sheet_save_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("progress_ring_container"))
    composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true).assertTextEquals("12")

    // Log 18 min Badminton -> reaches 30
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("log_activity_button"))
    composeTestRule.onNodeWithTag("log_activity_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("activity_type_chip_badminton").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("sheet_minutes_input").performScrollTo().performTextClearance()
    composeTestRule.onNodeWithTag("sheet_minutes_input").performScrollTo().performTextInput("18")
    composeTestRule.onNodeWithTag("sheet_save_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("progress_ring_container"))
    composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true).assertTextEquals("30")

    // Delete the walk -> leaves 18 and shows Undo snackbar
    val walkEntry = vm.uiState.value.todaySummary.entries.first { it.type == ActivityType.WALKING }
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("delete_entry_${walkEntry.id}"))
    composeTestRule.onNodeWithTag("delete_entry_${walkEntry.id}").performClick()
    composeTestRule.waitForIdle()
    // Dismiss the Undo snackbar by advancing past SnackbarDuration.Long so it does not cover buttons on the 320x470dp test screen
    composeTestRule.mainClock.advanceTimeBy(12_000L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("progress_ring_container"))
    composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true).assertTextEquals("18")

    // Tap +250 mL twice -> 500, then Undo -> 250
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("add_water_button"))
    composeTestRule.onNodeWithTag("add_water_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("add_water_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("today_water_ml_value"))
    composeTestRule.onNodeWithTag("today_water_ml_value").assertTextEquals("500")
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("undo_water_button"))
    composeTestRule.onNodeWithTag("undo_water_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_scroll_list").performScrollToNode(hasTestTag("today_water_ml_value"))
    composeTestRule.onNodeWithTag("today_water_ml_value").assertTextEquals("250")

    // Switch to Week tab -> total 18 min, 250 mL water
    composeTestRule.onNodeWithTag("nav_tab_week").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("week_scroll_list").performScrollToNode(hasTestTag("weekly_total_minutes"))
    composeTestRule.onNodeWithTag("weekly_total_minutes").assertTextEquals("18")
    composeTestRule.onNodeWithTag("week_scroll_list").performScrollToNode(hasTestTag("week_selected_day_water"))
    composeTestRule.onNodeWithTag("week_selected_day_water").assertTextEquals("Water: 250 mL")

    // Confirm Clear all resets back to 0
    composeTestRule.onNodeWithTag("more_options_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("menu_clear_all").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("confirm_clear_all_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("week_scroll_list").performScrollToNode(hasTestTag("weekly_total_minutes"))
    composeTestRule.onNodeWithTag("weekly_total_minutes").assertTextEquals("0")
    composeTestRule.onNodeWithTag("week_scroll_list").performScrollToNode(hasTestTag("week_empty_state"))
    composeTestRule.onNodeWithTag("week_empty_state").assertIsDisplayed()
  }
}
