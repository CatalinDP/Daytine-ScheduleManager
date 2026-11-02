package io.github.catalindp.dailytask.uistate

import io.github.catalindp.dailytask.model.ThemeMode
import io.github.catalindp.dailytask.navigation.StartDestination

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Ready(val theme: ThemeMode, val start: StartDestination) : MainUiState
}