package io.github.catalindp.dailytask.uistate

import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.Task
import java.time.LocalTime

data class CreateTaskUiState(
    val taskId: Long = 0,
    val taskName: String = "",
    val taskStartTime: LocalTime = LocalTime.of(8, 0),
    val taskEndTime: LocalTime = LocalTime.of(10, 0),
    val taskRepetitionDays: Set<Day> = emptySet(),
    /** True while a save is running, so a second tap can't insert the task twice. */
    val isSaving: Boolean = false,
) {
    /** First reason the task can't be saved, or null when it is valid. */
    val validationError: CreateTaskValidationError?
        get() = when {
            taskName.isBlank() -> CreateTaskValidationError.NAME_EMPTY
            taskRepetitionDays.isEmpty() -> CreateTaskValidationError.NO_DAYS
            // Tasks crossing midnight are not supported: notifications only live within one day
            !taskStartTime.isBefore(taskEndTime) -> CreateTaskValidationError.END_NOT_AFTER_START
            else -> null
        }

    val canSave: Boolean get() = validationError == null

    /** The edited fields applied to [base]; without a base, a task with [taskId] (0 = not saved yet). */
    fun toTask(base: Task? = null): Task {
        val days = taskRepetitionDays.sortedBy { it.ordinal }
        return base?.copy(
            name = taskName.trim(),
            startingTime = taskStartTime,
            endingTime = taskEndTime,
            repetitionDays = days,
        ) ?: Task(
            id = taskId,
            name = taskName.trim(),
            startingTime = taskStartTime,
            endingTime = taskEndTime,
            repetitionDays = days,
        )
    }
}

enum class CreateTaskValidationError {
    NAME_EMPTY,
    NO_DAYS,
    END_NOT_AFTER_START
}
