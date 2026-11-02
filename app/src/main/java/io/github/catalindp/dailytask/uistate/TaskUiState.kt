package io.github.catalindp.dailytask.uistate

import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.utils.toDay
import java.time.LocalDate

data class TaskUiState(
    val today: LocalDate,
    val selectedDay: Day,
    val userName: String = "",
    /** Tasks of [selectedDay], minus those waiting for the undo snackbar to expire. */
    val tasks: List<Task> = emptyList(),
    /** Tasks completed today; completion can only be changed for today. */
    val completedIds: Set<Long> = emptySet(),
    val dismissedHints: Set<String>? = null,
) {
    val isTodaySelected: Boolean get() = selectedDay == today.toDay()
}
