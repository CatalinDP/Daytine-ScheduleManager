package io.github.catalindp.daytine.uistate

import io.github.catalindp.daytine.model.ThemeMode
import io.github.catalindp.daytine.navigation.StartDestination

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Ready(val theme: ThemeMode, val start: StartDestination) : MainUiState
}