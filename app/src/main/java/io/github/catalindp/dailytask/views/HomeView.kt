package io.github.catalindp.dailytask.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.components.AppTopBar
import io.github.catalindp.dailytask.components.HintBox
import io.github.catalindp.dailytask.components.SuggestionBox
import io.github.catalindp.dailytask.components.TaskCompletionStat
import io.github.catalindp.dailytask.components.TaskItem
import io.github.catalindp.dailytask.components.WeatherComponent
import io.github.catalindp.dailytask.components.WeatherSkeleton
import io.github.catalindp.dailytask.components.WeeklyStatView
import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.ErrorReason
import io.github.catalindp.dailytask.model.Hint
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.WeatherState
import io.github.catalindp.dailytask.model.firstPending
import io.github.catalindp.dailytask.repository.DayProgress
import io.github.catalindp.dailytask.ui.actionRes
import io.github.catalindp.dailytask.ui.messageRes
import io.github.catalindp.dailytask.ui.theme.DailyTaskManagerTheme
import io.github.catalindp.dailytask.uistate.HomeUiState
import io.github.catalindp.dailytask.utils.formatHeader
import io.github.catalindp.dailytask.utils.hasLocationPermission
import io.github.catalindp.dailytask.utils.openAppSettings
import io.github.catalindp.dailytask.utils.openLocationSettings
import io.github.catalindp.dailytask.viewmodel.HomeViewModel
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeView(
    homeViewModel: HomeViewModel = koinViewModel(),
    onSeeMoreTasksTap: () -> Unit = {},
) {
    val context = LocalContext.current
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // Saved as an id so the edit sheet reopens after process death
    var sheetTaskId by rememberSaveable { mutableStateOf<Long?>(null) }

    ErrorSnackbarEffect(homeViewModel.errors.messages, snackbarHostState)

    // Location is requested from Settings when the weather is turned on, never from here.
    // Also runs on resume, so revoking or granting it in system settings is picked up and a
    // stale forecast is refreshed.
    fun refreshWeather() {
        if (!state.showWeather) return
        if (context.hasLocationPermission()) homeViewModel.loadWeather() else homeViewModel.onLocationDenied()
    }
    LaunchedEffect(state.showWeather) { refreshWeather() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refreshWeather() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = state.today.formatHeader(),
                label = stringResource(R.string.home_welcome, state.userName),
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        HomeContent(
            state = state,
            contentPadding = innerPadding,
            onTaskChecked = homeViewModel::onTaskChecked,
            onTaskTap = { sheetTaskId = it.id },
            onDismissHint = { homeViewModel.dismissHint(it.id) },
            onWeatherAction = { reason ->
                when (reason) {
                    ErrorReason.NETWORK, ErrorReason.SERVER -> homeViewModel.loadWeather()
                    ErrorReason.LOCATION_DENIED -> context.openAppSettings()
                    ErrorReason.LOCATION_UNAVAILABLE -> context.openLocationSettings()
                }
            },
            onSeeMoreTasksTap = onSeeMoreTasksTap,
        )
        sheetTaskId?.let { taskId ->
            CreateTaskBottomSheet(
                taskId = taskId,
                onDismiss = { sheetTaskId = null },
                onSaved = {
                    sheetTaskId = null
                    showNotificationsOffSnackbarIfNeeded(context, scope, snackbarHostState)
                },
            )
        }
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    contentPadding: PaddingValues,
    onTaskChecked: (Task, Boolean) -> Unit,
    onTaskTap: (Task) -> Unit,
    onDismissHint: (Hint) -> Unit,
    onWeatherAction: (ErrorReason) -> Unit,
    onSeeMoreTasksTap: () -> Unit,
) {
    // The task tip only makes sense when there is a task to interact with
    val pendingHint = Hint.home
        .filter { state.nextTasks.isNotEmpty() || it != Hint.HOME_TAP_TASK }
        .firstPending(state.dismissedHints)
    val streakText = if (state.streak > 0) {
        pluralStringResource(R.plurals.home_streak, state.streak, state.streak)
    } else {
        stringResource(R.string.home_streak_start)
    }

    Column(
        modifier = Modifier
            .padding(contentPadding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            // Applied after verticalScroll so it acts as content padding: the scroll
            // viewport stays full-size and card shadows aren't clipped at its edges.
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        pendingHint?.let { HintBox(it, onDismiss = onDismissHint) }
        TaskCompletionStat(tasks = state.todayTasks, completedIds = state.completedIds)
        if (state.week.isNotEmpty()) {
            WeeklyStatView(days = state.week, today = state.today)
        }
        SuggestionBox(
            streakText,
            icon = Icons.Outlined.LocalFireDepartment
        )
        if (state.showWeather) {
            when (val weather = state.weather) {
                WeatherState.Loading -> WeatherSkeleton()
                is WeatherState.Success -> WeatherComponent(weather = weather.data, state.tempUnit)
                is WeatherState.Error -> SuggestionBox(
                    title = stringResource(R.string.home_error, stringResource(weather.reason.messageRes())),
                    icon = Icons.Outlined.Error,
                    backColor = MaterialTheme.colorScheme.errorContainer,
                    titleColor = MaterialTheme.colorScheme.onErrorContainer,
                    actionLabel = stringResource(weather.reason.actionRes()),
                    onAction = { onWeatherAction(weather.reason) }
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.home_upcoming_tasks),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(onClick = onSeeMoreTasksTap) {
                Text(
                    text = stringResource(R.string.home_see_more),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        for (task in state.nextTasks) {
            TaskItem(
                task,
                onTaskChecked = onTaskChecked,
                isCompleted = task.id in state.completedIds,
                onTap = onTaskTap,
                isToday = true
            )
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeContentPreview() {
    val today = LocalDate.of(2026, 11, 4)
    val tasks = listOf(
        Task(1, "Meditate", LocalTime.of(7, 0), LocalTime.of(7, 15), Day.entries),
        Task(2, "Read", LocalTime.of(22, 0), LocalTime.of(22, 30), Day.entries),
    )
    DailyTaskManagerTheme {
        HomeContent(
            state = HomeUiState(
                today = today,
                userName = "Ana",
                todayTasks = tasks,
                nextTasks = tasks,
                completedIds = setOf(1),
                week = (0L..6L).map { DayProgress(today.minusDays(2).plusDays(it), if (it <= 2) it / 2f else null) },
                streak = 3,
                dismissedHints = Hint.entries.map { it.id }.toSet(),
            ),
            contentPadding = PaddingValues(),
            onTaskChecked = { _, _ -> },
            onTaskTap = {},
            onDismissHint = {},
            onWeatherAction = {},
            onSeeMoreTasksTap = {},
        )
    }
}
