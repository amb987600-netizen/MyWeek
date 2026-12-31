package com.myweek.planner.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.myweek.planner.data.model.CompletionHistoryEntity
import com.myweek.planner.data.model.RecurrenceRuleEntity
import com.myweek.planner.data.model.SubtaskEntity
import com.myweek.planner.data.model.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        SubtaskEntity::class,
        RecurrenceRuleEntity::class,
        CompletionHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun subtaskDao(): SubtaskDao
    abstract fun recurrenceDao(): RecurrenceDao
    abstract fun completionHistoryDao(): CompletionHistoryDao

    companion object {
        const val DATABASE_NAME = "my_week.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
