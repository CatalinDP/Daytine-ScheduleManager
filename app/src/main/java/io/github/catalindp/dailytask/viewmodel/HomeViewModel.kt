package io.github.catalindp.dailytask.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.catalindp.dailytask.model.ErrorReason
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TempUnit
import io.github.catalindp.dailytask.model.WeatherState
import io.github.catalindp.dailytask.repository.LocationRepository
import io.github.catalindp.dailytask.repository.SettingsRepository
import io.github.catalindp.dailytask.repository.TaskRepository
import io.github.catalindp.dailytask.repository.TaskStatsUseCase
import io.github.catalindp.dailytask.repository.UserRepository
import io.github.catalindp.dailytask.repository.WeatherRepository
import io.github.catalindp.dailytask.uistate.HomeUiState
import io.github.catalindp.dailytask.utils.TimeProvider
import io.github.catalindp.dailytask.utils.toDay
import io.github.catalindp.dailytask.utils.today
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.WeekFields
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val taskRepository: TaskRepository,
    private val stats: TaskStatsUseCase,
    userRepository: UserRepository,
    private val settingsRepository: SettingsRepository,
    private val weatherRepository: WeatherRepository,
    private val locationRepository: LocationRepository,
    private val time: TimeProvider,
) : ViewModel() {
    val errors = UiErrors()

    private val now = time.ticks.shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)
    // Everything below is re-evaluated when the date changes, so Home stays correct past midnight
    private val today = now.map { it.toLocalDate() }.distinctUntilChanged()

    private val weather = MutableStateFlow<WeatherState>(WeatherState.Loading)
    private var weatherJob: Job? = null
    private var weatherLoadedAt: LocalDateTime? = null

    private data class TodayPart(val tasks: List<Task>, val next: List<Task>, val completed: Set<Long>)
    private data class PrefsPart(
        val userName: String,
        val showWeather: Boolean,
        val unit: TempUnit,
        val dismissedHints: Set<String>,
    )

    private val todayPart = combine(
        taskRepository.getAllTasks(),
        today.flatMapLatest { stats.completedIds(it) },
        now,
    ) { tasks, completed, now ->
        val day = now.toLocalDate().toDay()
        val todays = tasks.filter { day in it.repetitionDays }.sortedBy { it.startingTime }
        val next = todays
            .filter { it.id !in completed && it.endingTime >= now.toLocalTime() }
            .take(3)
        TodayPart(todays, next, completed)
    }

    private val statsPart = today.flatMapLatest { date ->
        combine(stats.week(date, firstDayOfWeek()), stats.streak(date)) { week, streak -> week to streak }
    }

    private val prefsPart = combine(
        userRepository.user.map { it?.name.orEmpty() },
        settingsRepository.showWeather,
        settingsRepository.unit,
        settingsRepository.dismissedHints,
    ) { name, showWeather, unit, hints -> PrefsPart(name, showWeather, unit, hints) }

    val uiState: StateFlow<HomeUiState> = combine(
        today, todayPart, statsPart, prefsPart, weather
    ) { date, todayData, (week, streak), prefs, weather ->
        HomeUiState(
            today = date,
            userName = prefs.userName,
            todayTasks = todayData.tasks,
            nextTasks = todayData.next,
            completedIds = todayData.completed,
            week = week,
            streak = streak,
            showWeather = prefs.showWeather,
            tempUnit = prefs.unit,
            weather = weather,
            dismissedHints = prefs.dismissedHints,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(today = time.today()))

    fun onTaskChecked(task: Task, checked: Boolean) {
        // Same date the screen shows, not a fresh now(): they could differ right after midnight
        val date = uiState.value.today
        launchCatching(errors) { taskRepository.setCompleted(task.id, date, checked) }
    }

    fun dismissHint(id: String) {
        launchCatching(errors) { settingsRepository.dismissHint(id) }
    }

    /**
     * Loads the weather unless it is loading or was loaded recently; Home calls this on every
     * resume, so the forecast refreshes when the user comes back after a while.
     */
    fun loadWeather() {
        if (weatherJob?.isActive == true) return
        val loadedAt = weatherLoadedAt
        val fresh = loadedAt != null && Duration.between(loadedAt, time.now()) < WEATHER_MAX_AGE
        if (weather.value is WeatherState.Success && fresh) return

        weatherJob = viewModelScope.launch {
            // Keep showing the old forecast while refreshing instead of flashing the skeleton
            if (weather.value !is WeatherState.Success) weather.value = WeatherState.Loading
            val location = locationRepository.currentLocation()
            if (location == null) {
                // The permission was already checked by the UI: null means no fix is available
                weather.value = WeatherState.Error(ErrorReason.LOCATION_UNAVAILABLE)
                return@launch
            }
            weatherRepository.get(location.latitude, location.longitude)
                .onSuccess {
                    weather.value = WeatherState.Success(it)
                    weatherLoadedAt = time.now()
                }
                .onFailure { e ->
                    val reason = (e as? WeatherRepository.WeatherException)?.reason ?: ErrorReason.NETWORK
                    weather.value = WeatherState.Error(reason)
                }
        }
    }

    fun onLocationDenied() {
        weather.value = WeatherState.Error(ErrorReason.LOCATION_DENIED)
    }

    private fun firstDayOfWeek() = WeekFields.of(Locale.getDefault()).firstDayOfWeek

    private companion object {
        val WEATHER_MAX_AGE: Duration = Duration.ofMinutes(30)
    }
}
