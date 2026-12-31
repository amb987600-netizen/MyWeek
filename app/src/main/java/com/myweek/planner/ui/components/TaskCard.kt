package com.myweek.planner.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myweek.planner.data.model.AppThemeMode
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.model.TaskPriority
import com.myweek.planner.data.preferences.FeatureToggles
import com.myweek.planner.ui.theme.AppStrings
import com.myweek.planner.ui.theme.TaskPalette
import com.myweek.planner.util.DateUtils

@Composable
fun TaskItemRow(
    task: TaskEntity,
    strings: AppStrings,
    themeMode: AppThemeMode,
    features: FeatureToggles,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTogglePin: () -> Unit,
    onPostpone: (Long) -> Unit,
    onMoveToQuadrant: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    var menuExpanded by remember { mutableStateOf(false) }

    val baseBg = if (features.taskColors) TaskPalette.colorFor(task.colorKey, isDark) else null
    val bgColor = baseBg ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    val highlightBorder = if (features.taskHighlight && task.isHighlighted) {
        TaskPalette.highlightColor(isDark)
    } else {
        Color.Transparent
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(
                width = if (features.taskHighlight && task.isHighlighted) 2.dp else 0.dp,
                color = highlightBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onEdit() }
            .padding(horizontal = if (compact) 4.dp else 8.dp, vertical = if (compact) 2.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggleComplete() },
            modifier = Modifier.size(if (compact) 28.dp else 36.dp)
        )
        Spacer(modifier = Modifier.width(if (compact) 4.dp else 6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (features.pinTasks && task.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    text = task.title,
                    style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = if (compact) 2 else 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!compact && (task.description.isNotBlank() || task.timeMinutes != null || task.priority == TaskPriority.HIGH.level)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val timeStr = DateUtils.formatTimeMinutes(task.timeMinutes)
                    if (timeStr != null) {
                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (task.priority == TaskPriority.HIGH.level) {
                        Text(
                            text = "• ${strings.high}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(if (compact) 24.dp else 32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 16.dp else 18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                    text = { Text(strings.editTask) },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    }
                )
                if (features.pinTasks) {
                    DropdownMenuItem(
                        text = { Text(if (task.isPinned) strings.unpin else strings.pin) },
                        onClick = {
                            menuExpanded = false
                            onTogglePin()
                        }
                    )
                }
                if (features.quickPostpone) {
                    DropdownMenuItem(
                        text = { Text("${strings.postpone}: ${strings.tomorrow}") },
                        onClick = {
                            menuExpanded = false
                            onPostpone(1L)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("${strings.postpone}: ${strings.afterTwoDays}") },
                        onClick = {
                            menuExpanded = false
                            onPostpone(2L)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("${strings.postpone}: ${strings.nextWeek}") },
                        onClick = {
                            menuExpanded = false
                            onPostpone(7L)
                        }
                    )
                }
                if (features.eisenhowerMatrix) {
                    DropdownMenuItem(
                        text = { Text("Q1: ${strings.q1Title}") },
                        onClick = {
                            menuExpanded = false
                            onMoveToQuadrant(1)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Q2: ${strings.q2Title}") },
                        onClick = {
                            menuExpanded = false
                            onMoveToQuadrant(2)
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text(strings.deleteTask, color = MaterialTheme.colorScheme.error) },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}
