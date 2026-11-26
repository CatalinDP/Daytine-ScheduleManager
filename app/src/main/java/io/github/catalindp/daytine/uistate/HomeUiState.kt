package io.github.catalindp.daytine.uistate

import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.model.TempUnit
import io.github.catalindp.daytine.model.WeatherState
import io.github.catalindp.daytine.repository.DayProgress
import java.time.LocalDate

data class HomeUiState(
    val today: LocalDate,
    val userName: String = "",
    val todayTasks: List<Task> = emptyList(),
    val nextTasks: List<Task> = emptyList(),
    val completedIds: Set<Long> = emptySet(),
    val week: List<DayProgress> = emptyList(),
    val streak: Int = 0,
    val showWeather: Boolean = false,
    val tempUnit: TempUnit = TempUnit.CELSIUS,
    val weather: WeatherState = WeatherState.Loading,
    val dismissedHints: Set<String>? = null,
)
