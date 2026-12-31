package com.myweek.planner.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.myweek.planner.data.model.CompletionHistoryEntity
import com.myweek.planner.data.model.RecurrenceRuleEntity
import com.myweek.planner.data.model.SubtaskEntity
import com.myweek.planner.data.model.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query(
        """
        SELECT * FROM tasks
        WHERE isDeleted = 0
          AND dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY isPinned DESC, isCompleted ASC, sortOrder ASC, priority DESC, id ASC
        """
    )
    fun observeTasksBetween(startEpochDay: Long, endEpochDay: Long): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE isDeleted = 0
          AND dateEpochDay = :epochDay
        ORDER BY isPinned DESC, isCompleted ASC, sortOrder ASC, priority DESC, id ASC
        """
    )
    fun observeTasksForDay(epochDay: Long): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE isDeleted = 0
          AND dateEpochDay = :epochDay
        ORDER BY isPinned DESC, isCompleted ASC, sortOrder ASC, priority DESC, id ASC
        """
    )
    suspend fun getTasksForDaySync(epochDay: Long): List<TaskEntity>

    @Query(
        """
        SELECT * FROM tasks
        WHERE isDeleted = 0
          AND dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY isPinned DESC, isCompleted ASC, sortOrder ASC, priority DESC, id ASC
        """
    )
    suspend fun getTasksBetweenSync(startEpochDay: Long, endEpochDay: Long): List<TaskEntity>

    @Query(
        """
        SELECT * FROM tasks
        WHERE isDeleted = 0
          AND quadrant = :quadrant
        ORDER BY isPinned DESC, isCompleted ASC, sortOrder ASC, priority DESC, id ASC
        """
    )
    fun observeTasksForQuadrant(quadrant: Int): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE isDeleted = 0
          AND quadrant > 0
        ORDER BY quadrant ASC, isPinned DESC, isCompleted ASC, sortOrder ASC, priority DESC, id ASC
        """
    )
    fun observeAllMatrixTasks(): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE isDeleted = 0
          AND quadrant = :quadrant
        ORDER BY isPinned DESC, isCompleted ASC, sortOrder ASC, priority DESC, id ASC
        """
    )
    suspend fun getTasksForQuadrantSync(quadrant: Int): List<TaskEntity>

    @Query(
        """
        SELECT * FROM tasks
        WHERE isDeleted = 0
          AND isCompleted = 0
          AND dateEpochDay < :todayEpochDay
        ORDER BY dateEpochDay ASC, priority DESC, id ASC
        """
    )
    fun observeOverdueTasks(todayEpochDay: Long): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE isDeleted = 0
          AND (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
        ORDER BY isPinned DESC, isCompleted ASC, dateEpochDay DESC, id DESC
        """
    )
    fun searchTasks(query: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isDeleted = 0 ORDER BY dateEpochDay ASC, id ASC")
    fun observeAllActiveTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isDeleted = 0 ORDER BY dateEpochDay ASC, id ASC")
    suspend fun getAllActiveTasksSync(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    fun observeTaskById(id: Long): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE recurrenceRuleId = :ruleId AND dateEpochDay = :epochDay AND isDeleted = 0 LIMIT 1")
    suspend fun findRecurringInstance(ruleId: Long, epochDay: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE reminderEnabled = 1 AND reminderAtMillis IS NOT NULL AND isCompleted = 0 AND isDeleted = 0")
    suspend fun getTasksWithActiveReminders(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>): List<Long>

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("UPDATE tasks SET isDeleted = 1, deletedAtMillis = :now, updatedAtMillis = :now WHERE id = :id")
    suspend fun softDeleteTask(id: Long, now: Long = System.currentTimeMillis())

    @Query("UPDATE tasks SET isDeleted = 0, deletedAtMillis = NULL, updatedAtMillis = :now WHERE id = :id")
    suspend fun restoreTask(id: Long, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun hardDeleteTask(id: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()
}

@Dao
interface SubtaskDao {
    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY sortOrder ASC, id ASC")
    fun observeSubtasks(taskId: Long): Flow<List<SubtaskEntity>>

    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY sortOrder ASC, id ASC")
    suspend fun getSubtasksSync(taskId: Long): List<SubtaskEntity>

    @Query("SELECT * FROM subtasks ORDER BY taskId ASC, sortOrder ASC, id ASC")
    suspend fun getAllSubtasksSync(): List<SubtaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtask(subtask: SubtaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtasks(subtasks: List<SubtaskEntity>)

    @Update
    suspend fun updateSubtask(subtask: SubtaskEntity)

    @Delete
    suspend fun deleteSubtask(subtask: SubtaskEntity)

    @Query("DELETE FROM subtasks WHERE taskId = :taskId")
    suspend fun deleteSubtasksForTask(taskId: Long)

    @Query("DELETE FROM subtasks")
    suspend fun deleteAllSubtasks()
}

@Dao
interface RecurrenceDao {
    @Query("SELECT * FROM recurrence_rules WHERE id = :id LIMIT 1")
    suspend fun getRuleById(id: Long): RecurrenceRuleEntity?

    @Query("SELECT * FROM recurrence_rules")
    suspend fun getAllRulesSync(): List<RecurrenceRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: RecurrenceRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<RecurrenceRuleEntity>)

    @Update
    suspend fun updateRule(rule: RecurrenceRuleEntity)

    @Query("DELETE FROM recurrence_rules WHERE id = :id")
    suspend fun deleteRule(id: Long)

    @Query("DELETE FROM recurrence_rules")
    suspend fun deleteAllRules()
}

@Dao
interface CompletionHistoryDao {
    @Query("SELECT * FROM completion_history ORDER BY completedAtMillis DESC")
    fun observeAllHistory(): Flow<List<CompletionHistoryEntity>>

    @Query(
        """
        SELECT * FROM completion_history
        WHERE taskTitle LIKE '%' || :query || '%'
        ORDER BY completedAtMillis DESC
        """
    )
    fun searchHistory(query: String): Flow<List<CompletionHistoryEntity>>

    @Query("SELECT * FROM completion_history ORDER BY completedAtMillis DESC")
    suspend fun getAllHistorySync(): List<CompletionHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: CompletionHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<CompletionHistoryEntity>)

    @Query("DELETE FROM completion_history WHERE taskId = :taskId")
    suspend fun deleteByTaskId(taskId: Long)

    @Query("DELETE FROM completion_history")
    suspend fun deleteAllHistory()
}
