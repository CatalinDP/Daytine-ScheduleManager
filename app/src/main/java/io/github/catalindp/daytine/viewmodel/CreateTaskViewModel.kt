package io.github.catalindp.daytine.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import io.github.catalindp.daytine.R
import io.github.catalindp.daytine.model.Day
import io.github.catalindp.daytine.repository.TaskReminderUseCase
import io.github.catalindp.daytine.repository.TaskRepository
import io.github.catalindp.daytine.uistate.CreateTaskUiState
import io.github.catalindp.daytine.uistate.CreateTaskValidationError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalTime

class CreateTaskViewModel(
    private val repository: TaskRepository,
    private val reminders: TaskReminderUseCase,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    val errors = UiErrors()

    private val _uiState = MutableStateFlow(restore())
    val uiState: StateFlow<CreateTaskUiState> = _uiState.asStateFlow()

    fun open(taskId: Long?) {
        val key = taskId ?: NEW_TASK
        if (savedState.get<Long>(KEY_OPEN_FOR) == key) return
        savedState[KEY_OPEN_FOR] = key
        if (taskId == null) {
            setState { CreateTaskUiState() }
            return
        }
        launchCatching(errors) {
            val task = repository.getTaskById(taskId) ?: return@launchCatching
            setState {
                CreateTaskUiState(
                    taskId = task.id,
                    taskName = task.name,
                    taskStartTime = task.startingTime,
                    taskEndTime = task.endingTime,
                    taskRepetitionDays = task.repetitionDays.toSet(),
                )
            }
        }
    }

    fun close() {
        savedState.remove<Long>(KEY_OPEN_FOR)
        setState { CreateTaskUiState() }
    }

    fun onNameChange(taskName: String) = setState { it.copy(taskName = taskName) }

    fun onDayToggled(day: Day) = setState {
        val days = if (day in it.taskRepetitionDays) it.taskRepetitionDays - day else it.taskRepetitionDays + day
        it.copy(taskRepetitionDays = days)
    }

    fun onStartTimeChange(startTime: LocalTime) = setState { it.copy(taskStartTime = startTime) }
    fun onEndTimeChange(endTime: LocalTime) = setState { it.copy(taskEndTime = endTime) }

    fun save(onSaved: () -> Unit, onError: (CreateTaskValidationError) -> Unit) {
        val state = _uiState.value
        if (state.isSaving) return
        state.validationError?.let { onError(it); return }
        _uiState.update { it.copy(isSaving = true) }

        launchCatching(errors, R.string.error_save_task) {
            try {
                if (state.taskId == 0L) {
                    reminders.insertTask(state.toTask())
                } else {
                    repository.getTaskById(state.taskId)?.let { reminders.updateTask(state.toTask(it)) }
                }
                close()
                onSaved()
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun setState(transform: (CreateTaskUiState) -> CreateTaskUiState) {
        _uiState.update(transform)
        persist(_uiState.value)
    }

    private fun persist(state: CreateTaskUiState) {
        savedState[KEY_ID] = state.taskId
        savedState[KEY_NAME] = state.taskName
        savedState[KEY_START] = state.taskStartTime.toSecondOfDay()
        savedState[KEY_END] = state.taskEndTime.toSecondOfDay()
        savedState[KEY_DAYS] = ArrayList(state.taskRepetitionDays.map { it.name })
    }

    private fun restore(): CreateTaskUiState {
        val default = CreateTaskUiState()
        return CreateTaskUiState(
            taskId = savedState[KEY_ID] ?: default.taskId,
            taskName = savedState[KEY_NAME] ?: default.taskName,
            taskStartTime = savedState.get<Int>(KEY_START)?.let { LocalTime.ofSecondOfDay(it.toLong()) }
                ?: default.taskStartTime,
            taskEndTime = savedState.get<Int>(KEY_END)?.let { LocalTime.ofSecondOfDay(it.toLong()) }
                ?: default.taskEndTime,
            taskRepetitionDays = savedState.get<ArrayList<String>>(KEY_DAYS)
                ?.mapNotNull { name -> Day.entries.firstOrNull { it.name == name } }
                ?.toSet()
                ?: default.taskRepetitionDays,
        )
    }

    private companion object {
        const val NEW_TASK = -1L
        const val KEY_OPEN_FOR = "openFor"
        const val KEY_ID = "taskId"
        const val KEY_NAME = "taskName"
        const val KEY_START = "startSecond"
        const val KEY_END = "endSecond"
        const val KEY_DAYS = "days"
    }
}
