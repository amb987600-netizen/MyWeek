package com.myweek.planner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myweek.planner.data.model.CompletionHistoryEntity
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.preferences.AppPreferencesState
import com.myweek.planner.ui.PomodoroState
import com.myweek.planner.ui.components.TaskItemRow
import com.myweek.planner.ui.theme.AppStrings
import com.myweek.planner.util.DateUtils
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

@Composable
fun SearchScreen(
    query: String,
    results: List<TaskEntity>,
    prefs: AppPreferencesState,
    strings: AppStrings,
    onQueryChange: (String) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onTogglePin: (Long) -> Unit,
    onPostpone: (Long, Long) -> Unit,
    onMoveToQuadrant: (Long, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text(strings.searchHint) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (results.isEmpty()) {
            Text(strings.noResults, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            results.forEach { task ->
                TaskItemRow(
                    task = task,
                    strings = strings,
                    themeMode = prefs.themeMode,
                    features = prefs.features,
                    onToggleComplete = { onToggleTask(task.id) },
                    onEdit = { onEditTask(task) },
                    onDelete = { onDeleteTask(task.id) },
                    onTogglePin = { onTogglePin(task.id) },
                    onPostpone = { d -> onPostpone(task.id, d) },
                    onMoveToQuadrant = { q -> onMoveToQuadrant(task.id, q) }
                )
            }
        }
    }
}

@Composable
fun OverdueTasksScreen(
    tasks: List<TaskEntity>,
    prefs: AppPreferencesState,
    strings: AppStrings,
    onEditTask: (TaskEntity) -> Unit,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onTogglePin: (Long) -> Unit,
    onPostpone: (Long, Long) -> Unit,
    onMoveToQuadrant: (Long, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (tasks.isEmpty()) {
            Text(strings.noOverdue, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
        } else {
            tasks.forEach { task ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = DateUtils.shortDate(LocalDate.ofEpochDay(task.dateEpochDay), prefs.language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    TaskItemRow(
                        task = task,
                        strings = strings,
                        themeMode = prefs.themeMode,
                        features = prefs.features,
                        onToggleComplete = { onToggleTask(task.id) },
                        onEdit = { onEditTask(task) },
                        onDelete = { onDeleteTask(task.id) },
                        onTogglePin = { onTogglePin(task.id) },
                        onPostpone = { d -> onPostpone(task.id, d) },
                        onMoveToQuadrant = { q -> onMoveToQuadrant(task.id, q) }
                    )
                }
            }
        }
    }
}

@Composable
fun CompletionHistoryScreen(
    history: List<CompletionHistoryEntity>,
    prefs: AppPreferencesState,
    strings: AppStrings
) {
    var filter by remember { mutableStateOf("") }
    val filtered = if (filter.isBlank()) history else history.filter { it.taskTitle.contains(filter, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = filter,
            onValueChange = { filter = it },
            placeholder = { Text(strings.searchHint) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (filtered.isEmpty()) {
            Text(strings.noHistory, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            filtered.groupBy { it.completedDateEpochDay }.toSortedMap(reverseOrder()).forEach { (epochDay, items) ->
                Text(
                    text = DateUtils.fullDate(LocalDate.ofEpochDay(epochDay), prefs.language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
                items.forEach { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = "✓ ${entry.taskTitle}",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyCalendarScreen(
    tasks: List<TaskEntity>,
    prefs: AppPreferencesState,
    strings: AppStrings,
    onAddTask: (Long) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onTogglePin: (Long) -> Unit,
    onPostpone: (Long, Long) -> Unit,
    onMoveToQuadrant: (Long, Int) -> Unit
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val tasksByDay = tasks.groupBy { it.dateEpochDay }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = null)
            }
            Text(
                text = DateUtils.monthYear(currentMonth.atDay(1), prefs.language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }
        }

        val daysInMonth = currentMonth.lengthOfMonth()
        val firstDay = currentMonth.atDay(1)
        val rows = (1..daysInMonth).chunked(7)
        rows.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { dayNum ->
                    val d = currentMonth.atDay(dayNum)
                    val isSelected = d == selectedDate
                    val hasTasks = !tasksByDay[d.toEpochDay()].isNullOrEmpty()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable { selectedDate = d }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$dayNum",
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (hasTasks) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.primary
                                        )
                                )
                            }
                        }
                    }
                }
                repeat(7 - week.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = DateUtils.fullDate(selectedDate, prefs.language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedButton(onClick = { onAddTask(selectedDate.toEpochDay()) }) {
                Text(strings.addTask)
            }
        }

        val dayTasks = tasksByDay[selectedDate.toEpochDay()].orEmpty()
        if (dayTasks.isEmpty()) {
            Text(strings.noTasks, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            dayTasks.forEach { task ->
                TaskItemRow(
                    task = task,
                    strings = strings,
                    themeMode = prefs.themeMode,
                    features = prefs.features,
                    onToggleComplete = { onToggleTask(task.id) },
                    onEdit = { onEditTask(task) },
                    onDelete = { onDeleteTask(task.id) },
                    onTogglePin = { onTogglePin(task.id) },
                    onPostpone = { d -> onPostpone(task.id, d) },
                    onMoveToQuadrant = { q -> onMoveToQuadrant(task.id, q) }
                )
            }
        }
    }
}

@Composable
fun StatisticsScreen(
    allTasks: List<TaskEntity>,
    overdueCount: Int,
    strings: AppStrings
) {
    val today = LocalDate.now()
    val weekStart = DateUtils.weekStartSaturday(today).toEpochDay()
    val weekEnd = weekStart + 6
    val monthStart = today.withDayOfMonth(1).toEpochDay()

    val total = allTasks.size
    val completedTotal = allTasks.count { it.isCompleted }
    val rate = if (total == 0) 0f else completedTotal.toFloat() / total.toFloat()
    val doneToday = allTasks.count { it.isCompleted && it.dateEpochDay == today.toEpochDay() }
    val doneWeek = allTasks.count { it.isCompleted && it.dateEpochDay in weekStart..weekEnd }
    val doneMonth = allTasks.count { it.isCompleted && it.dateEpochDay >= monthStart }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(strings.completionRate, "${(rate * 100).toInt()}%", rate)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(strings.totalTasks, "$total", null, Modifier.weight(1f))
            StatCard(strings.overdueCount, "$overdueCount", null, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(strings.doneToday, "$doneToday", null, Modifier.weight(1f))
            StatCard(strings.doneThisWeek, "$doneWeek", null, Modifier.weight(1f))
        }
        StatCard(strings.doneThisMonth, "$doneMonth", null)
    }
}

@Composable
private fun StatCard(label: String, value: String, progress: Float?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            if (progress != null) {
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun PomodoroScreen(
    state: PomodoroState,
    workMinutes: Int,
    breakMinutes: Int,
    strings: AppStrings,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    onUpdateDurations: (Int, Int) -> Unit
) {
    val mins = state.secondsLeft / 60
    val secs = state.secondsLeft % 60
    val timeText = String.format(Locale.US, "%02d:%02d", mins, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = if (state.isBreak) strings.rest else strings.work,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = timeText,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onToggle) {
                Text(if (state.isRunning) strings.pause else strings.start)
            }
            OutlinedButton(onClick = onReset) {
                Text(strings.reset)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${strings.workMinutes}: $workMinutes")
                    Row {
                        OutlinedButton(onClick = { onUpdateDurations((workMinutes - 5).coerceAtLeast(5), breakMinutes) }) { Text("-5") }
                        OutlinedButton(onClick = { onUpdateDurations((workMinutes + 5).coerceAtMost(90), breakMinutes) }) { Text("+5") }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${strings.breakMinutes}: $breakMinutes")
                    Row {
                        OutlinedButton(onClick = { onUpdateDurations(workMinutes, (breakMinutes - 1).coerceAtLeast(1)) }) { Text("-1") }
                        OutlinedButton(onClick = { onUpdateDurations(workMinutes, (breakMinutes + 1).coerceAtMost(30)) }) { Text("+1") }
                    }
                }
            }
        }
    }
}

@Composable
fun AppLockScreen(
    expectedPin: String,
    strings: AppStrings,
    onUnlocked: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(strings.enterPin, style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = pinInput,
            onValueChange = {
                pinInput = it
                error = false
            },
            singleLine = true,
            isError = error,
            supportingText = { if (error) Text(strings.wrongPin) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            if (pinInput == expectedPin) onUnlocked() else error = true
        }) {
            Text(strings.unlock)
        }
    }
}
