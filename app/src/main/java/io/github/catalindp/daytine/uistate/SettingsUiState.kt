package io.github.catalindp.daytine.uistate

import io.github.catalindp.daytine.model.StandUpConfig
import io.github.catalindp.daytine.model.TempUnit
import io.github.catalindp.daytine.model.ThemeMode
import io.github.catalindp.daytine.model.User

data class SettingsUiState(
    val theme: ThemeMode,
    val unit: TempUnit,
    val showWeather: Boolean,
    val standUp: StandUpConfig,
    val user: User?,
)
