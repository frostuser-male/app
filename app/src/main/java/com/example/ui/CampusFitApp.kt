package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.DayKey
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.DeepGreenInk
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenPrimary
import com.example.ui.theme.LimeAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class CampusFitTab(val route: String) {
  TODAY("today"),
  WEEK("week"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFitApp(
  viewModel: CampusFitViewModel,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val coroutineScope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var currentTabName by rememberSaveable { mutableStateOf(CampusFitTab.TODAY.name) }
  var showLogSheet by rememberSaveable { mutableStateOf(false) }
  var showGoalDialog by rememberSaveable { mutableStateOf(false) }
  var showClearDialog by rememberSaveable { mutableStateOf(false) }
  var showOverflowMenu by rememberSaveable { mutableStateOf(false) }

  val currentTab = CampusFitTab.valueOf(currentTabName)

  // Refresh date whenever the app returns to the foreground
  DisposableEffect(lifecycleOwner, viewModel) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDateIfNeeded()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Refresh date automatically at local midnight while the app stays open
  LaunchedEffect(uiState.todayKey) {
    while (true) {
      val waitMillis = DayKey.millisUntilNextMidnight(System.currentTimeMillis())
      delay(waitMillis)
      viewModel.refreshDateIfNeeded()
    }
  }

  fun handleDeleteEntry(entry: ActivityEntry) {
    val removed = viewModel.deleteActivity(entry.id) ?: return
    val typeLabel = context.getString(removed.type.labelRes)
    val message = context.getString(R.string.entry_deleted_format, typeLabel, removed.minutes)
    val undoLabel = context.getString(R.string.action_undo)
    coroutineScope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result = snackbarHostState.showSnackbar(
        message = message,
        actionLabel = undoLabel,
        duration = SnackbarDuration.Long,
      )
      if (result == SnackbarResult.ActionPerformed) {
        viewModel.undoLastDeletedActivity()
      } else {
        viewModel.clearDeletedActivityUndo()
      }
    }
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 840.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = CampusBackground,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = DeepGreenInk,
            )
          },
          actions = {
            Box {
              IconButton(
                onClick = { showOverflowMenu = true },
                modifier = Modifier.testTag("more_options_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.MoreVert,
                  contentDescription = stringResource(R.string.action_more_options),
                  tint = DeepGreenInk,
                )
              }
              DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = { showOverflowMenu = false },
                containerColor = CampusSurface,
              ) {
                DropdownMenuItem(
                  text = {
                    Text(
                      text = stringResource(R.string.action_clear_all),
                      style = MaterialTheme.typography.bodyLarge,
                      color = DeepGreenInk,
                    )
                  },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Rounded.DeleteSweep,
                      contentDescription = null,
                      tint = DeepGreenPrimary,
                      modifier = Modifier.size(20.dp),
                    )
                  },
                  onClick = {
                    showOverflowMenu = false
                    showClearDialog = true
                  },
                  modifier = Modifier.testTag("menu_clear_all"),
                )
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = CampusBackground,
            titleContentColor = DeepGreenInk,
          ),
        )
      },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar(
            containerColor = CampusSurface,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars,
          ) {
            NavigationBarItem(
              selected = currentTab == CampusFitTab.TODAY,
              onClick = { currentTabName = CampusFitTab.TODAY.name },
              icon = {
                Icon(
                  imageVector = if (currentTab == CampusFitTab.TODAY) {
                    Icons.Rounded.Today
                  } else {
                    Icons.Outlined.Today
                  },
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.nav_today)) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepGreenInk,
                selectedTextColor = DeepGreenInk,
                indicatorColor = LimeAccent,
                unselectedIconColor = DeepGreenMuted,
                unselectedTextColor = DeepGreenMuted,
              ),
              modifier = Modifier.testTag("nav_tab_today"),
            )
            NavigationBarItem(
              selected = currentTab == CampusFitTab.WEEK,
              onClick = { currentTabName = CampusFitTab.WEEK.name },
              icon = {
                Icon(
                  imageVector = if (currentTab == CampusFitTab.WEEK) {
                    Icons.Rounded.BarChart
                  } else {
                    Icons.Outlined.BarChart
                  },
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.nav_week)) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepGreenInk,
                selectedTextColor = DeepGreenInk,
                indicatorColor = LimeAccent,
                unselectedIconColor = DeepGreenMuted,
                unselectedTextColor = DeepGreenMuted,
              ),
              modifier = Modifier.testTag("nav_tab_week"),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavigationRail) {
          NavigationRail(
            containerColor = CampusSurface,
          ) {
            NavigationRailItem(
              selected = currentTab == CampusFitTab.TODAY,
              onClick = { currentTabName = CampusFitTab.TODAY.name },
              icon = {
                Icon(
                  imageVector = if (currentTab == CampusFitTab.TODAY) {
                    Icons.Rounded.Today
                  } else {
                    Icons.Outlined.Today
                  },
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.nav_today)) },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = DeepGreenInk,
                selectedTextColor = DeepGreenInk,
                indicatorColor = LimeAccent,
                unselectedIconColor = DeepGreenMuted,
                unselectedTextColor = DeepGreenMuted,
              ),
              modifier = Modifier.testTag("rail_tab_today"),
            )
            NavigationRailItem(
              selected = currentTab == CampusFitTab.WEEK,
              onClick = { currentTabName = CampusFitTab.WEEK.name },
              icon = {
                Icon(
                  imageVector = if (currentTab == CampusFitTab.WEEK) {
                    Icons.Rounded.BarChart
                  } else {
                    Icons.Outlined.BarChart
                  },
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.nav_week)) },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = DeepGreenInk,
                selectedTextColor = DeepGreenInk,
                indicatorColor = LimeAccent,
                unselectedIconColor = DeepGreenMuted,
                unselectedTextColor = DeepGreenMuted,
              ),
              modifier = Modifier.testTag("rail_tab_week"),
            )
          }
        }

        when (currentTab) {
          CampusFitTab.TODAY -> TodayScreen(
            uiState = uiState,
            onOpenLogSheet = { showLogSheet = true },
            onOpenGoalDialog = { showGoalDialog = true },
            onAddWater = { viewModel.addWater250() },
            onUndoWater = { viewModel.undoLastWaterToday() },
            onDeleteEntry = { entry -> handleDeleteEntry(entry) },
            modifier = Modifier.weight(1f),
          )
          CampusFitTab.WEEK -> WeekScreen(
            uiState = uiState,
            onSelectDay = { dateKey -> viewModel.selectWeekDay(dateKey) },
            onDeleteEntry = { entry -> handleDeleteEntry(entry) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showLogSheet) {
    LogActivitySheet(
      onDismiss = { showLogSheet = false },
      onSave = { type, minutesRaw -> viewModel.logActivity(type, minutesRaw) },
    )
  }

  if (showGoalDialog) {
    EditGoalDialog(
      currentGoalMinutes = uiState.dailyGoalMinutes,
      onDismiss = { showGoalDialog = false },
      onSave = { goalRaw -> viewModel.updateDailyGoal(goalRaw) },
    )
  }

  if (showClearDialog) {
    ClearAllDialog(
      onDismiss = { showClearDialog = false },
      onConfirmClear = {
        showClearDialog = false
        viewModel.clearAllData()
        val msg = context.getString(R.string.cleared_feedback)
        coroutineScope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
        }
      },
    )
  }
}
