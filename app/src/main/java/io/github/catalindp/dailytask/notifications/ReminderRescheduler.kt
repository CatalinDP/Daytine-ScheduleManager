package io.github.catalindp.dailytask.notifications

import io.github.catalindp.dailytask.repository.SettingsRepository
import io.github.catalindp.dailytask.repository.TaskRepository
import kotlinx.coroutines.flow.first

/** Re-arms every reminder from what is stored; used at boot, time changes and app start. */
class ReminderRescheduler(
    private val repository: TaskRepository,
    private val scheduler: ReminderScheduler,
    private val standUpScheduler: StandUpReminderScheduler,
    private val settings: SettingsRepository,
) {
    /** Safe to call any number of times: each alarm replaces the previous one for the same task. */
    suspend fun rescheduleAll() {
        repository.getAllTasksList().forEach(scheduler::schedule)
        standUpScheduler.reschedule(settings.standUpConfig.first())
    }
}