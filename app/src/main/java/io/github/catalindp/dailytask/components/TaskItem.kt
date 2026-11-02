package io.github.catalindp.dailytask.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.ui.theme.DailyTaskManagerTheme
import io.github.catalindp.dailytask.utils.formatShort
import java.time.LocalTime

@Composable
fun TaskItem(
    task: Task,
    isCompleted: Boolean,
    onTaskChecked: (Task, Boolean) -> Unit = { _, _ -> },
    onTap: (Task) -> Unit,
    isToday: Boolean
) {
    val checkboxLabel = stringResource(R.string.task_mark_done, task.name)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            // Grows with large fonts instead of clipping the text
            .heightIn(min = 64.dp)
            .clickable(onClickLabel = stringResource(R.string.task_edit_action), onClick = { onTap(task) }),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSecondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = { onTaskChecked(task, it) },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    // Without a label TalkBack only says "checkbox"
                    .semantics { contentDescription = checkboxLabel },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.outline,
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary
                ),
                enabled = isToday
            )
            Column(modifier = Modifier.padding(end = 12.dp)) {
                Text(
                    text = task.name,
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = stringResource(
                        R.string.task_time_range,
                        task.startingTime.formatShort(),
                        task.endingTime.formatShort()
                    ),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Large font", showBackground = true, fontScale = 2f)
@Composable
private fun TaskItemPreview() {
    val task = Task(1, "Read before bed", LocalTime.of(22, 0), LocalTime.of(22, 30), Day.entries)
    DailyTaskManagerTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
            TaskItem(task, isCompleted = false, onTap = {}, isToday = true)
            TaskItem(task, isCompleted = true, onTap = {}, isToday = true)
        }
    }
}
