package com.myweek.planner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.preferences.AppPreferencesState
import com.myweek.planner.ui.components.TaskItemRow
import com.myweek.planner.ui.theme.AppStrings

@Composable
fun EisenhowerMatrixScreen(
    tasks: List<TaskEntity>,
    prefs: AppPreferencesState,
    strings: AppStrings,
    onAddTask: (Int) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onTogglePin: (Long) -> Unit,
    onPostpone: (Long, Long) -> Unit,
    onMoveToQuadrant: (Long, Int) -> Unit
) {
    val q1 = tasks.filter { it.quadrant == 1 }
    val q2 = tasks.filter { it.quadrant == 2 }
    val q3 = tasks.filter { it.quadrant == 3 }
    val q4 = tasks.filter { it.quadrant == 4 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuadrantCard(
                title = strings.q1Title,
                badge = "Q1",
                tasks = q1,
                prefs = prefs,
                strings = strings,
                onAddTask = { onAddTask(1) },
                onEditTask = onEditTask,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask,
                onTogglePin = onTogglePin,
                onPostpone = onPostpone,
                onMoveToQuadrant = onMoveToQuadrant,
                modifier = Modifier.weight(1f)
            )
            QuadrantCard(
                title = strings.q2Title,
                badge = "Q2",
                tasks = q2,
                prefs = prefs,
                strings = strings,
                onAddTask = { onAddTask(2) },
                onEditTask = onEditTask,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask,
                onTogglePin = onTogglePin,
                onPostpone = onPostpone,
                onMoveToQuadrant = onMoveToQuadrant,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuadrantCard(
                title = strings.q3Title,
                badge = "Q3",
                tasks = q3,
                prefs = prefs,
                strings = strings,
                onAddTask = { onAddTask(3) },
                onEditTask = onEditTask,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask,
                onTogglePin = onTogglePin,
                onPostpone = onPostpone,
                onMoveToQuadrant = onMoveToQuadrant,
                modifier = Modifier.weight(1f)
            )
            QuadrantCard(
                title = strings.q4Title,
                badge = "Q4",
                tasks = q4,
                prefs = prefs,
                strings = strings,
                onAddTask = { onAddTask(4) },
                onEditTask = onEditTask,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask,
                onTogglePin = onTogglePin,
                onPostpone = onPostpone,
                onMoveToQuadrant = onMoveToQuadrant,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(64.dp))
    }
}

@Composable
private fun QuadrantCard(
    title: String,
    badge: String,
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
    Card(
        modifier = modifier.heightIn(min = 220.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onAddTask, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Add, contentDescription = strings.addTask, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (tasks.isEmpty()) {
                Text(strings.noTasks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tasks.forEach { task ->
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
                            onPostpone = { d -> onPostpone(task.id, d) },
                            onMoveToQuadrant = { q -> onMoveToQuadrant(task.id, q) }
                        )
                    }
                }
            }
        }
    }
}
