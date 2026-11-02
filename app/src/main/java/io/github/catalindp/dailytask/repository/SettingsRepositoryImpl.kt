package io.github.catalindp.dailytask.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.catalindp.dailytask.model.StandUpConfig
import io.github.catalindp.dailytask.model.StandUpInterval
import io.github.catalindp.dailytask.model.TempUnit
import io.github.catalindp.dailytask.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.io.IOException
import java.time.LocalTime

/** App-wide settings file. A corrupt file is replaced by defaults instead of failing every read and write. */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    corruptionHandler = ReplaceFileCorruptionHandler { e ->
        Timber.e(e, "Settings file corrupt, resetting to defaults")
        emptyPreferences()
    }
)

class SettingsRepositoryImpl(private val dataStore: DataStore<Preferences>): SettingsRepository {
    private object Keys{
        val THEME = stringPreferencesKey("theme")
        val UNIT = stringPreferencesKey("unit")
        val WEATHER = booleanPreferencesKey("showWeather")
        val STAND_INTERVAL = stringPreferencesKey("stand_up_interval")
        val STAND_START = intPreferencesKey("stand_up_start")
        val STAND_END = intPreferencesKey("stand_up_end")
        val DISMISSED_HINTS = stringSetPreferencesKey("dismissed_hints")
    }

    // A read failure falls back to defaults instead of crashing every collector (splash included)
    private val prefs: Flow<Preferences> = dataStore.data.catch { e ->
        if (e is IOException) {
            Timber.e(e, "Reading settings failed, using defaults")
            emit(emptyPreferences())
        } else {
            throw e
        }
    }

    override val dismissedHints: Flow<Set<String>> = prefs.map { prefs ->
        prefs[Keys.DISMISSED_HINTS] ?: emptySet()
    }

    override val theme: Flow<ThemeMode> = prefs.map { prefs ->
        prefs[Keys.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
    }
    override val unit: Flow<TempUnit> = prefs.map { prefs ->
        prefs[Keys.UNIT]?.let { runCatching { TempUnit.valueOf(it) }.getOrNull() } ?: TempUnit.CELSIUS
    }
    override val showWeather: Flow<Boolean> = prefs.map { prefs ->
        prefs[Keys.WEATHER] ?: false
    }

    override suspend fun setTheme(value: ThemeMode) {
        dataStore.edit { it[Keys.THEME] = value.name }
    }

    override suspend fun setUnit(value: TempUnit) {
        dataStore.edit { it[Keys.UNIT] = value.name }
    }

    override val standUpConfig: Flow<StandUpConfig> = prefs.map { prefs ->
        val default = StandUpConfig()
        StandUpConfig(
            interval = prefs[Keys.STAND_INTERVAL]
                ?.let { runCatching { StandUpInterval.valueOf(it) }.getOrNull() }
                ?: default.interval,
            start = prefs[Keys.STAND_START]?.toLocalTime() ?: default.start,
            end = prefs[Keys.STAND_END]?.toLocalTime() ?: default.end
        )
    }

    override suspend fun setStandUpConfig(config: StandUpConfig) {
        dataStore.edit {
            it[Keys.STAND_INTERVAL] = config.interval.name
            it[Keys.STAND_START] = config.start.hour * 60 + config.start.minute
            it[Keys.STAND_END] = config.end.hour * 60 + config.end.minute
        }
    }

    override suspend fun dismissHint(id: String) {
        dataStore.edit { it[Keys.DISMISSED_HINTS] = (it[Keys.DISMISSED_HINTS] ?: emptySet()) + id }
    }

    override suspend fun resetHints() {
        dataStore.edit { it[Keys.DISMISSED_HINTS] = emptySet()}
    }

    override suspend fun showWeatherOnHome(value: Boolean) {
       dataStore.edit { it[Keys.WEATHER] = value }
    }
}

/** Minutes since midnight; out-of-range values (corrupt or hand-edited data) are clamped, not thrown. */
private fun Int.toLocalTime(): LocalTime = coerceIn(0, 24 * 60 - 1).let { LocalTime.of(it / 60, it % 60) }
