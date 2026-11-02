package io.github.catalindp.dailytask.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.catalindp.dailytask.navigation.StartDestination
import io.github.catalindp.dailytask.notifications.ReminderRescheduler
import io.github.catalindp.dailytask.repository.SettingsRepository
import io.github.catalindp.dailytask.repository.UserRepository
import io.github.catalindp.dailytask.uistate.MainUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

class MainViewModel(
    userRepository: UserRepository,
    settingsRepository: SettingsRepository,
    rescheduler: ReminderRescheduler,
): ViewModel() {
    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.theme,
        userRepository.user
    ) { theme, user ->
        MainUiState.Ready(
            theme,
            if (user == null) StartDestination.Onboarding else StartDestination.Home
            )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MainUiState.Loading)

    init {
        // Alarms vanish without any broadcast after a force-stop, a backup restore or a revoked
        // exact-alarm permission; opening the app re-arms them. Idempotent: alarms are replaced.
        viewModelScope.launch {
            try {
                rescheduler.rescheduleAll()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Startup reschedule failed")
            }
        }
    }
}
