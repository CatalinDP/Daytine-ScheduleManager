package io.github.catalindp.daytine

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import androidx.core.content.getSystemService
import io.github.catalindp.daytine.debug.DebugSeeder
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.android.getKoin
import timber.log.Timber

class DayTineApplication : Application() {
    companion object {
        const val CHANNEL_ID = "task_alerts"
        const val CHANNEL_ONGOING_ID = "task_ongoing"
        const val CHANNEL_STAND_UP_ID = "stand_up_reminders"

        // Channels can't change once created, so each change needed a new ID
        private val LEGACY_STAND_UP_CHANNEL_IDS = listOf("stand_up", "stand_up_alerts")
    }

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        startKoin {
            androidContext(this@DayTineApplication)
            modules(appModule)
        }
        if (BuildConfig.DEBUG) {
            val handler = CoroutineExceptionHandler { _, e -> Timber.e(e, "Debug seeding failed") }
            CoroutineScope(Dispatchers.IO + handler).launch {
                DebugSeeder.seed(getKoin().get(), getKoin().get())
            }
        }
        createNotificationChannels()
    }
    private fun createNotificationChannels() {
        val manager = getSystemService<NotificationManager>()!!

        LEGACY_STAND_UP_CHANNEL_IDS.forEach(manager::deleteNotificationChannel)
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.channel_alerts_name),
                    NotificationManager.IMPORTANCE_HIGH
                ),
                NotificationChannel(
                    CHANNEL_ONGOING_ID,
                    getString(R.string.channel_ongoing_name),
                    NotificationManager.IMPORTANCE_LOW
                ),
                NotificationChannel(
                    CHANNEL_STAND_UP_ID,
                    getString(R.string.channel_standup_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { enableVibration(true) }
            )
        )
    }
}