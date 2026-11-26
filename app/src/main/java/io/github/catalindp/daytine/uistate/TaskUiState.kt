package io.github.catalindp.daytine.uistate

import io.github.catalindp.daytine.model.Day
import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.utils.toDay
import java.time.LocalDate

data class TaskUiState(
    val today: LocalDate,
    val selectedDay: Day,
    val userName: String = "",
    val tasks: List<Task> = emptyList(),
    val completedIds: Set<Long> = emptySet(),
    val dismissedHints: Set<String>? = null,
) {
    val isTodaySelected: Boolean get() = selectedDay == today.toDay()
}
