package io.github.catalindp.daytine.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.catalindp.daytine.model.ErrorReason
import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.model.TempUnit
import io.github.catalindp.daytine.model.WeatherState
import io.github.catalindp.daytine.repository.LocationRepository
import io.github.catalindp.daytine.repository.SettingsRepository
import io.github.catalindp.daytine.repository.TaskRepository
import io.github.catalindp.daytine.repository.TaskStatsUseCase
import io.github.catalindp.daytine.repository.UserRepository
import io.github.catalindp.daytine.repository.WeatherRepository
import io.github.catalindp.daytine.uistate.HomeUiState
import io.github.catalindp.daytine.utils.TimeProvider
import io.github.catalindp.daytine.utils.toDay
import io.github.catalindp.daytine.utils.today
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
        // Same date the screen shows, now() could differ right after midnight
        val date = uiState.value.today
        launchCatching(errors) { taskRepository.setCompleted(task.id, date, checked) }
    }

    fun dismissHint(id: String) {
        launchCatching(errors) { settingsRepository.dismissHint(id) }
    }

    fun loadWeather() {
        if (weatherJob?.isActive == true) return
        val loadedAt = weatherLoadedAt
        val fresh = loadedAt != null && Duration.between(loadedAt, time.now()) < WEATHER_MAX_AGE
        if (weather.value is WeatherState.Success && fresh) return

        weatherJob = viewModelScope.launch {
            if (weather.value !is WeatherState.Success) weather.value = WeatherState.Loading
            val location = locationRepository.currentLocation()
            if (location == null) {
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
