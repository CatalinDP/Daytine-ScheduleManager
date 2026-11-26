package io.github.catalindp.daytine.notifications

import io.github.catalindp.daytine.repository.SettingsRepository
import io.github.catalindp.daytine.repository.TaskRepository
import kotlinx.coroutines.flow.first

class ReminderRescheduler(
    private val repository: TaskRepository,
    private val scheduler: ReminderScheduler,
    private val standUpScheduler: StandUpReminderScheduler,
    private val settings: SettingsRepository,
) {
    suspend fun rescheduleAll() {
        repository.getAllTasksList().forEach(scheduler::schedule)
        standUpScheduler.reschedule(settings.standUpConfig.first())
    }
}