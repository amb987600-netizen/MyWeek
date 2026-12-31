package com.myweek.planner.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myweek.planner.data.model.AppLanguage
import com.myweek.planner.data.model.AppThemeMode
import com.myweek.planner.data.preferences.AppPreferencesState
import com.myweek.planner.ui.theme.AppStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: AppPreferencesState,
    strings: AppStrings,
    onThemeChange: (AppThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onFeatureToggle: (String, Boolean) -> Unit,
    onShowCompletedChange: (Boolean) -> Unit,
    onWidgetShowCompletedChange: (Boolean) -> Unit,
    onWidgetShowProgressChange: (Boolean) -> Unit,
    onNotificationsEnabledChange: (Boolean) -> Unit,
    onSilentChange: (Boolean) -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onAutoBackupChange: (Boolean) -> Unit,
    onBackupNow: () -> Unit,
    onExportJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onSetPin: (String) -> Unit,
    onDeleteAllData: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Appearance
        SectionCard(title = strings.appearance) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    AppThemeMode.SYSTEM to strings.themeSystem,
                    AppThemeMode.LIGHT to strings.themeLight,
                    AppThemeMode.DARK to strings.themeDark,
                    AppThemeMode.AMOLED to strings.themeAmoled
                ).forEach { (mode, label) ->
                    FilterChip(
                        selected = prefs.themeMode == mode,
                        onClick = { onThemeChange(mode) },
                        label = { Text(label) }
                    )
                }
            }
        }

        // Language
        SectionCard(title = strings.language) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = prefs.language == AppLanguage.EN,
                    onClick = { onLanguageChange(AppLanguage.EN) },
                    label = { Text("English (LTR)") }
                )
                FilterChip(
                    selected = prefs.language == AppLanguage.AR,
                    onClick = { onLanguageChange(AppLanguage.AR) },
                    label = { Text("العربية (RTL)") }
                )
            }
        }

        // Feature Management (22 independent toggles)
        val f = prefs.features
        SectionCard(title = strings.featureManagement) {
            ToggleRow(strings.weeklyPlanner, f.weeklyPlanner) { onFeatureToggle("weeklyPlanner", it) }
            ToggleRow(strings.eisenhowerMatrix, f.eisenhowerMatrix) { onFeatureToggle("eisenhowerMatrix", it) }
            ToggleRow("Weekly Widget", f.weeklyWidget) { onFeatureToggle("weeklyWidget", it) }
            ToggleRow("Eisenhower Widget", f.eisenhowerWidget) { onFeatureToggle("eisenhowerWidget", it) }
            ToggleRow(strings.notifications, f.notifications) { onFeatureToggle("notifications", it) }
            ToggleRow(strings.taskColor, f.taskColors) { onFeatureToggle("taskColors", it) }
            ToggleRow(strings.highlight, f.taskHighlight) { onFeatureToggle("taskHighlight", it) }
            ToggleRow(strings.postpone, f.quickPostpone) { onFeatureToggle("quickPostpone", it) }
            ToggleRow(strings.search, f.quickSearch) { onFeatureToggle("quickSearch", it) }
            ToggleRow(strings.recurrence, f.recurringTasks) { onFeatureToggle("recurringTasks", it) }
            ToggleRow("Undo Delete", f.undoDelete) { onFeatureToggle("undoDelete", it) }
            ToggleRow(strings.autoBackup, f.automaticBackup) { onFeatureToggle("automaticBackup", it) }
            ToggleRow(strings.pin, f.pinTasks) { onFeatureToggle("pinTasks", it) }
            ToggleRow(strings.completionHistory, f.completionHistory) { onFeatureToggle("completionHistory", it) }
            ToggleRow(strings.monthlyCalendar, f.monthlyCalendar) { onFeatureToggle("monthlyCalendar", it) }
            ToggleRow(strings.overdueTasks, f.overdueTasks) { onFeatureToggle("overdueTasks", it) }
            ToggleRow(strings.statistics, f.productivityStatistics) { onFeatureToggle("productivityStatistics", it) }
            ToggleRow(strings.pomodoro, f.pomodoroTimer) { onFeatureToggle("pomodoroTimer", it) }
            ToggleRow("Drag & Drop", f.dragAndDrop) { onFeatureToggle("dragAndDrop", it) }
            ToggleRow(strings.todayOnly, f.todayView) { onFeatureToggle("todayView", it) }
            ToggleRow(strings.appLock, f.appLock) { onFeatureToggle("appLock", it) }
            ToggleRow(strings.exportTasks, f.exportTasks) { onFeatureToggle("exportTasks", it) }
        }

        // Weekly Settings
        SectionCard(title = strings.weeklySettings) {
            ToggleRow(strings.showCompleted, prefs.showCompletedTasks, onShowCompletedChange)
        }

        // Widget Settings
        SectionCard(title = strings.widgetSettings) {
            ToggleRow(strings.showCompleted, prefs.widgetShowCompleted, onWidgetShowCompletedChange)
            ToggleRow(strings.showProgress, prefs.widgetShowProgress, onWidgetShowProgressChange)
        }

        // Notifications
        SectionCard(title = strings.notifications) {
            ToggleRow(strings.notifications, prefs.notificationsEnabled, onNotificationsEnabledChange)
            ToggleRow(strings.silentMode, prefs.notificationSilent, onSilentChange)
            ToggleRow(strings.vibrate, prefs.notificationVibrate, onVibrateChange)
        }

        // Backup & Restore
        SectionCard(title = strings.backupRestore) {
            ToggleRow(strings.autoBackup, prefs.autoBackupEnabled, onAutoBackupChange)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onBackupNow) { Text(strings.backupNow) }
                OutlinedButton(onClick = onExportJson) { Text(strings.exportJson) }
                OutlinedButton(onClick = onRestoreJson) { Text(strings.restoreBackup) }
            }
        }

        // Export Tasks
        if (prefs.features.exportTasks) {
            SectionCard(title = strings.exportTasks) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExportCsv) { Text(strings.exportCsv) }
                    OutlinedButton(onClick = onExportPdf) { Text(strings.exportPdf) }
                }
            }
        }

        // Security
        SectionCard(title = strings.security) {
            OutlinedButton(onClick = { showPinDialog = true }) {
                Text(strings.setPin)
            }
        }

        // Data Management
        SectionCard(title = strings.dataManagement) {
            OutlinedButton(onClick = { showDeleteAllDialog = true }) {
                Text(strings.deleteAllData, color = MaterialTheme.colorScheme.error)
            }
        }

        // About
        SectionCard(title = strings.about) {
            Text(strings.appName, fontWeight = FontWeight.Bold)
            Text(strings.versionLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Video Description (MANDATORY LAST SECTION)
        SectionCard(title = strings.videoDescription) {
            Text(strings.videoDescriptionBody, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Button(onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText(strings.videoDescription, strings.videoDescriptionBody))
                Toast.makeText(context, strings.copied, Toast.LENGTH_SHORT).show()
            }) {
                Text(strings.copy)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text(strings.deleteAllData) },
            text = { Text(strings.deleteAllConfirm) },
            dismissButton = { TextButton(onClick = { showDeleteAllDialog = false }) { Text(strings.cancel) } },
            confirmButton = {
                Button(onClick = {
                    showDeleteAllDialog = false
                    onDeleteAllData()
                }) { Text(strings.delete) }
            }
        )
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(strings.setPin) },
            text = {
                OutlinedTextField(
                    value = pinText,
                    onValueChange = { pinText = it },
                    label = { Text("PIN") },
                    singleLine = true
                )
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text(strings.cancel) } },
            confirmButton = {
                Button(onClick = {
                    onSetPin(pinText.trim())
                    showPinDialog = false
                    pinText = ""
                }) { Text(strings.save) }
            }
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
