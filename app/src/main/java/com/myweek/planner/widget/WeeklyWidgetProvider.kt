package com.myweek.planner.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.myweek.planner.MainActivity
import com.myweek.planner.R
import com.myweek.planner.data.local.AppDatabase
import com.myweek.planner.data.model.AppLanguage
import com.myweek.planner.data.model.AppThemeMode
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.preferences.AppPreferences
import com.myweek.planner.data.repository.TaskRepository
import com.myweek.planner.util.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

class WeeklyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateAll(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = TaskRepository(context)
                val prefs = AppPreferences(context)
                when (action) {
                    WidgetSyncManager.ACTION_TOGGLE_TASK -> {
                        val taskId = intent.getLongExtra(WidgetSyncManager.EXTRA_TASK_ID, -1L)
                        if (taskId > 0L) repo.toggleTaskCompletion(taskId)
                    }
                    WidgetSyncManager.ACTION_PREV_WEEK -> {
                        val cur = prefs.getSnapshot().widgetWeekOffset
                        prefs.setWidgetWeekOffset(cur - 1)
                        WidgetSyncManager.notifyAllWidgets(context)
                    }
                    WidgetSyncManager.ACTION_NEXT_WEEK -> {
                        val cur = prefs.getSnapshot().widgetWeekOffset
                        prefs.setWidgetWeekOffset(cur + 1)
                        WidgetSyncManager.notifyAllWidgets(context)
                    }
                    WidgetSyncManager.ACTION_CURRENT_WEEK -> {
                        prefs.setWidgetWeekOffset(0)
                        WidgetSyncManager.notifyAllWidgets(context)
                    }
                    WidgetSyncManager.ACTION_OPEN_TASK -> {
                        val taskId = intent.getLongExtra(WidgetSyncManager.EXTRA_TASK_ID, -1L)
                        val launch = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(WidgetSyncManager.EXTRA_TASK_ID, taskId)
                        }
                        context.startActivity(launch)
                    }
                    WidgetSyncManager.ACTION_ADD_TASK_FOR_DAY -> {
                        val epochDay = intent.getLongExtra(WidgetSyncManager.EXTRA_EPOCH_DAY, LocalDate.now().toEpochDay())
                        val launch = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(WidgetSyncManager.EXTRA_EPOCH_DAY, epochDay)
                        }
                        context.startActivity(launch)
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        fun updateAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val prefs = runBlocking { AppPreferences(context).getSnapshot() }
            val db = AppDatabase.getInstance(context)
            val weekStart = DateUtils.weekStartSaturday(LocalDate.now()).plusWeeks(prefs.widgetWeekOffset.toLong())
            val days = DateUtils.weekDays(weekStart)
            val isAmoled = prefs.themeMode == AppThemeMode.AMOLED
            val isDark = isAmoled || prefs.themeMode == AppThemeMode.DARK
            val bgColor = when {
                isAmoled -> Color.parseColor("#000000")
                isDark -> Color.parseColor("#121212")
                else -> Color.parseColor("#FFFFFF")
            }
            val textColor = if (isDark) Color.parseColor("#F3F4F6") else Color.parseColor("#111827")
            val subTextColor = if (isDark) Color.parseColor("#9CA3AF") else Color.parseColor("#4B5563")

            val dayTitleIds = intArrayOf(
                R.id.title_day_0, R.id.title_day_1, R.id.title_day_2,
                R.id.title_day_3, R.id.title_day_4, R.id.title_day_5, R.id.title_day_6
            )
            val dayStatIds = intArrayOf(
                R.id.stat_day_0, R.id.stat_day_1, R.id.stat_day_2,
                R.id.stat_day_3, R.id.stat_day_4, R.id.stat_day_5, R.id.stat_day_6
            )
            val dayListIds = intArrayOf(
                R.id.list_day_0, R.id.list_day_1, R.id.list_day_2,
                R.id.list_day_3, R.id.list_day_4, R.id.list_day_5, R.id.list_day_6
            )
            val dayAddIds = intArrayOf(
                R.id.add_day_0, R.id.add_day_1, R.id.add_day_2,
                R.id.add_day_3, R.id.add_day_4, R.id.add_day_5, R.id.add_day_6
            )

            for (appWidgetId in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_weekly)
                rv.setInt(R.id.widget_weekly_root, "setBackgroundColor", bgColor)
                rv.setTextViewText(R.id.widget_week_title, DateUtils.weekRangeLabel(weekStart, prefs.language))
                rv.setTextColor(R.id.widget_week_title, textColor)

                // Navigation buttons
                rv.setOnClickPendingIntent(R.id.btn_prev_week, broadcastPI(context, WidgetSyncManager.ACTION_PREV_WEEK, 100 + appWidgetId))
                rv.setOnClickPendingIntent(R.id.btn_next_week, broadcastPI(context, WidgetSyncManager.ACTION_NEXT_WEEK, 200 + appWidgetId))
                rv.setOnClickPendingIntent(R.id.widget_week_title, broadcastPI(context, WidgetSyncManager.ACTION_CURRENT_WEEK, 300 + appWidgetId))

                val toggleTemplate = Intent(context, WeeklyWidgetProvider::class.java).apply {
                    action = WidgetSyncManager.ACTION_TOGGLE_TASK
                }
                val templatePI = PendingIntent.getBroadcast(
                    context,
                    400 + appWidgetId,
                    toggleTemplate,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                )

                for (i in 0..6) {
                    val day = days[i]
                    val dayTasks = runBlocking { db.taskDao().getTasksForDaySync(day.toEpochDay()) }
                    val done = dayTasks.count { it.isCompleted }
                    val total = dayTasks.size
                    val pct = if (total == 0) 0 else (done * 100) / total
                    rv.setTextViewText(dayTitleIds[i], "${DateUtils.dayName(day, prefs.language)} ${day.dayOfMonth}")
                    rv.setTextColor(dayTitleIds[i], textColor)
                    rv.setTextViewText(dayStatIds[i], if (prefs.widgetShowProgress) "$done/$total ($pct%)" else "$done/$total")
                    rv.setTextColor(dayStatIds[i], subTextColor)

                    val addIntent = Intent(context, WeeklyWidgetProvider::class.java).apply {
                        action = WidgetSyncManager.ACTION_ADD_TASK_FOR_DAY
                        putExtra(WidgetSyncManager.EXTRA_EPOCH_DAY, day.toEpochDay())
                    }
                    rv.setOnClickPendingIntent(
                        dayAddIds[i],
                        PendingIntent.getBroadcast(
                            context,
                            1000 + appWidgetId * 10 + i,
                            addIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                    )

                    val svcIntent = Intent(context, WeeklyDayListService::class.java).apply {
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        putExtra(WidgetSyncManager.EXTRA_EPOCH_DAY, day.toEpochDay())
                        data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME) + "&day=$i&epoch=${day.toEpochDay()}")
                    }
                    rv.setRemoteAdapter(dayListIds[i], svcIntent)
                    rv.setPendingIntentTemplate(dayListIds[i], templatePI)
                }

                manager.updateAppWidget(appWidgetId, rv)
            }
        }

        private fun broadcastPI(context: Context, action: String, reqCode: Int): PendingIntent {
            val intent = Intent(context, WeeklyWidgetProvider::class.java).apply { this.action = action }
            return PendingIntent.getBroadcast(context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
    }
}

