package io.github.catalindp.daytine.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.catalindp.daytine.R
import io.github.catalindp.daytine.components.TimeInputComponent
import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.notifications.rememberNotificationPermissionRequester
import io.github.catalindp.daytine.ui.messageRes
import io.github.catalindp.daytine.uistate.CreateTaskValidationError
import io.github.catalindp.daytine.utils.rememberIs24Hour
import io.github.catalindp.daytine.viewmodel.CreateTaskViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskBottomSheet(
    taskId: Long?,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
    onDelete: ((Task) -> Unit)? = null,
    viewModel: CreateTaskViewModel = koinViewModel()
) {
    LaunchedEffect(taskId) { viewModel.open(taskId) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val errorSnackbar = remember { SnackbarHostState() }
    var error by rememberSaveable { mutableStateOf<CreateTaskValidationError?>(null) }
    val is24Hour = rememberIs24Hour()

    ErrorSnackbarEffect(viewModel.errors.messages, errorSnackbar)

    if (taskId != null && state.taskId != taskId) return
    val startTimeState = key(state.taskId) {
        rememberTimePickerState(state.taskStartTime.hour, state.taskStartTime.minute, is24Hour = is24Hour)
    }
    val endTimeState = key(state.taskId) {
        rememberTimePickerState(state.taskEndTime.hour, state.taskEndTime.minute, is24Hour = is24Hour)
    }

    val closeSheet: (onFinished: () -> Unit) -> Unit = { onFinished ->
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                onFinished()
            }
        }
    }

    val requestNotificationPermission = rememberNotificationPermissionRequester { _ ->
        viewModel.onEndTimeChange(LocalTime.of(endTimeState.hour, endTimeState.minute))
        viewModel.onStartTimeChange(LocalTime.of(startTimeState.hour, startTimeState.minute))
        error = null
        viewModel.save(onSaved = onSaved, onError = { error = it })
    }

    ModalBottomSheet(
        onDismissRequest = {
            closeSheet {
                viewModel.close()
                onDismiss()
            }
        },
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier.imePadding()
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                text = stringResource(if (taskId == null) R.string.create_task_title else R.string.edit_task_title),
                style = MaterialTheme.typography.titleLarge
            )
            Column {
                Text(
                    text = stringResource(R.string.create_task_name_title),
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
                val nameError = error == CreateTaskValidationError.NAME_EMPTY
                OutlinedTextField(
                    value = state.taskName,
                    onValueChange = viewModel::onNameChange,
                    label = { Text(stringResource(R.string.create_task_name_label)) },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text(stringResource(R.string.create_task_error_name_empty)) }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        errorTextColor = MaterialTheme.colorScheme.error
                    ),
                    maxLines = 1
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TimeInputComponent(
                    startTimeState = startTimeState,
                    endTimeState = endTimeState,
                    startText = stringResource(R.string.create_task_start_time),
                    endText = stringResource(R.string.create_task_end_time),
                    showEndTime = true
                )
            }
            Column {
                Text(stringResource(R.string.create_task_repetition_days))
                DayPicker(
                    selectedDays = state.taskRepetitionDays,
                    onSelectedDaysChange = viewModel::onDayToggled
                )
            }
            error?.takeIf { it != CreateTaskValidationError.NAME_EMPTY }?.let {
                Text(
                    text = stringResource(it.messageRes()),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Button(
                onClick = { requestNotificationPermission() },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(
                        if (taskId == null) R.string.create_task_create_button else R.string.create_task_edit_button
                    )
                )
            }
            if (taskId != null && onDelete != null) {
                TextButton(
                    onClick = {
                        val task = state.toTask()
                        closeSheet {
                            viewModel.close()
                            onDelete(task)
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.task_delete_description))
                }
            }
            SnackbarHost(hostState = errorSnackbar)
        }
    }
}
