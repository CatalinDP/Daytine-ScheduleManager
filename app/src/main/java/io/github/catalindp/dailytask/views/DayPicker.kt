package io.github.catalindp.dailytask.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.ui.labelRes

@Composable
fun DayPicker(
    selectedDays: Set<Day>,
    onSelectedDaysChange: (Day) -> Unit,
) {
    val resources = LocalResources.current
    var showDayPickerOptions by rememberSaveable { mutableStateOf(false) }
    Column(
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = { showDayPickerOptions = !showDayPickerOptions },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(text = stringResource(R.string.create_task_repetition_days))
        }
        AnimatedVisibility(
            visible = showDayPickerOptions,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                for (day in Day.entries) {
                    DayChip(day, isSelected = day in selectedDays, onSelectChange = onSelectedDaysChange)
                }
            }
        }
        if (selectedDays.isNotEmpty()) {
            val selectedDayLabels = selectedDays
                .sortedBy { it.ordinal }
                .joinToString(", ") { resources.getString(it.labelRes()) }
            Text(
                text = selectedDayLabels,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

/** Theme colours, a check mark besides the colour, and "selected" exposed to accessibility services. */
@Composable
private fun DayChip(
    day: Day,
    isSelected: Boolean,
    onSelectChange: (Day) -> Unit,
) {
    FilterChip(
        selected = isSelected,
        onClick = { onSelectChange(day) },
        label = { Text(stringResource(day.labelRes())) },
        leadingIcon = if (isSelected) {
            { Icon(Icons.Filled.Check, contentDescription = null) }
        } else null,
        modifier = Modifier.fillMaxWidth()
    )
}
