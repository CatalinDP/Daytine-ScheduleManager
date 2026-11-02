package io.github.catalindp.dailytask.repository

import io.github.catalindp.dailytask.model.StandUpConfig
import io.github.catalindp.dailytask.model.TempUnit
import io.github.catalindp.dailytask.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val theme: Flow<ThemeMode>
    val unit: Flow<TempUnit>
    val showWeather: Flow<Boolean>
    val standUpConfig: Flow<StandUpConfig>
    val dismissedHints: Flow<Set<String>>
    suspend fun setTheme(value: ThemeMode)
    suspend fun setUnit(value: TempUnit)
    suspend fun showWeatherOnHome(value: Boolean)
    suspend fun setStandUpConfig(config: StandUpConfig)

    suspend fun dismissHint(id: String)
    suspend fun resetHints()
}