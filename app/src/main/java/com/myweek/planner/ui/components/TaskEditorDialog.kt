package com.myweek.planner.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.myweek.planner.data.model.AppLanguage
import com.myweek.planner.data.model.EisenhowerQuadrant
import com.myweek.planner.data.model.RecurrenceType
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.model.TaskPriority
import com.myweek.planner.data.preferences.FeatureToggles
import com.myweek.planner.ui.theme.AppStrings
import com.myweek.planner.ui.theme.TaskPalette
import com.myweek.planner.util.DateUtils
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskEditorDialog(
    initialTask: TaskEntity?,
    defaultEpochDay: Long,
    defaultQuadrant: Int = EisenhowerQuadrant.NONE.code,
    initialSubtasks: List<String> = emptyList(),
    strings: AppStrings,
    language: AppLanguage,
    features: FeatureToggles,
    onDismiss: () -> Unit,
    onSave: (
        task: TaskEntity,
        subtasks: List<String>,
        recurrenceType: RecurrenceType
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var description by remember { mutableStateOf(initialTask?.description ?: "") }
    var epochDay by remember { mutableLongStateOf(initialTask?.dateEpochDay ?: defaultEpochDay) }
    var priority by remember { mutableIntStateOf(initialTask?.priority ?: TaskPriority.MEDIUM.level) }
    var quadrant by remember { mutableIntStateOf(initialTask?.quadrant ?: defaultQuadrant) }
    var colorKey by remember { mutableStateOf(initialTask?.colorKey) }
    var isHighlighted by remember { mutableStateOf(initialTask?.isHighlighted ?: false) }
    var isPinned by remember { mutableStateOf(initialTask?.isPinned ?: false) }
    var recurrence by remember { mutableStateOf(RecurrenceType.NONE) }
    var newSubtask by remember { mutableStateOf("") }
    val subtasks = remember { mutableStateListOf<String>().apply { addAll(initialSubtasks) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialTask == null) strings.addTask else strings.editTask) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.title) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.description) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Date quick switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.date}: ${DateUtils.shortDate(LocalDate.ofEpochDay(epochDay), language)}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row {
                        TextButton(onClick = { epochDay -= 1 }) { Text("-1d") }
                        TextButton(onClick = { epochDay += 1 }) { Text("+1d") }
                        TextButton(onClick = { epochDay += 7 }) { Text("+1w") }
                    }
                }

                // Priority
                Text(strings.priority, style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        TaskPriority.LOW.level to strings.low,
                        TaskPriority.MEDIUM.level to strings.medium,
                        TaskPriority.HIGH.level to strings.high
                    ).forEach { (lvl, label) ->
                        FilterChip(
                            selected = priority == lvl,
                            onClick = { priority = lvl },
                            label = { Text(label) }
                        )
                    }
                }

                // Eisenhower Quadrant
                if (features.eisenhowerMatrix) {
                    Text(strings.quadrant, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            0 to strings.none,
                            1 to "Q1",
                            2 to "Q2",
                            3 to "Q3",
                            4 to "Q4"
                        ).forEach { (code, label) ->
                            FilterChip(
                                selected = quadrant == code,
                                onClick = { quadrant = code },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                // Colors
                if (features.taskColors) {
                    Text(strings.taskColor, style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (colorKey == null) 2.dp else 1.dp,
                                    color = if (colorKey == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { colorKey = null },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = strings.removeColor, modifier = Modifier.size(14.dp))
                        }
                        TaskPalette.keys.forEach { key ->
                            val swatch = TaskPalette.swatchFor(key)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (colorKey == key) 3.dp else 1.dp,
                                        color = if (colorKey == key) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { colorKey = key }
                            )
                        }
                    }
                }

                // Highlight
                if (features.taskHighlight) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.highlight)
                        Switch(checked = isHighlighted, onCheckedChange = { isHighlighted = it })
                    }
                }

                // Pin
                if (features.pinTasks) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.pin)
                        Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                    }
                }

                // Recurrence (for new tasks)
                if (features.recurringTasks && initialTask == null) {
                    Text(strings.recurrence, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            RecurrenceType.NONE to strings.none,
                            RecurrenceType.DAILY to strings.daily,
                            RecurrenceType.WEEKLY to strings.weekly
                        ).forEach { (type, label) ->
                            FilterChip(
                                selected = recurrence == type,
                                onClick = { recurrence = type },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                // Subtasks
                Text(strings.subtasks, style = MaterialTheme.typography.labelLarge)
                subtasks.forEachIndexed { idx, sub ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("• $sub", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        IconButton(onClick = { subtasks.removeAt(idx) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newSubtask,
                        onValueChange = { newSubtask = it },
                        placeholder = { Text(strings.addSubtask) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (newSubtask.isNotBlank()) {
                            subtasks.add(newSubtask.trim())
                            newSubtask = ""
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = strings.addSubtask)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) return@Button
                    val entity = (initialTask ?: TaskEntity(title = "", dateEpochDay = epochDay)).copy(
                        title = title.trim(),
                        description = description.trim(),
                        dateEpochDay = epochDay,
                        priority = priority,
                        quadrant = quadrant,
                        colorKey = colorKey,
                        isHighlighted = isHighlighted,
                        isPinned = isPinned
                    )
                    onSave(entity, subtasks.toList(), recurrence)
                }
            ) {
                Text(strings.save)
            }
        }
    )
}
