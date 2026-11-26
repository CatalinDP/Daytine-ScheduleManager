package io.github.catalindp.daytine.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.catalindp.daytine.model.Day
import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.repository.SettingsRepository
import io.github.catalindp.daytine.repository.TaskReminderUseCase
import io.github.catalindp.daytine.repository.TaskRepository
import io.github.catalindp.daytine.repository.TaskStatsUseCase
import io.github.catalindp.daytine.repository.UserRepository
import io.github.catalindp.daytine.uistate.TaskUiState
import io.github.catalindp.daytine.utils.TimeProvider
import io.github.catalindp.daytine.utils.toDay
import io.github.catalindp.daytine.utils.today
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(
    private val repository: TaskRepository,
    private val reminders: TaskReminderUseCase,
    stats: TaskStatsUseCase,
    userRepository: UserRepository,
    private val settingsRepository: SettingsRepository,
    time: TimeProvider,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    val errors = UiErrors()

    private val pendingDeleteIds = MutableStateFlow<Set<Long>>(emptySet())
    private val today = time.ticks.map { it.toLocalDate() }.distinctUntilChanged()
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    private val selectedDay: StateFlow<String> =
        savedState.getStateFlow(KEY_SELECTED_DAY, time.today().toDay().name)

    private val dayTasks = combine(
        repository.getAllTasks(),
        pendingDeleteIds,
        selectedDay,
    ) { tasks, pending, dayName ->
        val day = Day.valueOf(dayName)
        tasks.filter { day in it.repetitionDays && it.id !in pending }.sortedBy { it.startingTime }
    }

    val uiState: StateFlow<TaskUiState> = combine(
        today,
        selectedDay,
        dayTasks,
        today.flatMapLatest { stats.completedIds(it) },
        combine(userRepository.user, settingsRepository.dismissedHints) { user, hints -> user to hints },
    ) { date, dayName, tasks, completed, (user, hints) ->
        TaskUiState(
            today = date,
            selectedDay = Day.valueOf(dayName),
            userName = user?.name.orEmpty(),
            tasks = tasks,
            completedIds = completed,
            dismissedHints = hints,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        TaskUiState(today = time.today(), selectedDay = Day.valueOf(selectedDay.value)),
    )

    fun getNextDay() = moveDay(+1)

    fun getPreviousDay() = moveDay(-1)

    private fun moveDay(offset: Int) {
        val current = Day.valueOf(selectedDay.value)
        savedState[KEY_SELECTED_DAY] = Day.entries[Math.floorMod(current.ordinal + offset, Day.entries.size)].name
    }

    fun requestDelete(task: Task) {
        pendingDeleteIds.update { it + task.id }
    }

    fun undoDelete(task: Task) {
        pendingDeleteIds.update { it - task.id }
    }

    fun commitDelete(task: Task) {
        if (task.id !in pendingDeleteIds.value) return
        launchCatching(errors) {
            try {
                reminders.deleteTask(task)
            } finally {
                pendingDeleteIds.update { it - task.id }
            }
        }
    }

    fun onTaskChecked(task: Task, checked: Boolean) {
        val date = uiState.value.today
        launchCatching(errors) { repository.setCompleted(task.id, date, checked) }
    }

    fun dismissHint(id: String) {
        launchCatching(errors) { settingsRepository.dismissHint(id) }
    }

    private companion object {
        const val KEY_SELECTED_DAY = "selectedDay"
    }
}
