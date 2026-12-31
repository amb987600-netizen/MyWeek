package com.myweek.planner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myweek.planner.data.model.AppLanguage
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.preferences.AppPreferencesState
import com.myweek.planner.ui.components.TaskItemRow
import com.myweek.planner.ui.theme.AppStrings
import com.myweek.planner.util.DateUtils
import java.time.LocalDate

@Composable
fun WeeklyPlannerScreen(
    weekStart: LocalDate,
    tasks: List<TaskEntity>,
    prefs: AppPreferencesState,
    strings: AppStrings,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onCurrentWeek: () -> Unit,
    onToggleShowCompleted: () -> Unit,
    onToggleTodayOnly: () -> Unit,
    onAddTask: (Long) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onTogglePin: (Long) -> Unit,
    onPostpone: (Long, Long) -> Unit,
    onMoveToQuadrant: (Long, Int) -> Unit
) {
    val todayEpoch = LocalDate.now().toEpochDay()
    val days = DateUtils.weekDays(weekStart)
    val byDay = tasks.groupBy { it.dateEpochDay }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Week navigation bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPrevWeek) {
                Icon(Icons.Default.ChevronLeft, contentDescription = strings.prevWeek)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = DateUtils.weekRangeLabel(weekStart, prefs.language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCurrentWeek) {
                    Icon(Icons.Default.Today, contentDescription = strings.currentWeek)
                }
                IconButton(onClick = onNextWeek) {
                    Icon(Icons.Default.ChevronRight, contentDescription = strings.nextWeekShort)
                }
            }
        }

        // Quick filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = prefs.showCompletedTasks,
                onClick = onToggleShowCompleted,
                label = {
                    Text(if (prefs.showCompletedTasks) strings.hideCompleted else strings.showCompleted)
                }
            )
            if (prefs.features.todayView) {
                FilterChip(
                    selected = prefs.todayOnlyMode,
                    onClick = onToggleTodayOnly,
                    label = { Text(strings.todayOnly) }
                )
            }
        }

        if (prefs.todayOnlyMode && prefs.features.todayView) {
            DayCard(
                date = LocalDate.now(),
                isToday = true,
                tasks = byDay[todayEpoch].orEmpty(),
                prefs = prefs,
                strings = strings,
                onAddTask = { onAddTask(todayEpoch) },
                onEditTask = onEditTask,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask,
                onTogglePin = onTogglePin,
                onPostpone = onPostpone,
                onMoveToQuadrant = onMoveToQuadrant,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // Saturday | Sunday
            // Monday   | Tuesday
            // Wednesday| Thursday
            // Friday   | Empty box
            val pairs = listOf(
                days[0] to days[1],
                days[2] to days[3],
                days[4] to days[5],
                days[6] to null
            )
            pairs.forEach { (left, right) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DayCard(
                        date = left,
                        isToday = left.toEpochDay() == todayEpoch,
                        tasks = byDay[left.toEpochDay()].orEmpty(),
                        prefs = prefs,
                        strings = strings,
                        onAddTask = { onAddTask(left.toEpochDay()) },
                        onEditTask = onEditTask,
                        onToggleTask = onToggleTask,
                        onDeleteTask = onDeleteTask,
                        onTogglePin = onTogglePin,
                        onPostpone = onPostpone,
                        onMoveToQuadrant = onMoveToQuadrant,
                        modifier = Modifier.weight(1f)
                    )
                    if (right != null) {
                        DayCard(
                            date = right,
                            isToday = right.toEpochDay() == todayEpoch,
                            tasks = byDay[right.toEpochDay()].orEmpty(),
                            prefs = prefs,
                            strings = strings,
                            onAddTask = { onAddTask(right.toEpochDay()) },
                            onEditTask = onEditTask,
                            onToggleTask = onToggleTask,
                            onDeleteTask = onDeleteTask,
                            onTogglePin = onTogglePin,
                            onPostpone = onPostpone,
                            onMoveToQuadrant = onMoveToQuadrant,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Clean empty box next to Friday
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 140.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ) {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun DayCard(
    date: LocalDate,
    isToday: Boolean,
    tasks: List<TaskEntity>,
    prefs: AppPreferencesState,
    strings: AppStrings,
    onAddTask: () -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onTogglePin: (Long) -> Unit,
    onPostpone: (Long, Long) -> Unit,
    onMoveToQuadrant: (Long, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val total = tasks.size
    val done = tasks.count { it.isCompleted }
    val left = total - done
    val progress = if (total == 0) 0f else done.toFloat() / total.toFloat()
    val visibleTasks = if (prefs.showCompletedTasks) tasks else tasks.filter { !it.isCompleted }

    Card(
        modifier = modifier.heightIn(min = 140.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isToday) 1.5.dp else 1.dp,
            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateUtils.dayName(date, prefs.language),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = DateUtils.shortDate(date, prefs.language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onAddTask, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = strings.addTask,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            )
            Text(
                text = "${strings.completed}: $done • ${strings.remaining}: $left • ${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp, bottom = 6.dp)
            )

            if (visibleTasks.isEmpty()) {
                Text(
                    text = strings.noTasks,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    visibleTasks.forEach { task ->
                        TaskItemRow(
                            task = task,
                            strings = strings,
                            themeMode = prefs.themeMode,
                            features = prefs.features,
                            compact = true,
                            onToggleComplete = { onToggleTask(task.id) },
                            onEdit = { onEditTask(task) },
                            onDelete = { onDeleteTask(task.id) },
                            onTogglePin = { onTogglePin(task.id) },
                            onPostpone = { days -> onPostpone(task.id, days) },
                            onMoveToQuadrant = { q -> onMoveToQuadrant(task.id, q) }
                        )
                    }
                }
            }
        }
    }
}
