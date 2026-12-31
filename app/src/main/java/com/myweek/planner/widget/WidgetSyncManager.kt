package com.myweek.planner.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.myweek.planner.R

object WidgetSyncManager {
    const val ACTION_TOGGLE_TASK = "com.myweek.planner.action.TOGGLE_TASK"
    const val ACTION_OPEN_TASK = "com.myweek.planner.action.OPEN_TASK"
    const val ACTION_ADD_TASK_FOR_DAY = "com.myweek.planner.action.ADD_TASK_FOR_DAY"
    const val ACTION_ADD_TASK_FOR_QUADRANT = "com.myweek.planner.action.ADD_TASK_FOR_QUADRANT"
    const val ACTION_PREV_WEEK = "com.myweek.planner.action.PREV_WEEK"
    const val ACTION_NEXT_WEEK = "com.myweek.planner.action.NEXT_WEEK"
    const val ACTION_CURRENT_WEEK = "com.myweek.planner.action.CURRENT_WEEK"

    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_EPOCH_DAY = "extra_epoch_day"
    const val EXTRA_QUADRANT = "extra_quadrant"
    const val EXTRA_DAY_INDEX = "extra_day_index"

    /**
     * Central two-way sync trigger. Called whenever a task, subtask, preference, theme,
     * language, or feature toggle changes — whether inside the app OR directly from a widget.
     */
    fun notifyAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)

        val weeklyIds = manager.getAppWidgetIds(ComponentName(context, WeeklyWidgetProvider::class.java))
        if (weeklyIds.isNotEmpty()) {
            val dayListIds = intArrayOf(
                R.id.list_day_0, R.id.list_day_1, R.id.list_day_2,
                R.id.list_day_3, R.id.list_day_4, R.id.list_day_5, R.id.list_day_6
            )
            dayListIds.forEach { listId ->
                manager.notifyAppWidgetViewDataChanged(weeklyIds, listId)
            }
            WeeklyWidgetProvider.updateAll(context, manager, weeklyIds)
        }

        val matrixIds = manager.getAppWidgetIds(ComponentName(context, EisenhowerWidgetProvider::class.java))
        if (matrixIds.isNotEmpty()) {
            val quadListIds = intArrayOf(
                R.id.list_q1, R.id.list_q2, R.id.list_q3, R.id.list_q4
            )
            quadListIds.forEach { listId ->
                manager.notifyAppWidgetViewDataChanged(matrixIds, listId)
            }
            EisenhowerWidgetProvider.updateAll(context, manager, matrixIds)
        }
    }
}
