package io.github.catalindp.dailytask.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.catalindp.dailytask.model.StandUpConfig
import io.github.catalindp.dailytask.model.StandUpInterval
import io.github.catalindp.dailytask.model.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalTime

class SettingsRepositoryImplTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun TestScope.dataStore() =
        PreferenceDataStoreFactory.create(scope = backgroundScope) { tmp.newFile("test.preferences_pb") }

    @Test
    fun showWeather_roundTrips() = runTest {
        val repo = SettingsRepositoryImpl(dataStore())

        repo.showWeatherOnHome(true)
        assertTrue(repo.showWeather.first())

        repo.showWeatherOnHome(false)
        assertFalse(repo.showWeather.first())
    }

    @Test
    fun theme_unknownStoredValue_fallsBackToSystem() = runTest {
        val store = dataStore()
        store.edit { it[stringPreferencesKey("theme")] = "NEON" }

        assertEquals(ThemeMode.SYSTEM, SettingsRepositoryImpl(store).theme.first())
    }

    @Test
    fun standUp_roundTrips() = runTest {
        val repo = SettingsRepositoryImpl(dataStore())
        val config = StandUpConfig(
            interval = StandUpInterval.entries.last(),
            start = LocalTime.of(9, 30),
            end = LocalTime.of(18, 15),
        )

        repo.setStandUpConfig(config)

        assertEquals(config, repo.standUpConfig.first())
    }

    @Test
    fun standUp_outOfRangeMinutes_areClampedInsteadOfCrashing() = runTest {
        val store = dataStore()
        store.edit {
            it[intPreferencesKey("stand_up_start")] = -5
            it[intPreferencesKey("stand_up_end")] = 5_000
        }

        val config = SettingsRepositoryImpl(store).standUpConfig.first()

        assertEquals(LocalTime.MIDNIGHT, config.start)
        assertEquals(LocalTime.of(23, 59), config.end)
    }

    @Test
    fun dismissedHints_accumulateAndReset() = runTest {
        val repo = SettingsRepositoryImpl(dataStore())

        repo.dismissHint("a")
        repo.dismissHint("b")
        assertEquals(setOf("a", "b"), repo.dismissedHints.first())

        repo.resetHints()
        assertTrue(repo.dismissedHints.first().isEmpty())
    }
}
