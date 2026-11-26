package io.github.catalindp.daytine.uistate

import io.github.catalindp.daytine.model.Day
import io.github.catalindp.daytine.model.Task
import java.time.LocalTime

data class CreateTaskUiState(
    val taskId: Long = 0,
    val taskName: String = "",
    val taskStartTime: LocalTime = LocalTime.of(8, 0),
    val taskEndTime: LocalTime = LocalTime.of(10, 0),
    val taskRepetitionDays: Set<Day> = emptySet(),
    val isSaving: Boolean = false,
) {
    val validationError: CreateTaskValidationError?
        get() = when {
            taskName.isBlank() -> CreateTaskValidationError.NAME_EMPTY
            taskRepetitionDays.isEmpty() -> CreateTaskValidationError.NO_DAYS
            // Tasks crossing midnight aren't supported
            !taskStartTime.isBefore(taskEndTime) -> CreateTaskValidationError.END_NOT_AFTER_START
            else -> null
        }

    val canSave: Boolean get() = validationError == null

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
