package io.github.catalindp.dailytask.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.components.AppTopBar
import io.github.catalindp.dailytask.components.DaySelector
import io.github.catalindp.dailytask.components.HintBox
import io.github.catalindp.dailytask.components.SwipeToDeleteContainer
import io.github.catalindp.dailytask.components.TaskItem
import io.github.catalindp.dailytask.model.Hint
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.firstPending
import io.github.catalindp.dailytask.utils.canScheduleExactAlarms
import io.github.catalindp.dailytask.utils.formatHeader
import io.github.catalindp.dailytask.utils.openExactAlarmSettings
import io.github.catalindp.dailytask.viewmodel.TaskViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

/** Marker for "create a new task" in [TaskView]'s saveable sheet state; real ids start at 1. */
private const val NEW_TASK_SHEET = 0L

@Composable
fun TaskView(
    taskViewModel: TaskViewModel = koinViewModel(),
) {
    val state by taskViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val taskDeletedMessage = stringResource(R.string.tasks_deleted)
    val undoLabel = stringResource(R.string.tasks_undo)
    // Which sheet is open, saved so it reopens after process death: null = closed
    var sheetTaskId by rememberSaveable { mutableStateOf<Long?>(null) }

    ErrorSnackbarEffect(taskViewModel.errors.messages, snackbarHostState)

    // The task leaves the list at once and is only deleted when the undo snackbar goes away;
    // finally also commits if the snackbar is cancelled by leaving the screen
    fun deleteWithUndo(task: Task) {
        taskViewModel.requestDelete(task)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            var undone = false
            try {
                val result = snackbarHostState.showSnackbar(
                    message = taskDeletedMessage,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short
                )
                undone = result == SnackbarResult.ActionPerformed
            } finally {
                if (undone) taskViewModel.undoDelete(task) else taskViewModel.commitDelete(task)
            }
        }
    }

    // Re-checked on resume so the hint disappears after granting the permission in system settings
    var exactAlarmsOn by remember { mutableStateOf(context.canScheduleExactAlarms()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        exactAlarmsOn = context.canScheduleExactAlarms()
    }
    // Swipe tip only makes sense once there is a task to swipe; the exact-alarm warning
    // only once there is a reminder that could arrive late
    val pendingHint = Hint.tasks
        .filter { state.tasks.isNotEmpty() || it != Hint.TASK_SWIPE_DELETE }
        .filter { it != Hint.TASK_EXACT_ALARMS || (!exactAlarmsOn && state.tasks.isNotEmpty()) }
        .firstPending(state.dismissedHints)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = state.today.formatHeader(),
                label = stringResource(R.string.home_welcome, state.userName),
                actions = {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = { sheetTaskId = NEW_TASK_SHEET })
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = stringResource(R.string.tasks_add),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        // The day switcher sits in the bottom slot, so the list is padded for it automatically
        bottomBar = {
            DaySelector(
                day = state.selectedDay,
                onNext = taskViewModel::getNextDay,
                onPrevious = taskViewModel::getPreviousDay,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp, start = 24.dp, end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            pendingHint?.let { hint ->
                item(key = "hint") {
                    HintBox(
                        hint,
                        onDismiss = { taskViewModel.dismissHint(it.id) },
                        onAction = { if (it == Hint.TASK_EXACT_ALARMS) context.openExactAlarmSettings() }
                    )
                }
            }
            if (state.tasks.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.tasks_empty),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                // A pending-delete task leaves the list, so on undo it comes back with a fresh swipe state
                items(state.tasks, key = { it.id }) { task ->
                    SwipeToDeleteContainer(
                        modifier = Modifier.animateItem(),
                        onDelete = { deleteWithUndo(task) }) {
                        TaskItem(
                            task = task,
                            onTaskChecked = taskViewModel::onTaskChecked,
                            isCompleted = task.id in state.completedIds,
                            onTap = { sheetTaskId = it.id },
                            isToday = state.isTodaySelected
                        )
                    }
                }
            }
        }
        sheetTaskId?.let { id ->
            CreateTaskBottomSheet(
                taskId = id.takeIf { it != NEW_TASK_SHEET },
                onDismiss = { sheetTaskId = null },
                onSaved = {
                    sheetTaskId = null
                    showNotificationsOffSnackbarIfNeeded(context, scope, snackbarHostState)
                },
                onDelete = { task ->
                    sheetTaskId = null
                    deleteWithUndo(task)
                },
            )
        }
    }
}
