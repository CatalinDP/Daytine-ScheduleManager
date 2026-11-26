package io.github.catalindp.daytine.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.catalindp.daytine.navigation.StartDestination
import io.github.catalindp.daytine.notifications.ReminderRescheduler
import io.github.catalindp.daytine.repository.SettingsRepository
import io.github.catalindp.daytine.repository.UserRepository
import io.github.catalindp.daytine.uistate.MainUiState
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
        // Alarms are lost after a force-stop or backup restore, so re-arm them here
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
