package io.github.catalindp.daytine.viewmodel

import androidx.lifecycle.ViewModel
import io.github.catalindp.daytine.model.User
import io.github.catalindp.daytine.repository.UserRepository
import io.github.catalindp.daytine.uistate.UserInfoUiState
import io.github.catalindp.daytine.uistate.UserInfoValidationError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalTime

class UserViewModel(private val repository: UserRepository): ViewModel() {
    val errors = UiErrors()

    private val _uiState = MutableStateFlow(UserInfoUiState())
    val uiState: StateFlow<UserInfoUiState> = _uiState.asStateFlow()

    private var saving = false

    fun onNameChange(name: String) = _uiState.update { it.copy(name = name) }
    fun onStartingHourChange(startingHour: LocalTime) = _uiState.update { it.copy(startingHour = startingHour) }

    fun onSaveUserInfo(
        onSave: () -> Unit,
        onError: (UserInfoValidationError) -> Unit
    ) {
        val state = _uiState.value
        if (saving) return
        if (!state.canSave) {
            onError(UserInfoValidationError.NAME_EMPTY)
            return
        }
        saving = true
        launchCatching(errors) {
            try {
                repository.upsertUser(User(name = state.name.trim(), startingTime = state.startingHour))
                _uiState.value = UserInfoUiState()
                onSave()
            } finally {
                saving = false
            }
        }
    }
}
