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
import com.myweek.planner.data.model.AppThemeMode
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.preferences.AppPreferences
import com.myweek.planner.data.repository.TaskRepository
import com.myweek.planner.ui.theme.stringsFor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class EisenhowerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateAll(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    WidgetSyncManager.ACTION_TOGGLE_TASK -> {
                        val taskId = intent.getLongExtra(WidgetSyncManager.EXTRA_TASK_ID, -1L)
                        if (taskId > 0L) TaskRepository(context).toggleTaskCompletion(taskId)
                    }
                    WidgetSyncManager.ACTION_ADD_TASK_FOR_QUADRANT -> {
                        val q = intent.getIntExtra(WidgetSyncManager.EXTRA_QUADRANT, 1)
                        val launch = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(WidgetSyncManager.EXTRA_QUADRANT, q)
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
            val strings = stringsFor(prefs.language)
            val isAmoled = prefs.themeMode == AppThemeMode.AMOLED
            val isDark = isAmoled || prefs.themeMode == AppThemeMode.DARK
            val bgColor = when {
                isAmoled -> Color.parseColor("#000000")
                isDark -> Color.parseColor("#121212")
                else -> Color.parseColor("#FFFFFF")
            }
            val textColor = if (isDark) Color.parseColor("#F3F4F6") else Color.parseColor("#111827")

            val titleIds = intArrayOf(R.id.title_q1, R.id.title_q2, R.id.title_q3, R.id.title_q4)
            val listIds = intArrayOf(R.id.list_q1, R.id.list_q2, R.id.list_q3, R.id.list_q4)
            val titles = arrayOf(strings.q1Title, strings.q2Title, strings.q3Title, strings.q4Title)

            for (appWidgetId in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_eisenhower)
                rv.setInt(R.id.widget_eisenhower_root, "setBackgroundColor", bgColor)

                val toggleTemplate = Intent(context, EisenhowerWidgetProvider::class.java).apply {
                    action = WidgetSyncManager.ACTION_TOGGLE_TASK
                }
                val templatePI = PendingIntent.getBroadcast(
                    context,
                    500 + appWidgetId,
                    toggleTemplate,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                )

                for (i in 0..3) {
                    val q = i + 1
                    rv.setTextViewText(titleIds[i], "Q$q: ${titles[i]}")
                    rv.setTextColor(titleIds[i], textColor)
                    val svcIntent = Intent(context, EisenhowerListService::class.java).apply {
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        putExtra(WidgetSyncManager.EXTRA_QUADRANT, q)
                        data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME) + "&q=$q")
                    }
                    rv.setRemoteAdapter(listIds[i], svcIntent)
                    rv.setPendingIntentTemplate(listIds[i], templatePI)
                }

                manager.updateAppWidget(appWidgetId, rv)
            }
        }
    }
}

class EisenhowerListService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        val quadrant = intent.getIntExtra(WidgetSyncManager.EXTRA_QUADRANT, 1)
        return EisenhowerListFactory(applicationContext, quadrant)
    }
}

private class EisenhowerListFactory(
    private val context: Context,
    private val quadrant: Int
) : RemoteViewsService.RemoteViewsFactory {
    private var items: List<TaskEntity> = emptyList()
    private var isDark = false

    override fun onCreate() {}

    override fun onDataSetChanged() {
        val db = AppDatabase.getInstance(context)
        val prefs = runBlocking { AppPreferences(context).getSnapshot() }
        isDark = prefs.themeMode == AppThemeMode.DARK || prefs.themeMode == AppThemeMode.AMOLED
        val all = runBlocking { db.taskDao().getTasksForQuadrantSync(quadrant) }
        items = if (prefs.widgetShowCompleted) all else all.filter { !it.isCompleted }
    }

    override fun onDestroy() { items = emptyList() }
    override fun getCount(): Int = items.size
    override fun getViewAt(position: Int): RemoteViews {
        val task = items[position]
        val rv = RemoteViews(context.packageName, R.layout.widget_task_item)
        val check = if (task.isCompleted) "☑ " else "☐ "
        rv.setTextViewText(R.id.widget_task_title, "$check${task.title}")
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
