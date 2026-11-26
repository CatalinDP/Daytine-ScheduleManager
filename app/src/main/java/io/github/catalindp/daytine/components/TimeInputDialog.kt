package io.github.catalindp.daytine.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeInputDialog(
    title: String,
    startState: TimePickerState,
    startText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    endState: TimePickerState? = null,
    endText: String = "",
    errorText: String? = null,
) {
    AppDialog(
        title = title,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
        confirmEnabled = errorText == null
    ) {
        TimeInputComponent(
            showEndTime = endState != null,
            startTimeState = startState,
            endTimeState = endState,
            startText = startText,
            endText = endText
        )
        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
