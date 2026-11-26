package io.github.catalindp.daytine.notifications

import io.github.catalindp.daytine.model.StandUpConfig
import io.github.catalindp.daytine.model.Task

interface ReminderScheduler {
    fun schedule(task: Task)
    fun cancel(taskId: Long)
    fun scheduleSnooze(taskId: Long, minutes: Long)
}

interface ReminderNotifier {
    fun show(task: Task, silent: Boolean)
    fun showStandUp()
    fun cancel(taskId: Long)
}

interface StandUpReminderScheduler {
    fun reschedule(config: StandUpConfig)
    fun cancel()
}
