package io.github.catalindp.daytine.notifications.standUp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import timber.log.Timber
import io.github.catalindp.daytine.model.StandUpConfig
import io.github.catalindp.daytine.notifications.ReminderNotifier
import io.github.catalindp.daytine.notifications.StandUpReminderScheduler
import io.github.catalindp.daytine.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

// Arms the next alarm first, a failed post must not end the chain
internal fun fireStandUp(
    config: StandUpConfig,
    scheduler: StandUpReminderScheduler,
    notifier: ReminderNotifier
) {
    scheduler.reschedule(config)
    notifier.showStandUp()
}

class StandUpReceiver : BroadcastReceiver(), KoinComponent {
    private val settings: SettingsRepository by inject()
    private val scheduler: StandUpReminderScheduler by inject()
    private val notifier: ReminderNotifier by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val config = settings.standUpConfig.first()
                if (!config.enabled) {
                    Timber.d("Stand-up fired while disabled, chain stops")
                    return@launch
                }
                fireStandUp(config, scheduler, notifier)
            } catch (e: Exception) {
                Timber.e(e, "Stand-up handling failed")
            } finally {
                pending.finish()
            }
        }
    }
}