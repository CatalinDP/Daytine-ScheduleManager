package io.github.catalindp.dailytask.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.catalindp.dailytask.model.StandUpConfig
import io.github.catalindp.dailytask.model.StandUpInterval
import io.github.catalindp.dailytask.model.TempUnit
import io.github.catalindp.dailytask.model.ThemeMode
import io.github.catalindp.dailytask.notifications.StandUpReminderScheduler
import io.github.catalindp.dailytask.repository.SettingsRepository
import io.github.catalindp.dailytask.repository.UserRepository
import io.github.catalindp.dailytask.uistate.SettingsUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import java.time.LocalTime

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val userRepository: UserRepository,
    private val standUpScheduler: StandUpReminderScheduler
): ViewModel() {
    val errors = UiErrors()

    /** Null until loaded, instead of placeholder values that would flicker into the real ones. */
    val uiState: StateFlow<SettingsUiState?> = combine(
        repository.theme,
        repository.unit,
        repository.showWeather,
        repository.standUpConfig,
        userRepository.user,
    ) { theme, unit, showWeather, standUp, user ->
        SettingsUiState(theme, unit, showWeather, standUp, user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setTheme(theme: ThemeMode) {
        launchCatching(errors) { repository.setTheme(theme) }
    }

    fun setUnit(unit: TempUnit) {
        launchCatching(errors) { repository.setUnit(unit) }
    }

    fun setShowWeather(value: Boolean) {
        launchCatching(errors) { repository.showWeatherOnHome(value) }
    }

    private fun updateStandUp(change: (StandUpConfig) -> StandUpConfig) {
        launchCatching(errors) {
            val updated = change(repository.standUpConfig.first())
            Timber.d("Saving stand-up config $updated")
            repository.setStandUpConfig(updated)
            standUpScheduler.reschedule(updated)
        }
    }
    fun setStandUpInterval(value: StandUpInterval) = updateStandUp { it.copy(interval = value) }
    fun setStandUpWindow(start: LocalTime, end: LocalTime) = updateStandUp { it.copy(start = start, end = end) }

    fun resetHints() {
        launchCatching(errors) { repository.resetHints() }
    }

    fun changeUserName(name: String) {
        launchCatching(errors) { userRepository.setUserName(name) }
    }

    fun changeStartingTime(time: LocalTime) {
        launchCatching(errors) { userRepository.setStartingTime(time) }
    }
}