class WeeklyDayListService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        val epochDay = intent.getLongExtra(WidgetSyncManager.EXTRA_EPOCH_DAY, LocalDate.now().toEpochDay())
        return WeeklyDayListFactory(applicationContext, epochDay)
    }
}

private class WeeklyDayListFactory(
    private val context: Context,
    private val epochDay: Long
) : RemoteViewsService.RemoteViewsFactory {
    private var items: List<TaskEntity> = emptyList()
    private var isDark = false

    override fun onCreate() {}

    override fun onDataSetChanged() {
        val db = AppDatabase.getInstance(context)
        val prefs = runBlocking { AppPreferences(context).getSnapshot() }
        isDark = prefs.themeMode == AppThemeMode.DARK || prefs.themeMode == AppThemeMode.AMOLED
        val all = runBlocking { db.taskDao().getTasksForDaySync(epochDay) }
        items = if (prefs.widgetShowCompleted) all else all.filter { !it.isCompleted }
    }

    override fun onDestroy() { items = emptyList() }
    override fun getCount(): Int = items.size
    override fun getViewAt(position: Int): RemoteViews {
        val task = items[position]
        val rv = RemoteViews(context.packageName, R.layout.widget_task_item)
        val check = if (task.isCompleted) "☑ " else "☐ "
        val pin = if (task.isPinned) "📌 " else ""
        rv.setTextViewText(R.id.widget_task_title, "$check$pin${task.title}")
        rv.setTextColor(
            R.id.widget_task_title,
            when {
                task.isCompleted -> Color.parseColor("#9CA3AF")
                isDark -> Color.parseColor("#F3F4F6")
                else -> Color.parseColor("#111827")
            }
        )
        val fillIn = Intent().apply {
            action = WidgetSyncManager.ACTION_TOGGLE_TASK
            putExtra(WidgetSyncManager.EXTRA_TASK_ID, task.id)
        }
        rv.setOnClickFillInIntent(R.id.widget_task_root, fillIn)
        return rv
    }
    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = items.getOrNull(position)?.id ?: position.toLong()
    override fun hasStableIds(): Boolean = true
}
