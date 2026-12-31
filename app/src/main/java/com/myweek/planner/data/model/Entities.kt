package com.myweek.planner.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TaskPriority(val level: Int) {
    LOW(0),
    MEDIUM(1),
    HIGH(2)
}

enum class EisenhowerQuadrant(val code: Int) {
    NONE(0),
    IMPORTANT_URGENT(1),
    IMPORTANT_NOT_URGENT(2),
    URGENT_NOT_IMPORTANT(3),
    NOT_IMPORTANT_NOT_URGENT(4)
}

enum class RecurrenceType(val code: Int) {
    NONE(0),
    DAILY(1),
    WEEKLY(2),
    SELECTED_DAYS(3)
}

enum class AppThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    AMOLED("amoled")
}

enum class AppLanguage(val code: String) {
    EN("en"),
    AR("ar")
}

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["dateEpochDay"]),
        Index(value = ["quadrant"]),
        Index(value = ["isDeleted"]),
        Index(value = ["isCompleted"]),
        Index(value = ["recurrenceRuleId"])
    ]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    /** LocalDate.toEpochDay() */
    val dateEpochDay: Long,
    /** Minutes since midnight (0..1439) or null if no time set */
    val timeMinutes: Int? = null,
    val priority: Int = TaskPriority.MEDIUM.level,
    val quadrant: Int = EisenhowerQuadrant.NONE.code,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val isPinned: Boolean = false,
    /** Optional calm color key (e.g. "blue", "green", "amber", "rose", "purple", "teal") or null */
    val colorKey: String? = null,
    /** Optional highlight independently of color */
    val isHighlighted: Boolean = false,
    /** Optional reminder timestamp in epoch millis */
    val reminderAtMillis: Long? = null,
    val reminderEnabled: Boolean = false,
    val recurrenceRuleId: Long? = null,
    /** Soft delete support for Undo Delete */
    val isDeleted: Boolean = false,
    val deletedAtMillis: Long? = null,
    val sortOrder: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["taskId"])]
)
data class SubtaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val taskId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "recurrence_rules")
data class RecurrenceRuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: Int = RecurrenceType.NONE.code,
    /** Comma-separated ISO DayOfWeek numbers (1=Mon..7=Sun) for SELECTED_DAYS */
    val selectedDaysCsv: String = "",
    val startDateEpochDay: Long,
    val endDateEpochDay: Long? = null
)

@Entity(
    tableName = "completion_history",
    indices = [
        Index(value = ["taskId"]),
        Index(value = ["completedDateEpochDay"])
    ]
)
data class CompletionHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val taskId: Long,
    val taskTitle: String,
    val completedDateEpochDay: Long,
    val completedAtMillis: Long
)
