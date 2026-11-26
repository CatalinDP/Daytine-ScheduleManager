package io.github.catalindp.daytine.views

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
import io.github.catalindp.daytine.R
import io.github.catalindp.daytine.components.AppTopBar
import io.github.catalindp.daytine.components.DaySelector
import io.github.catalindp.daytine.components.HintBox
import io.github.catalindp.daytine.components.SwipeToDeleteContainer
import io.github.catalindp.daytine.components.TaskItem
import io.github.catalindp.daytine.model.Hint
import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.model.firstPending
import io.github.catalindp.daytine.utils.canScheduleExactAlarms
import io.github.catalindp.daytine.utils.formatHeader
import io.github.catalindp.daytine.utils.openExactAlarmSettings
import io.github.catalindp.daytine.viewmodel.TaskViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

// Means "create a new task", real ids start at 1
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
    var sheetTaskId by rememberSaveable { mutableStateOf<Long?>(null) }

    ErrorSnackbarEffect(taskViewModel.errors.messages, snackbarHostState)

    // Only deleted when the undo snackbar goes away, finally covers leaving the screen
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

    var exactAlarmsOn by remember { mutableStateOf(context.canScheduleExactAlarms()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        exactAlarmsOn = context.canScheduleExactAlarms()
    }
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
