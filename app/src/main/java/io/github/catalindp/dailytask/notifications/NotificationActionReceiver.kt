package io.github.catalindp.dailytask.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.catalindp.dailytask.repository.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import timber.log.Timber
import java.time.LocalDate

class NotificationActionReceiver : BroadcastReceiver(), KoinComponent {
    private val repository: TaskRepository by inject()
    private val notifier: ReminderNotifier by inject()
    private val scheduler: ReminderScheduler by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val action = intent.action
        if (taskId == -1L || action == null) return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    ACTION_COMPLETE -> {
                        // A task deleted after its notification was posted has nothing left to complete
                        if (repository.getTaskById(taskId) != null) {
                            repository.setCompleted(taskId, LocalDate.now(), true)
                        }
                        notifier.cancel(taskId)
                    }
                    ACTION_SNOOZE -> {
                        notifier.cancel(taskId)
                        scheduler.scheduleSnooze(taskId, SNOOZE_MINUTES)
                    }
                    // A snoozed reminder must alert again, so it is not posted on the silent channel
                    ACTION_SNOOZE_FIRE -> {
                        val task = repository.getTaskById(taskId) ?: return@launch
                        if (!repository.isCompleted(taskId, LocalDate.now())) {
                            notifier.show(task, silent = false)
                        }
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Notification action $action failed")
            } finally {
                pending.finish()
            }
        }
    }
}
