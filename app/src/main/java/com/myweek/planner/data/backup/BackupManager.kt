package com.myweek.planner.data.backup

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.room.withTransaction
import com.google.gson.GsonBuilder
import com.myweek.planner.data.local.AppDatabase
import com.myweek.planner.data.model.CompletionHistoryEntity
import com.myweek.planner.data.model.RecurrenceRuleEntity
import com.myweek.planner.data.model.SubtaskEntity
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.preferences.AppPreferences
import com.myweek.planner.data.preferences.AppPreferencesState
import com.myweek.planner.widget.WidgetSyncManager
import java.io.File
import java.io.OutputStream
import java.time.LocalDate

data class BackupPayload(
    val version: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val tasks: List<TaskEntity> = emptyList(),
    val subtasks: List<SubtaskEntity> = emptyList(),
    val recurrenceRules: List<RecurrenceRuleEntity> = emptyList(),
    val completionHistory: List<CompletionHistoryEntity> = emptyList(),
    val preferences: AppPreferencesState? = null
)

class BackupManager(
    private val context: Context,
    private val db: AppDatabase = AppDatabase.getInstance(context),
    private val prefs: AppPreferences = AppPreferences(context)
) {
    private val gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun createBackupJson(): String {
        val payload = BackupPayload(
            tasks = db.taskDao().getAllActiveTasksSync(),
            subtasks = db.subtaskDao().getAllSubtasksSync(),
            recurrenceRules = db.recurrenceDao().getAllRulesSync(),
            completionHistory = db.completionHistoryDao().getAllHistorySync(),
            preferences = prefs.getSnapshot()
        )
        return gson.toJson(payload)
    }

    /**
     * Safe atomic local backup: writes to a temp file first, only replacing the good backup on success.
     */
    suspend fun performLocalAutoBackup(): Result<File> = runCatching {
        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val target = File(dir, "my_week_auto_backup.json")
        val tmp = File(dir, "my_week_auto_backup.tmp")
        val json = createBackupJson()
        tmp.writeText(json, Charsets.UTF_8)
        if (target.exists()) target.delete()
        if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
        target
    }

    suspend fun exportJsonToUri(uri: Uri): Result<Unit> = runCatching {
        val json = createBackupJson()
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
        } ?: error("Unable to open output stream")
    }

    suspend fun restoreFromJson(json: String): Result<Int> = runCatching {
        val payload = gson.fromJson(json, BackupPayload::class.java)
            ?: error("Invalid backup file")
        db.withTransaction {
            db.subtaskDao().deleteAllSubtasks()
            db.completionHistoryDao().deleteAllHistory()
            db.recurrenceDao().deleteAllRules()
            db.taskDao().deleteAllTasks()

            if (payload.recurrenceRules.isNotEmpty()) {
                db.recurrenceDao().insertRules(payload.recurrenceRules)
            }
            if (payload.tasks.isNotEmpty()) {
                db.taskDao().insertTasks(payload.tasks)
            }
            if (payload.subtasks.isNotEmpty()) {
                db.subtaskDao().insertSubtasks(payload.subtasks)
            }
            if (payload.completionHistory.isNotEmpty()) {
                db.completionHistoryDao().insertEntries(payload.completionHistory)
            }
        }
        payload.preferences?.let { prefs.restoreFromBackup(it) }
        WidgetSyncManager.notifyAllWidgets(context)
        payload.tasks.size
    }

    suspend fun restoreFromUri(uri: Uri): Result<Int> = runCatching {
        val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("Unable to open backup file")
        restoreFromJson(json).getOrThrow()
    }

    suspend fun exportCsvToUri(uri: Uri, startEpochDay: Long?, endEpochDay: Long?): Result<Int> = runCatching {
        val all = db.taskDao().getAllActiveTasksSync()
        val tasks = all.filter { t ->
            (startEpochDay == null || t.dateEpochDay >= startEpochDay) &&
                (endEpochDay == null || t.dateEpochDay <= endEpochDay)
        }
        val sb = StringBuilder()
        sb.appendLine("ID,Title,Description,Date,Priority,Quadrant,Completed,Pinned,Color,Highlighted")
        for (t in tasks) {
            val title = t.title.replace("\"", "\"\"")
            val desc = t.description.replace("\"", "\"\"").replace("\n", " ")
            sb.appendLine(
                "${t.id},\"$title\",\"$desc\",${LocalDate.ofEpochDay(t.dateEpochDay)},${t.priority},${t.quadrant},${t.isCompleted},${t.isPinned},${t.colorKey ?: ""},${t.isHighlighted}"
            )
        }
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(sb.toString().toByteArray(Charsets.UTF_8))
        } ?: error("Unable to open output stream")
        tasks.size
    }

    suspend fun exportPdfToUri(uri: Uri, startEpochDay: Long?, endEpochDay: Long?): Result<Int> = runCatching {
        val all = db.taskDao().getAllActiveTasksSync()
        val tasks = all.filter { t ->
            (startEpochDay == null || t.dateEpochDay >= startEpochDay) &&
                (endEpochDay == null || t.dateEpochDay <= endEpochDay)
        }
        val pdf = PdfDocument()
        val paint = Paint().apply { textSize = 12f }
        val titlePaint = Paint().apply {
            textSize = 18f
            isFakeBoldText = true
        }
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
        var y = 48f
        page.canvas.drawText("My Week — Tasks Export", 36f, y, titlePaint)
        y += 28f
        for (t in tasks) {
            if (y > 800f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
                y = 48f
            }
            val check = if (t.isCompleted) "[x]" else "[ ]"
            val line = "$check ${LocalDate.ofEpochDay(t.dateEpochDay)} — ${t.title}"
            page.canvas.drawText(line.take(80), 36f, y, paint)
            y += 20f
        }
        pdf.finishPage(page)
        context.contentResolver.openOutputStream(uri)?.use { out: OutputStream ->
            pdf.writeTo(out)
        } ?: error("Unable to open output stream")
        pdf.close()
        tasks.size
    }
}
