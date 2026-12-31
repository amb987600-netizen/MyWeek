package com.myweek.planner.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.myweek.planner.data.model.AppLanguage
import com.myweek.planner.data.model.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "my_week_prefs")

data class FeatureToggles(
    val weeklyPlanner: Boolean = true,
    val eisenhowerMatrix: Boolean = true,
    val weeklyWidget: Boolean = true,
    val eisenhowerWidget: Boolean = true,
    val notifications: Boolean = true,
    val taskColors: Boolean = true,
    val taskHighlight: Boolean = true,
    val quickPostpone: Boolean = true,
    val quickSearch: Boolean = true,
    val recurringTasks: Boolean = true,
    val undoDelete: Boolean = true,
    val automaticBackup: Boolean = false,
    val pinTasks: Boolean = true,
    val completionHistory: Boolean = true,
    val monthlyCalendar: Boolean = true,
    val overdueTasks: Boolean = true,
    val productivityStatistics: Boolean = true,
    val pomodoroTimer: Boolean = true,
    val dragAndDrop: Boolean = true,
    val todayView: Boolean = true,
    val appLock: Boolean = false,
    val exportTasks: Boolean = true
)

data class AppPreferencesState(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.EN,
    val showCompletedTasks: Boolean = true,
    val todayOnlyMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val notificationRingtoneUri: String = "",
    val notificationSilent: Boolean = false,
    val notificationVibrate: Boolean = true,
    val autoBackupEnabled: Boolean = false,
    val appLockPinHash: String = "",
    val appLockUseBiometric: Boolean = true,
    val pomodoroWorkMinutes: Int = 25,
    val pomodoroBreakMinutes: Int = 5,
    val widgetShowCompleted: Boolean = true,
    val widgetShowProgress: Boolean = true,
    val widgetWeekOffset: Int = 0,
    val features: FeatureToggles = FeatureToggles()
)

class AppPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val SHOW_COMPLETED = booleanPreferencesKey("show_completed")
        val TODAY_ONLY = booleanPreferencesKey("today_only")

        val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        val NOTIF_RINGTONE_URI = stringPreferencesKey("notif_ringtone_uri")
        val NOTIF_SILENT = booleanPreferencesKey("notif_silent")
        val NOTIF_VIBRATE = booleanPreferencesKey("notif_vibrate")

        val AUTO_BACKUP = booleanPreferencesKey("auto_backup")
        val APP_LOCK_PIN_HASH = stringPreferencesKey("app_lock_pin_hash")
        val APP_LOCK_BIOMETRIC = booleanPreferencesKey("app_lock_biometric")

        val POMODORO_WORK = intPreferencesKey("pomodoro_work_min")
        val POMODORO_BREAK = intPreferencesKey("pomodoro_break_min")

        val WIDGET_SHOW_COMPLETED = booleanPreferencesKey("widget_show_completed")
        val WIDGET_SHOW_PROGRESS = booleanPreferencesKey("widget_show_progress")
        val WIDGET_WEEK_OFFSET = intPreferencesKey("widget_week_offset")

        // Feature Toggles
        val F_WEEKLY_PLANNER = booleanPreferencesKey("f_weekly_planner")
        val F_EISENHOWER = booleanPreferencesKey("f_eisenhower")
        val F_WEEKLY_WIDGET = booleanPreferencesKey("f_weekly_widget")
        val F_EISENHOWER_WIDGET = booleanPreferencesKey("f_eisenhower_widget")
        val F_NOTIFICATIONS = booleanPreferencesKey("f_notifications")
        val F_TASK_COLORS = booleanPreferencesKey("f_task_colors")
        val F_TASK_HIGHLIGHT = booleanPreferencesKey("f_task_highlight")
        val F_QUICK_POSTPONE = booleanPreferencesKey("f_quick_postpone")
        val F_QUICK_SEARCH = booleanPreferencesKey("f_quick_search")
        val F_RECURRING = booleanPreferencesKey("f_recurring")
        val F_UNDO_DELETE = booleanPreferencesKey("f_undo_delete")
        val F_AUTO_BACKUP = booleanPreferencesKey("f_auto_backup")
        val F_PIN_TASKS = booleanPreferencesKey("f_pin_tasks")
        val F_COMPLETION_HISTORY = booleanPreferencesKey("f_completion_history")
        val F_MONTHLY_CALENDAR = booleanPreferencesKey("f_monthly_calendar")
        val F_OVERDUE_TASKS = booleanPreferencesKey("f_overdue_tasks")
        val F_STATISTICS = booleanPreferencesKey("f_statistics")
        val F_POMODORO = booleanPreferencesKey("f_pomodoro")
        val F_DRAG_DROP = booleanPreferencesKey("f_drag_drop")
        val F_TODAY_VIEW = booleanPreferencesKey("f_today_view")
        val F_APP_LOCK = booleanPreferencesKey("f_app_lock")
        val F_EXPORT_TASKS = booleanPreferencesKey("f_export_tasks")
    }

    val stateFlow: Flow<AppPreferencesState> = context.dataStore.data.map { p ->
        val theme = AppThemeMode.entries.find { it.code == p[Keys.THEME_MODE] } ?: AppThemeMode.SYSTEM
        val lang = AppLanguage.entries.find { it.code == p[Keys.LANGUAGE] } ?: AppLanguage.EN
        AppPreferencesState(
            themeMode = theme,
            language = lang,
            showCompletedTasks = p[Keys.SHOW_COMPLETED] ?: true,
            todayOnlyMode = p[Keys.TODAY_ONLY] ?: false,
            notificationsEnabled = p[Keys.NOTIF_ENABLED] ?: true,
            notificationRingtoneUri = p[Keys.NOTIF_RINGTONE_URI] ?: "",
            notificationSilent = p[Keys.NOTIF_SILENT] ?: false,
            notificationVibrate = p[Keys.NOTIF_VIBRATE] ?: true,
            autoBackupEnabled = p[Keys.AUTO_BACKUP] ?: false,
            appLockPinHash = p[Keys.APP_LOCK_PIN_HASH] ?: "",
            appLockUseBiometric = p[Keys.APP_LOCK_BIOMETRIC] ?: true,
            pomodoroWorkMinutes = p[Keys.POMODORO_WORK] ?: 25,
            pomodoroBreakMinutes = p[Keys.POMODORO_BREAK] ?: 5,
            widgetShowCompleted = p[Keys.WIDGET_SHOW_COMPLETED] ?: true,
            widgetShowProgress = p[Keys.WIDGET_SHOW_PROGRESS] ?: true,
            widgetWeekOffset = p[Keys.WIDGET_WEEK_OFFSET] ?: 0,
            features = FeatureToggles(
                weeklyPlanner = p[Keys.F_WEEKLY_PLANNER] ?: true,
                eisenhowerMatrix = p[Keys.F_EISENHOWER] ?: true,
                weeklyWidget = p[Keys.F_WEEKLY_WIDGET] ?: true,
                eisenhowerWidget = p[Keys.F_EISENHOWER_WIDGET] ?: true,
                notifications = p[Keys.F_NOTIFICATIONS] ?: true,
                taskColors = p[Keys.F_TASK_COLORS] ?: true,
                taskHighlight = p[Keys.F_TASK_HIGHLIGHT] ?: true,
                quickPostpone = p[Keys.F_QUICK_POSTPONE] ?: true,
                quickSearch = p[Keys.F_QUICK_SEARCH] ?: true,
                recurringTasks = p[Keys.F_RECURRING] ?: true,
                undoDelete = p[Keys.F_UNDO_DELETE] ?: true,
                automaticBackup = p[Keys.F_AUTO_BACKUP] ?: false,
                pinTasks = p[Keys.F_PIN_TASKS] ?: true,
                completionHistory = p[Keys.F_COMPLETION_HISTORY] ?: true,
                monthlyCalendar = p[Keys.F_MONTHLY_CALENDAR] ?: true,
                overdueTasks = p[Keys.F_OVERDUE_TASKS] ?: true,
                productivityStatistics = p[Keys.F_STATISTICS] ?: true,
                pomodoroTimer = p[Keys.F_POMODORO] ?: true,
                dragAndDrop = p[Keys.F_DRAG_DROP] ?: true,
                todayView = p[Keys.F_TODAY_VIEW] ?: true,
                appLock = p[Keys.F_APP_LOCK] ?: false,
                exportTasks = p[Keys.F_EXPORT_TASKS] ?: true
            )
        )
    }

    suspend fun getSnapshot(): AppPreferencesState = stateFlow.first()

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setShowCompleted(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_COMPLETED] = show }
    }

    suspend fun setTodayOnly(todayOnly: Boolean) {
        context.dataStore.edit { it[Keys.TODAY_ONLY] = todayOnly }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_ENABLED] = enabled }
    }

    suspend fun setNotificationRingtone(uri: String) {
        context.dataStore.edit { it[Keys.NOTIF_RINGTONE_URI] = uri }
    }

    suspend fun setNotificationSilent(silent: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_SILENT] = silent }
    }

    suspend fun setNotificationVibrate(vibrate: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_VIBRATE] = vibrate }
    }

    suspend fun setAutoBackup(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.AUTO_BACKUP] = enabled
            it[Keys.F_AUTO_BACKUP] = enabled
        }
    }

    suspend fun setAppLockPinHash(hash: String) {
        context.dataStore.edit { it[Keys.APP_LOCK_PIN_HASH] = hash }
    }

    suspend fun setAppLockBiometric(useBio: Boolean) {
        context.dataStore.edit { it[Keys.APP_LOCK_BIOMETRIC] = useBio }
    }

    suspend fun setPomodoroDurations(work: Int, rest: Int) {
        context.dataStore.edit {
            it[Keys.POMODORO_WORK] = work.coerceIn(1, 120)
            it[Keys.POMODORO_BREAK] = rest.coerceIn(1, 60)
        }
    }

    suspend fun setWidgetShowCompleted(show: Boolean) {
        context.dataStore.edit { it[Keys.WIDGET_SHOW_COMPLETED] = show }
    }

    suspend fun setWidgetShowProgress(show: Boolean) {
        context.dataStore.edit { it[Keys.WIDGET_SHOW_PROGRESS] = show }
    }

    suspend fun setWidgetWeekOffset(offset: Int) {
        context.dataStore.edit { it[Keys.WIDGET_WEEK_OFFSET] = offset }
    }

    suspend fun updateFeatureToggle(key: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (key) {
                "weeklyPlanner" -> prefs[Keys.F_WEEKLY_PLANNER] = enabled
                "eisenhowerMatrix" -> prefs[Keys.F_EISENHOWER] = enabled
                "weeklyWidget" -> prefs[Keys.F_WEEKLY_WIDGET] = enabled
                "eisenhowerWidget" -> prefs[Keys.F_EISENHOWER_WIDGET] = enabled
                "notifications" -> prefs[Keys.F_NOTIFICATIONS] = enabled
                "taskColors" -> prefs[Keys.F_TASK_COLORS] = enabled
                "taskHighlight" -> prefs[Keys.F_TASK_HIGHLIGHT] = enabled
                "quickPostpone" -> prefs[Keys.F_QUICK_POSTPONE] = enabled
                "quickSearch" -> prefs[Keys.F_QUICK_SEARCH] = enabled
                "recurringTasks" -> prefs[Keys.F_RECURRING] = enabled
                "undoDelete" -> prefs[Keys.F_UNDO_DELETE] = enabled
                "automaticBackup" -> {
                    prefs[Keys.F_AUTO_BACKUP] = enabled
                    prefs[Keys.AUTO_BACKUP] = enabled
                }
                "pinTasks" -> prefs[Keys.F_PIN_TASKS] = enabled
                "completionHistory" -> prefs[Keys.F_COMPLETION_HISTORY] = enabled
                "monthlyCalendar" -> prefs[Keys.F_MONTHLY_CALENDAR] = enabled
                "overdueTasks" -> prefs[Keys.F_OVERDUE_TASKS] = enabled
                "productivityStatistics" -> prefs[Keys.F_STATISTICS] = enabled
                "pomodoroTimer" -> prefs[Keys.F_POMODORO] = enabled
                "dragAndDrop" -> prefs[Keys.F_DRAG_DROP] = enabled
                "todayView" -> prefs[Keys.F_TODAY_VIEW] = enabled
                "appLock" -> prefs[Keys.F_APP_LOCK] = enabled
                "exportTasks" -> prefs[Keys.F_EXPORT_TASKS] = enabled
            }
        }
    }

    suspend fun restoreFromBackup(state: AppPreferencesState) {
        context.dataStore.edit { p ->
            p[Keys.THEME_MODE] = state.themeMode.code
            p[Keys.LANGUAGE] = state.language.code
            p[Keys.SHOW_COMPLETED] = state.showCompletedTasks
            p[Keys.TODAY_ONLY] = state.todayOnlyMode
            p[Keys.NOTIF_ENABLED] = state.notificationsEnabled
            p[Keys.NOTIF_RINGTONE_URI] = state.notificationRingtoneUri
            p[Keys.NOTIF_SILENT] = state.notificationSilent
            p[Keys.NOTIF_VIBRATE] = state.notificationVibrate
            p[Keys.AUTO_BACKUP] = state.autoBackupEnabled
            p[Keys.POMODORO_WORK] = state.pomodoroWorkMinutes
            p[Keys.POMODORO_BREAK] = state.pomodoroBreakMinutes
            p[Keys.WIDGET_SHOW_COMPLETED] = state.widgetShowCompleted
            p[Keys.WIDGET_SHOW_PROGRESS] = state.widgetShowProgress
            val f = state.features
            p[Keys.F_WEEKLY_PLANNER] = f.weeklyPlanner
            p[Keys.F_EISENHOWER] = f.eisenhowerMatrix
            p[Keys.F_WEEKLY_WIDGET] = f.weeklyWidget
            p[Keys.F_EISENHOWER_WIDGET] = f.eisenhowerWidget
            p[Keys.F_NOTIFICATIONS] = f.notifications
            p[Keys.F_TASK_COLORS] = f.taskColors
            p[Keys.F_TASK_HIGHLIGHT] = f.taskHighlight
            p[Keys.F_QUICK_POSTPONE] = f.quickPostpone
            p[Keys.F_QUICK_SEARCH] = f.quickSearch
            p[Keys.F_RECURRING] = f.recurringTasks
            p[Keys.F_UNDO_DELETE] = f.undoDelete
            p[Keys.F_AUTO_BACKUP] = f.automaticBackup
            p[Keys.F_PIN_TASKS] = f.pinTasks
            p[Keys.F_COMPLETION_HISTORY] = f.completionHistory
            p[Keys.F_MONTHLY_CALENDAR] = f.monthlyCalendar
            p[Keys.F_OVERDUE_TASKS] = f.overdueTasks
            p[Keys.F_STATISTICS] = f.productivityStatistics
            p[Keys.F_POMODORO] = f.pomodoroTimer
            p[Keys.F_DRAG_DROP] = f.dragAndDrop
            p[Keys.F_TODAY_VIEW] = f.todayView
            p[Keys.F_APP_LOCK] = f.appLock
            p[Keys.F_EXPORT_TASKS] = f.exportTasks
        }
    }
}
