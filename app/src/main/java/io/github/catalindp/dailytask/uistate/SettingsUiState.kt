package io.github.catalindp.dailytask.uistate

import io.github.catalindp.dailytask.model.StandUpConfig
import io.github.catalindp.dailytask.model.TempUnit
import io.github.catalindp.dailytask.model.ThemeMode
import io.github.catalindp.dailytask.model.User

/** Everything Settings shows; only built once every source has loaded, so nothing flickers. */
data class SettingsUiState(
    val theme: ThemeMode,
    val unit: TempUnit,
    val showWeather: Boolean,
    val standUp: StandUpConfig,
    val user: User?,
)
