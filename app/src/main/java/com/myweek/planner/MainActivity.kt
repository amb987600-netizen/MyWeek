package com.myweek.planner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.ui.MainViewModel
import com.myweek.planner.ui.components.TaskEditorDialog
import com.myweek.planner.ui.screens.AppLockScreen
import com.myweek.planner.ui.screens.CompletionHistoryScreen
import com.myweek.planner.ui.screens.EisenhowerMatrixScreen
import com.myweek.planner.ui.screens.MonthlyCalendarScreen
import com.myweek.planner.ui.screens.OverdueTasksScreen
import com.myweek.planner.ui.screens.PomodoroScreen
import com.myweek.planner.ui.screens.SearchScreen
import com.myweek.planner.ui.screens.SettingsScreen
import com.myweek.planner.ui.screens.StatisticsScreen
import com.myweek.planner.ui.screens.WeeklyPlannerScreen
import com.myweek.planner.ui.theme.MyWeekTheme
import com.myweek.planner.ui.theme.stringsFor
import com.myweek.planner.widget.WidgetSyncManager
import kotlinx.coroutines.launch
import java.time.LocalDate

private enum class AppScreen {
    WEEKLY, MATRIX, CALENDAR, SEARCH, HISTORY, OVERDUE, STATS, POMODORO, SETTINGS
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialAddEpoch = intent?.getLongExtra(WidgetSyncManager.EXTRA_EPOCH_DAY, -1L) ?: -1L
        val initialAddQuadrant = intent?.getIntExtra(WidgetSyncManager.EXTRA_QUADRANT, 0) ?: 0

        setContent {
            MyWeekAppRoot(
                viewModel = viewModel,
                initialAddEpoch = initialAddEpoch,
                initialAddQuadrant = initialAddQuadrant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyWeekAppRoot(
    viewModel: MainViewModel,
    initialAddEpoch: Long,
    initialAddQuadrant: Int
) {
    val prefs by viewModel.prefsState.collectAsState()
    val strings = stringsFor(prefs.language)
    val isUnlocked by viewModel.isUnlocked.collectAsState()
    val weekStart by viewModel.currentWeekStart.collectAsState()
    val weekTasks by viewModel.weekTasks.collectAsState()
    val allTasks by viewModel.allActiveTasks.collectAsState()
    val matrixTasks by viewModel.matrixTasks.collectAsState()
    val overdueTasks by viewModel.overdueTasks.collectAsState()
    val history by viewModel.completionHistory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val pomodoro by viewModel.pomodoro.collectAsState()
    val lastDeletedId by viewModel.lastDeletedTaskId.collectAsState()
    val statusMsg by viewModel.statusMessage.collectAsState()

    var currentScreen by remember { mutableStateOf(AppScreen.WEEKLY) }
    var editorVisible by remember { mutableStateOf(initialAddEpoch > 0L || initialAddQuadrant > 0) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var editorEpochDay by remember {
        mutableLongStateOf(if (initialAddEpoch > 0L) initialAddEpoch else LocalDate.now().toEpochDay())
    }
    var editorQuadrant by remember { mutableIntStateOf(initialAddQuadrant) }
    var deleteConfirmId by remember { mutableStateOf<Long?>(null) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { viewModel.exportJson(it, strings.exportSuccess, strings.backupError) }
    }
    val restoreJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.restoreJson(it, strings.restoreSuccess, strings.backupError) }
    }
    val exportCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let { viewModel.exportCsv(it, strings.exportSuccess, strings.backupError) }
    }
    val exportPdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        uri?.let { viewModel.exportPdf(it, strings.exportSuccess, strings.backupError) }
    }

    LaunchedEffect(lastDeletedId) {
        if (lastDeletedId != null && prefs.features.undoDelete) {
            val result = snackbarHostState.showSnackbar(
                message = strings.taskDeleted,
                actionLabel = strings.undo,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete()
            } else {
                viewModel.clearUndo()
            }
        }
    }

