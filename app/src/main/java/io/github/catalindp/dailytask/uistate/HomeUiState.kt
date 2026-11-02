package io.github.catalindp.dailytask.uistate

import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TempUnit
import io.github.catalindp.dailytask.model.WeatherState
import io.github.catalindp.dailytask.repository.DayProgress
import java.time.LocalDate

data class HomeUiState(
    val today: LocalDate,
    val userName: String = "",
    val todayTasks: List<Task> = emptyList(),
    /** Up to three of today's tasks that are neither finished in time nor completed. */
    val nextTasks: List<Task> = emptyList(),
    val completedIds: Set<Long> = emptySet(),
    val week: List<DayProgress> = emptyList(),
    val streak: Int = 0,
    val showWeather: Boolean = false,
    val tempUnit: TempUnit = TempUnit.CELSIUS,
    val weather: WeatherState = WeatherState.Loading,
    /** Null while loading, so no hint flashes before the dismissed ones are known. */
    val dismissedHints: Set<String>? = null,
)
