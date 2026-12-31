package com.myweek.planner.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.myweek.planner.data.backup.BackupManager
import com.myweek.planner.data.model.AppLanguage
import com.myweek.planner.data.model.AppThemeMode
import com.myweek.planner.data.model.CompletionHistoryEntity
import com.myweek.planner.data.model.RecurrenceType
import com.myweek.planner.data.model.SubtaskEntity
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.preferences.AppPreferences
import com.myweek.planner.data.preferences.AppPreferencesState
import com.myweek.planner.data.repository.TaskRepository
import com.myweek.planner.notification.ReminderScheduler
import com.myweek.planner.util.DateUtils
import com.myweek.planner.widget.WidgetSyncManager
import com.myweek.planner.worker.AutoBackupWorker
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class PomodoroState(
    val isRunning: Boolean = false,
    val isBreak: Boolean = false,
    val secondsLeft: Int = 25 * 60,
    val selectedTaskId: Long? = null,
    val selectedTaskTitle: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    val repository = TaskRepository(appContext)
    val prefs = AppPreferences(appContext)
    private val backupManager = BackupManager(appContext)

    val prefsState: StateFlow<AppPreferencesState> = prefs.stateFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        AppPreferencesState()
    )

    private val _currentWeekStart = MutableStateFlow(DateUtils.weekStartSaturday(LocalDate.now()))
    val currentWeekStart: StateFlow<LocalDate> = _currentWeekStart.asStateFlow()

    val weekTasks: StateFlow<List<TaskEntity>> = _currentWeekStart.flatMapLatest { start ->
        repository.observeTasksBetween(start.toEpochDay(), start.plusDays(6).toEpochDay())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActiveTasks: StateFlow<List<TaskEntity>> = repository.observeAllActiveTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matrixTasks: StateFlow<List<TaskEntity>> = repository.observeAllMatrixTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val overdueTasks: StateFlow<List<TaskEntity>> = repository.observeOverdueTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completionHistory: StateFlow<List<CompletionHistoryEntity>> = repository.observeCompletionHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<TaskEntity>> = _searchQuery.flatMapLatest { q ->
        if (q.isBlank()) repository.observeAllActiveTasks() else repository.searchTasks(q.trim())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _lastDeletedTaskId = MutableStateFlow<Long?>(null)
    val lastDeletedTaskId: StateFlow<Long?> = _lastDeletedTaskId.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _pomodoro = MutableStateFlow(PomodoroState())
    val pomodoro: StateFlow<PomodoroState> = _pomodoro.asStateFlow()
    private var pomodoroJob: Job? = null

    private val _isUnlocked = MutableStateFlow(true)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    init {
        viewModelScope.launch {
            val snap = prefs.getSnapshot()
            if (snap.features.appLock && snap.appLockPinHash.isNotBlank()) {
                _isUnlocked.value = false
            }
            _pomodoro.value = _pomodoro.value.copy(secondsLeft = snap.pomodoroWorkMinutes * 60)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setUnlocked(unlocked: Boolean) {
        _isUnlocked.value = unlocked
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun previousWeek() {
        _currentWeekStart.value = _currentWeekStart.value.minusWeeks(1)
    }

    fun nextWeek() {
        _currentWeekStart.value = _currentWeekStart.value.plusWeeks(1)
    }

    fun goToCurrentWeek() {
        _currentWeekStart.value = DateUtils.weekStartSaturday(LocalDate.now())
    }

    fun saveTask(
        task: TaskEntity,
        subtasks: List<String>? = null,
        recurrenceType: RecurrenceType = RecurrenceType.NONE,
        selectedDaysCsv: String = "",
        recurrenceEndEpochDay: Long? = null
    ) {
        viewModelScope.launch {
            repository.saveTask(task, subtasks, recurrenceType, selectedDaysCsv, recurrenceEndEpochDay)
        }
    }

    fun toggleTaskCompletion(taskId: Long) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(taskId)
        }
    }

    fun togglePin(taskId: Long) {
        viewModelScope.launch {
            repository.togglePin(taskId)
        }
    }

    fun moveTaskToDate(taskId: Long, newEpochDay: Long) {
        viewModelScope.launch {
            repository.moveTaskToDate(taskId, newEpochDay)
        }
    }

    fun postponeTaskDays(taskId: Long, daysToAdd: Long) {
        viewModelScope.launch {
            repository.postponeTaskDays(taskId, daysToAdd)
        }
    }

    fun moveTaskToQuadrant(taskId: Long, quadrant: Int) {
        viewModelScope.launch {
            repository.moveTaskToQuadrant(taskId, quadrant)
        }
    }

    fun softDeleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.softDeleteTask(taskId)
            _lastDeletedTaskId.value = taskId
        }
    }

    fun undoDelete() {
        val id = _lastDeletedTaskId.value ?: return
        viewModelScope.launch {
            repository.restoreTask(id)
            _lastDeletedTaskId.value = null
        }
    }

    fun clearUndo() {
        _lastDeletedTaskId.value = null
    }

    fun toggleSubtask(subtask: SubtaskEntity) {
        viewModelScope.launch {
            repository.toggleSubtask(subtask)
        }
    }

    fun addSubtask(taskId: Long, title: String) {
        viewModelScope.launch {
            repository.addSubtask(taskId, title)
        }
    }

    fun deleteSubtask(subtask: SubtaskEntity) {
        viewModelScope.launch {
            repository.deleteSubtask(subtask)
        }
    }

    // Preferences & Feature Toggles (immediately syncs widgets!)
    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            prefs.setThemeMode(mode)
            WidgetSyncManager.notifyAllWidgets(appContext)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefs.setLanguage(language)
            WidgetSyncManager.notifyAllWidgets(appContext)
        }
    }

    fun setShowCompleted(show: Boolean) {
        viewModelScope.launch {
            prefs.setShowCompleted(show)
            WidgetSyncManager.notifyAllWidgets(appContext)
        }
    }

    fun setTodayOnly(todayOnly: Boolean) {
        viewModelScope.launch { prefs.setTodayOnly(todayOnly) }
    }

    fun setWidgetShowCompleted(show: Boolean) {
        viewModelScope.launch {
            prefs.setWidgetShowCompleted(show)
            WidgetSyncManager.notifyAllWidgets(appContext)
        }
    }

    fun setWidgetShowProgress(show: Boolean) {
        viewModelScope.launch {
            prefs.setWidgetShowProgress(show)
            WidgetSyncManager.notifyAllWidgets(appContext)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotificationsEnabled(enabled) }
    }

    fun setNotificationSilent(silent: Boolean) {
        viewModelScope.launch { prefs.setNotificationSilent(silent) }
    }

    fun setNotificationVibrate(vibrate: Boolean) {
        viewModelScope.launch { prefs.setNotificationVibrate(vibrate) }
    }

    fun setNotificationRingtone(uri: String) {
        viewModelScope.launch { prefs.setNotificationRingtone(uri) }
    }

    fun setAutoBackup(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAutoBackup(enabled)
            AutoBackupWorker.schedule(appContext, enabled)
        }
    }

    fun setAppLockPin(pin: String) {
        viewModelScope.launch {
            prefs.setAppLockPinHash(pin)
        }
    }

    fun setFeatureToggle(key: String, enabled: Boolean) {
        viewModelScope.launch {
            prefs.updateFeatureToggle(key, enabled)
            if (key == "automaticBackup") AutoBackupWorker.schedule(appContext, enabled)
            WidgetSyncManager.notifyAllWidgets(appContext)
        }
    }

    // Backup & Export
    fun runLocalBackupNow(successMsg: String, errorMsg: String) {
        viewModelScope.launch {
            val res = backupManager.performLocalAutoBackup()
            _statusMessage.value = if (res.isSuccess) successMsg else "$errorMsg: ${res.exceptionOrNull()?.message}"
        }
    }

    fun exportJson(uri: Uri, successMsg: String, errorMsg: String) {
        viewModelScope.launch {
            val res = backupManager.exportJsonToUri(uri)
            _statusMessage.value = if (res.isSuccess) successMsg else "$errorMsg: ${res.exceptionOrNull()?.message}"
        }
    }

    fun restoreJson(uri: Uri, successMsg: String, errorMsg: String) {
        viewModelScope.launch {
            val res = backupManager.restoreFromUri(uri)
            _statusMessage.value = if (res.isSuccess) "$successMsg (${res.getOrNull()})" else "$errorMsg: ${res.exceptionOrNull()?.message}"
        }
    }

    fun exportCsv(uri: Uri, successMsg: String, errorMsg: String) {
        viewModelScope.launch {
            val res = backupManager.exportCsvToUri(uri, null, null)
            _statusMessage.value = if (res.isSuccess) "$successMsg (${res.getOrNull()})" else "$errorMsg: ${res.exceptionOrNull()?.message}"
        }
    }

    fun exportPdf(uri: Uri, successMsg: String, errorMsg: String) {
        viewModelScope.launch {
            val res = backupManager.exportPdfToUri(uri, null, null)
            _statusMessage.value = if (res.isSuccess) "$successMsg (${res.getOrNull()})" else "$errorMsg: ${res.exceptionOrNull()?.message}"
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllData()
        }
    }

    // Pomodoro Timer (persists across screen navigation)
    fun selectPomodoroTask(task: TaskEntity?) {
        _pomodoro.value = _pomodoro.value.copy(
            selectedTaskId = task?.id,
            selectedTaskTitle = task?.title
        )
    }

    fun setPomodoroDurations(workMin: Int, breakMin: Int) {
        viewModelScope.launch {
            prefs.setPomodoroDurations(workMin, breakMin)
            if (!_pomodoro.value.isRunning) {
                _pomodoro.value = _pomodoro.value.copy(
                    secondsLeft = (if (_pomodoro.value.isBreak) breakMin else workMin) * 60
                )
            }
        }
    }

    fun togglePomodoro() {
        val current = _pomodoro.value
        if (current.isRunning) {
            pomodoroJob?.cancel()
            _pomodoro.value = current.copy(isRunning = false)
        } else {
            _pomodoro.value = current.copy(isRunning = true)
            pomodoroJob = viewModelScope.launch {
                while (_pomodoro.value.secondsLeft > 0 && _pomodoro.value.isRunning) {
                    delay(1000L)
                    _pomodoro.value = _pomodoro.value.copy(secondsLeft = _pomodoro.value.secondsLeft - 1)
                }
                if (_pomodoro.value.secondsLeft <= 0) {
                    val wasBreak = _pomodoro.value.isBreak
                    val p = prefsState.value
                    ReminderScheduler.showPomodoroNotification(
                        appContext,
                        if (wasBreak) "Break finished!" else "Focus session finished!",
                        _pomodoro.value.selectedTaskTitle ?: "My Week"
                    )
                    val nextBreak = !wasBreak
                    _pomodoro.value = _pomodoro.value.copy(
                        isRunning = false,
                        isBreak = nextBreak,
                        secondsLeft = (if (nextBreak) p.pomodoroBreakMinutes else p.pomodoroWorkMinutes) * 60
                    )
                }
            }
        }
    }

    fun resetPomodoro() {
        pomodoroJob?.cancel()
        val p = prefsState.value
        _pomodoro.value = _pomodoro.value.copy(
            isRunning = false,
            isBreak = false,
            secondsLeft = p.pomodoroWorkMinutes * 60
        )
    }
}
