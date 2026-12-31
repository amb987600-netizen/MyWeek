package com.myweek.planner.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.myweek.planner.data.local.AppDatabase
import com.myweek.planner.data.model.CompletionHistoryEntity
import com.myweek.planner.data.model.RecurrenceRuleEntity
import com.myweek.planner.data.model.RecurrenceType
import com.myweek.planner.data.model.SubtaskEntity
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.notification.ReminderScheduler
import com.myweek.planner.widget.WidgetSyncManager
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class TaskRepository(
    private val context: Context,
    private val db: AppDatabase = AppDatabase.getInstance(context)
) {
    private val taskDao = db.taskDao()
    private val subtaskDao = db.subtaskDao()
    private val recurrenceDao = db.recurrenceDao()
    private val historyDao = db.completionHistoryDao()

    fun observeTasksBetween(startEpochDay: Long, endEpochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeTasksBetween(startEpochDay, endEpochDay)

    fun observeTasksForDay(epochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeTasksForDay(epochDay)

    fun observeAllMatrixTasks(): Flow<List<TaskEntity>> =
        taskDao.observeAllMatrixTasks()

    fun observeTasksForQuadrant(quadrant: Int): Flow<List<TaskEntity>> =
        taskDao.observeTasksForQuadrant(quadrant)

    fun observeOverdueTasks(todayEpochDay: Long = LocalDate.now().toEpochDay()): Flow<List<TaskEntity>> =
        taskDao.observeOverdueTasks(todayEpochDay)

    fun searchTasks(query: String): Flow<List<TaskEntity>> =
        taskDao.searchTasks(query)

    fun observeAllActiveTasks(): Flow<List<TaskEntity>> =
        taskDao.observeAllActiveTasks()

    fun observeTaskById(id: Long): Flow<TaskEntity?> =
        taskDao.observeTaskById(id)

    fun observeSubtasks(taskId: Long): Flow<List<SubtaskEntity>> =
        subtaskDao.observeSubtasks(taskId)

    fun observeCompletionHistory(): Flow<List<CompletionHistoryEntity>> =
        historyDao.observeAllHistory()

    fun searchCompletionHistory(query: String): Flow<List<CompletionHistoryEntity>> =
        historyDao.searchHistory(query)

    suspend fun getTaskById(id: Long): TaskEntity? = taskDao.getTaskById(id)

    suspend fun getSubtasksSync(taskId: Long): List<SubtaskEntity> = subtaskDao.getSubtasksSync(taskId)

    suspend fun getTasksForDaySync(epochDay: Long): List<TaskEntity> = taskDao.getTasksForDaySync(epochDay)

    suspend fun getTasksForQuadrantSync(quadrant: Int): List<TaskEntity> = taskDao.getTasksForQuadrantSync(quadrant)

    suspend fun getAllActiveTasksSync(): List<TaskEntity> = taskDao.getAllActiveTasksSync()

    suspend fun saveTask(
        task: TaskEntity,
        subtasks: List<String>? = null,
        recurrenceType: RecurrenceType = RecurrenceType.NONE,
        selectedDaysCsv: String = "",
        recurrenceEndEpochDay: Long? = null
    ): Long {
        val savedId = db.withTransaction {
            var ruleId = task.recurrenceRuleId
            if (recurrenceType != RecurrenceType.NONE && ruleId == null) {
                ruleId = recurrenceDao.insertRule(
                    RecurrenceRuleEntity(
                        type = recurrenceType.code,
                        selectedDaysCsv = selectedDaysCsv,
                        startDateEpochDay = task.dateEpochDay,
                        endDateEpochDay = recurrenceEndEpochDay
                    )
                )
            }
            val now = System.currentTimeMillis()
            val taskToSave = task.copy(
                recurrenceRuleId = ruleId,
                updatedAtMillis = now
            )
            val id = if (task.id == 0L) {
                taskDao.insertTask(taskToSave)
            } else {
                taskDao.updateTask(taskToSave)
                task.id
            }

            if (subtasks != null) {
                subtaskDao.deleteSubtasksForTask(id)
                val clean = subtasks.map { it.trim() }.filter { it.isNotEmpty() }
                if (clean.isNotEmpty()) {
                    subtaskDao.insertSubtasks(
                        clean.mapIndexed { idx, title ->
                            SubtaskEntity(taskId = id, title = title, sortOrder = idx)
                        }
                    )
                }
            }

            if (recurrenceType != RecurrenceType.NONE && ruleId != null) {
                generateRecurringInstances(
                    baseTask = taskToSave.copy(id = id, recurrenceRuleId = ruleId),
                    rule = RecurrenceRuleEntity(
                        id = ruleId,
                        type = recurrenceType.code,
                        selectedDaysCsv = selectedDaysCsv,
                        startDateEpochDay = task.dateEpochDay,
                        endDateEpochDay = recurrenceEndEpochDay
                    )
                )
            }
            id
        }

        val finalTask = taskDao.getTaskById(savedId)
        if (finalTask != null) {
            if (finalTask.reminderEnabled && finalTask.reminderAtMillis != null && !finalTask.isCompleted) {
                ReminderScheduler.schedule(context, finalTask)
            } else {
                ReminderScheduler.cancel(context, savedId)
            }
        }
        WidgetSyncManager.notifyAllWidgets(context)
        return savedId
    }

    private suspend fun generateRecurringInstances(
        baseTask: TaskEntity,
        rule: RecurrenceRuleEntity
    ) {
        val start = LocalDate.ofEpochDay(rule.startDateEpochDay)
        val defaultEnd = start.plusDays(60)
        val end = rule.endDateEpochDay?.let { LocalDate.ofEpochDay(it) } ?: defaultEnd
        val selectedDays = rule.selectedDaysCsv
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()

        var d = start.plusDays(1)
        var safety = 0
        while (!d.isAfter(end) && safety < 90) {
            safety++
            val matches = when (rule.type) {
                RecurrenceType.DAILY.code -> true
                RecurrenceType.WEEKLY.code -> d.dayOfWeek == start.dayOfWeek
                RecurrenceType.SELECTED_DAYS.code -> d.dayOfWeek.value in selectedDays
                else -> false
            }
            if (matches) {
                val existing = taskDao.findRecurringInstance(rule.id, d.toEpochDay())
                if (existing == null) {
                    taskDao.insertTask(
                        baseTask.copy(
                            id = 0L,
                            dateEpochDay = d.toEpochDay(),
                            isCompleted = false,
                            completedAtMillis = null,
                            createdAtMillis = System.currentTimeMillis(),
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
            d = d.plusDays(1)
        }
    }

    suspend fun toggleTaskCompletion(taskId: Long) {
        val now = System.currentTimeMillis()
        var updated: TaskEntity? = null
        db.withTransaction {
            val existing = taskDao.getTaskById(taskId) ?: return@withTransaction
            val newCompleted = !existing.isCompleted
            val newTask = existing.copy(
                isCompleted = newCompleted,
                completedAtMillis = if (newCompleted) now else null,
                updatedAtMillis = now
            )
            taskDao.updateTask(newTask)
            updated = newTask
            if (newCompleted) {
                historyDao.insertEntry(
                    CompletionHistoryEntity(
                        taskId = taskId,
                        taskTitle = existing.title,
                        completedDateEpochDay = LocalDate.now().toEpochDay(),
                        completedAtMillis = now
                    )
                )
            } else {
                historyDao.deleteByTaskId(taskId)
            }
        }
        updated?.let {
            if (it.isCompleted) {
                ReminderScheduler.cancel(context, it.id)
            } else if (it.reminderEnabled && it.reminderAtMillis != null) {
                ReminderScheduler.schedule(context, it)
            }
        }
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun togglePin(taskId: Long) {
        val existing = taskDao.getTaskById(taskId) ?: return
        taskDao.updateTask(
            existing.copy(
                isPinned = !existing.isPinned,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun moveTaskToDate(taskId: Long, newEpochDay: Long) {
        val existing = taskDao.getTaskById(taskId) ?: return
        taskDao.updateTask(
            existing.copy(
                dateEpochDay = newEpochDay,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun postponeTaskDays(taskId: Long, daysToAdd: Long) {
        val existing = taskDao.getTaskById(taskId) ?: return
        val newDate = LocalDate.ofEpochDay(existing.dateEpochDay).plusDays(daysToAdd).toEpochDay()
        taskDao.updateTask(
            existing.copy(
                dateEpochDay = newDate,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun moveTaskToQuadrant(taskId: Long, quadrant: Int) {
        val existing = taskDao.getTaskById(taskId) ?: return
        taskDao.updateTask(
            existing.copy(
                quadrant = quadrant,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun updateTaskColorAndHighlight(taskId: Long, colorKey: String?, isHighlighted: Boolean) {
        val existing = taskDao.getTaskById(taskId) ?: return
        taskDao.updateTask(
            existing.copy(
                colorKey = colorKey,
                isHighlighted = isHighlighted,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun softDeleteTask(taskId: Long) {
        taskDao.softDeleteTask(taskId)
        ReminderScheduler.cancel(context, taskId)
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun restoreTask(taskId: Long) {
        taskDao.restoreTask(taskId)
        val task = taskDao.getTaskById(taskId)
        if (task != null && task.reminderEnabled && task.reminderAtMillis != null && !task.isCompleted) {
            ReminderScheduler.schedule(context, task)
        }
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun toggleSubtask(subtask: SubtaskEntity) {
        subtaskDao.updateSubtask(subtask.copy(isCompleted = !subtask.isCompleted))
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun addSubtask(taskId: Long, title: String) {
        if (title.isBlank()) return
        val existing = subtaskDao.getSubtasksSync(taskId)
        subtaskDao.insertSubtask(
            SubtaskEntity(taskId = taskId, title = title.trim(), sortOrder = existing.size)
        )
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun deleteSubtask(subtask: SubtaskEntity) {
        subtaskDao.deleteSubtask(subtask)
        WidgetSyncManager.notifyAllWidgets(context)
    }

    suspend fun deleteAllData() {
        db.withTransaction {
            subtaskDao.deleteAllSubtasks()
            historyDao.deleteAllHistory()
            recurrenceDao.deleteAllRules()
            taskDao.deleteAllTasks()
        }
        WidgetSyncManager.notifyAllWidgets(context)
    }
}