    LaunchedEffect(statusMsg) {
        statusMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    MyWeekTheme(themeMode = prefs.themeMode, language = prefs.language) {
        if (prefs.features.appLock && prefs.appLockPinHash.isNotBlank() && !isUnlocked) {
            AppLockScreen(
                expectedPin = prefs.appLockPinHash,
                strings = strings,
                onUnlocked = { viewModel.setUnlocked(true) }
            )
            return@MyWeekTheme
        }

        val f = prefs.features
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(12.dp)
                        )
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(6.dp))
                        if (f.weeklyPlanner) {
                            NavigationDrawerItem(
                                label = { Text(strings.weeklyPlanner) },
                                icon = { Icon(Icons.Default.CalendarViewWeek, null) },
                                selected = currentScreen == AppScreen.WEEKLY,
                                onClick = { currentScreen = AppScreen.WEEKLY; scope.launch { drawerState.close() } }
                            )
                        }
                        if (f.eisenhowerMatrix) {
                            NavigationDrawerItem(
                                label = { Text(strings.eisenhowerMatrix) },
                                icon = { Icon(Icons.Default.GridView, null) },
                                selected = currentScreen == AppScreen.MATRIX,
                                onClick = { currentScreen = AppScreen.MATRIX; scope.launch { drawerState.close() } }
                            )
                        }
                        if (f.monthlyCalendar) {
                            NavigationDrawerItem(
                                label = { Text(strings.monthlyCalendar) },
                                icon = { Icon(Icons.Default.CalendarMonth, null) },
                                selected = currentScreen == AppScreen.CALENDAR,
                                onClick = { currentScreen = AppScreen.CALENDAR; scope.launch { drawerState.close() } }
                            )
                        }
                        if (f.quickSearch) {
                            NavigationDrawerItem(
                                label = { Text(strings.search) },
                                icon = { Icon(Icons.Default.Search, null) },
                                selected = currentScreen == AppScreen.SEARCH,
                                onClick = { currentScreen = AppScreen.SEARCH; scope.launch { drawerState.close() } }
                            )
                        }
                        if (f.completionHistory) {
                            NavigationDrawerItem(
                                label = { Text(strings.completionHistory) },
                                icon = { Icon(Icons.Default.History, null) },
                                selected = currentScreen == AppScreen.HISTORY,
                                onClick = { currentScreen = AppScreen.HISTORY; scope.launch { drawerState.close() } }
                            )
                        }
                        if (f.overdueTasks) {
                            NavigationDrawerItem(
                                label = { Text("${strings.overdueTasks} (${overdueTasks.size})") },
                                icon = { Icon(Icons.Default.Warning, null) },
                                selected = currentScreen == AppScreen.OVERDUE,
                                onClick = { currentScreen = AppScreen.OVERDUE; scope.launch { drawerState.close() } }
                            )
                        }
                        if (f.productivityStatistics) {
                            NavigationDrawerItem(
                                label = { Text(strings.statistics) },
                                icon = { Icon(Icons.Default.Assessment, null) },
                                selected = currentScreen == AppScreen.STATS,
                                onClick = { currentScreen = AppScreen.STATS; scope.launch { drawerState.close() } }
                            )
                        }
                        if (f.pomodoroTimer) {
                            NavigationDrawerItem(
                                label = { Text(strings.pomodoro) },
                                icon = { Icon(Icons.Default.Timer, null) },
                                selected = currentScreen == AppScreen.POMODORO,
                                onClick = { currentScreen = AppScreen.POMODORO; scope.launch { drawerState.close() } }
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        NavigationDrawerItem(
                            label = { Text(strings.settings) },
                            icon = { Icon(Icons.Default.Settings, null) },
                            selected = currentScreen == AppScreen.SETTINGS,
                            onClick = { currentScreen = AppScreen.SETTINGS; scope.launch { drawerState.close() } }
                        )
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                when (currentScreen) {
                                    AppScreen.WEEKLY -> strings.weeklyPlanner
                                    AppScreen.MATRIX -> strings.eisenhowerMatrix
                                    AppScreen.CALENDAR -> strings.monthlyCalendar
                                    AppScreen.SEARCH -> strings.search
                                    AppScreen.HISTORY -> strings.completionHistory
                                    AppScreen.OVERDUE -> strings.overdueTasks
                                    AppScreen.STATS -> strings.statistics
                                    AppScreen.POMODORO -> strings.pomodoro
                                    AppScreen.SETTINGS -> strings.settings
                                }
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = null)
                            }
                        }
                    )
                },
                snackbarHost = { SnackbarHost(snackbarHostState) },
                floatingActionButton = {
                    if (currentScreen in listOf(AppScreen.WEEKLY, AppScreen.MATRIX, AppScreen.CALENDAR)) {
                        FloatingActionButton(
                            onClick = {
                                editingTask = null
                                editorEpochDay = LocalDate.now().toEpochDay()
                                editorQuadrant = if (currentScreen == AppScreen.MATRIX) 1 else 0
                                editorVisible = true
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = strings.addTask)
                        }
                    }
                }
            ) { padding ->
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                    val onEdit: (TaskEntity) -> Unit = { t ->
                        editingTask = t
                        editorEpochDay = t.dateEpochDay
                        editorQuadrant = t.quadrant
                        editorVisible = true
                    }
                    val onDelete: (Long) -> Unit = { id ->
                        if (prefs.features.undoDelete) {
                            viewModel.softDeleteTask(id)
                        } else {
                            deleteConfirmId = id
                        }
                    }

                    when (currentScreen) {
                        AppScreen.WEEKLY -> WeeklyPlannerScreen(
                            weekStart = weekStart,
                            tasks = weekTasks,
                            prefs = prefs,
                            strings = strings,
                            onPrevWeek = viewModel::previousWeek,
                            onNextWeek = viewModel::nextWeek,
                            onCurrentWeek = viewModel::goToCurrentWeek,
                            onToggleShowCompleted = { viewModel.setShowCompleted(!prefs.showCompletedTasks) },
                            onToggleTodayOnly = { viewModel.setTodayOnly(!prefs.todayOnlyMode) },
                            onAddTask = { epoch ->
                                editingTask = null
                                editorEpochDay = epoch
                                editorQuadrant = 0
                                editorVisible = true
                            },
                            onEditTask = onEdit,
                            onToggleTask = viewModel::toggleTaskCompletion,
                            onDeleteTask = onDelete,
                            onTogglePin = viewModel::togglePin,
                            onPostpone = viewModel::postponeTaskDays,
                            onMoveToQuadrant = viewModel::moveTaskToQuadrant
                        )
                        AppScreen.MATRIX -> EisenhowerMatrixScreen(
                            tasks = matrixTasks,
                            prefs = prefs,
                            strings = strings,
                            onAddTask = { q ->
                                editingTask = null
                                editorEpochDay = LocalDate.now().toEpochDay()
                                editorQuadrant = q
                                editorVisible = true
                            },
                            onEditTask = onEdit,
                            onToggleTask = viewModel::toggleTaskCompletion,
                            onDeleteTask = onDelete,
                            onTogglePin = viewModel::togglePin,
                            onPostpone = viewModel::postponeTaskDays,
                            onMoveToQuadrant = viewModel::moveTaskToQuadrant
                        )
                        AppScreen.CALENDAR -> MonthlyCalendarScreen(
                            tasks = allTasks,
                            prefs = prefs,
                            strings = strings,
                            onAddTask = { epoch ->
                                editingTask = null
                                editorEpochDay = epoch
                                editorQuadrant = 0
                                editorVisible = true
                            },
                            onEditTask = onEdit,
                            onToggleTask = viewModel::toggleTaskCompletion,
                            onDeleteTask = onDelete,
                            onTogglePin = viewModel::togglePin,
                            onPostpone = viewModel::postponeTaskDays,
                            onMoveToQuadrant = viewModel::moveTaskToQuadrant
                        )
                        AppScreen.SEARCH -> SearchScreen(
                            query = searchQuery,
                            results = searchResults,
                            prefs = prefs,
                            strings = strings,
                            onQueryChange = viewModel::setSearchQuery,
                            onEditTask = onEdit,
                            onToggleTask = viewModel::toggleTaskCompletion,
                            onDeleteTask = onDelete,
                            onTogglePin = viewModel::togglePin,
                            onPostpone = viewModel::postponeTaskDays,
                            onMoveToQuadrant = viewModel::moveTaskToQuadrant
                        )
                        AppScreen.HISTORY -> CompletionHistoryScreen(
                            history = history,
                            prefs = prefs,
                            strings = strings
                        )
                        AppScreen.OVERDUE -> OverdueTasksScreen(
                            tasks = overdueTasks,
                            prefs = prefs,
                            strings = strings,
                            onEditTask = onEdit,
                            onToggleTask = viewModel::toggleTaskCompletion,
                            onDeleteTask = onDelete,
                            onTogglePin = viewModel::togglePin,
                            onPostpone = viewModel::postponeTaskDays,
                            onMoveToQuadrant = viewModel::moveTaskToQuadrant
                        )
                        AppScreen.STATS -> StatisticsScreen(
                            allTasks = allTasks,
                            overdueCount = overdueTasks.size,
                            strings = strings
                        )
                        AppScreen.POMODORO -> PomodoroScreen(
                            state = pomodoro,
                            workMinutes = prefs.pomodoroWorkMinutes,
                            breakMinutes = prefs.pomodoroBreakMinutes,
                            strings = strings,
                            onToggle = viewModel::togglePomodoro,
                            onReset = viewModel::resetPomodoro,
                            onUpdateDurations = viewModel::setPomodoroDurations
                        )
                        AppScreen.SETTINGS -> SettingsScreen(
                            prefs = prefs,
                            strings = strings,
                            onThemeChange = viewModel::setThemeMode,
                            onLanguageChange = viewModel::setLanguage,
                            onFeatureToggle = viewModel::setFeatureToggle,
                            onShowCompletedChange = viewModel::setShowCompleted,
                            onWidgetShowCompletedChange = viewModel::setWidgetShowCompleted,
                            onWidgetShowProgressChange = viewModel::setWidgetShowProgress,
                            onNotificationsEnabledChange = viewModel::setNotificationsEnabled,
                            onSilentChange = viewModel::setNotificationSilent,
                            onVibrateChange = viewModel::setNotificationVibrate,
                            onAutoBackupChange = viewModel::setAutoBackup,
                            onBackupNow = { viewModel.runLocalBackupNow(strings.backupSuccess, strings.backupError) },
                            onExportJson = { exportJsonLauncher.launch("my_week_backup.json") },
                            onRestoreJson = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                            onExportCsv = { exportCsvLauncher.launch("my_week_tasks.csv") },
                            onExportPdf = { exportPdfLauncher.launch("my_week_tasks.pdf") },
                            onSetPin = viewModel::setAppLockPin,
                            onDeleteAllData = viewModel::deleteAllData
                        )
                    }
                }
            }
        }

        if (editorVisible) {
            TaskEditorDialog(
                initialTask = editingTask,
                defaultEpochDay = editorEpochDay,
                defaultQuadrant = editorQuadrant,
                strings = strings,
                language = prefs.language,
                features = prefs.features,
                onDismiss = { editorVisible = false },
                onSave = { task, subtasks, recurrence ->
                    viewModel.saveTask(task, subtasks, recurrence)
                    editorVisible = false
                }
            )
        }

        deleteConfirmId?.let { id ->
            AlertDialog(
                onDismissRequest = { deleteConfirmId = null },
                title = { Text(strings.deleteConfirmTitle) },
                text = { Text(strings.deleteConfirmMsg) },
                dismissButton = { TextButton(onClick = { deleteConfirmId = null }) { Text(strings.cancel) } },
                confirmButton = {
                    Button(onClick = {
                        viewModel.softDeleteTask(id)
                        deleteConfirmId = null
                    }) { Text(strings.delete) }
                }
            )
        }
    }
}
