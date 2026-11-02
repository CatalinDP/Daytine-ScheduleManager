package io.github.catalindp.dailytask.notifications

import io.github.catalindp.dailytask.model.StandUpConfig
import io.github.catalindp.dailytask.model.Task

/** Arms and cancels task alarms. Behind an interface so callers can be tested without AlarmManager. */
interface ReminderScheduler {
    /** Arms the next occurrence of [task], replacing any alarm it already had. */
    fun schedule(task: Task)
    fun cancel(taskId: Long)
    fun scheduleSnooze(taskId: Long, minutes: Long)
}

/** Posts and removes reminder notifications. */
interface ReminderNotifier {
    fun show(task: Task, silent: Boolean)
    fun showStandUp()
    fun cancel(taskId: Long)
}

/** Arms the next stand-up reminder, or cancels it when [StandUpConfig.enabled] is false. */
interface StandUpReminderScheduler {
    fun reschedule(config: StandUpConfig)
    fun cancel()
}
