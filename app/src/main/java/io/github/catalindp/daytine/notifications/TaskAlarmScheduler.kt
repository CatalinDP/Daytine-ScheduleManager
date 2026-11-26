package io.github.catalindp.daytine.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import timber.log.Timber
import androidx.core.content.getSystemService
import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.utils.nextTriggerTime
import java.time.ZoneId

class TaskAlarmScheduler(private val context: Context) : ReminderScheduler {
    private val alarmManager = context.getSystemService<AlarmManager>()!!

    override fun schedule(task: Task) {
        val trigger = nextTriggerTime(task.repetitionDays, task.startingTime) ?: return
        val millis = trigger.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        Timber.d("Scheduling task ${task.id} at $millis")
        alarmManager.setExactIfAllowed(context, millis, pendingIntent(task.id))
    }

    override fun cancel(taskId: Long) {
        alarmManager.cancel(pendingIntent(taskId))
        alarmManager.cancel(snoozeIntent(taskId))
    }

    override fun scheduleSnooze(taskId: Long, minutes: Long) {
        val millis = System.currentTimeMillis() + minutes * 60_000
        alarmManager.setExactIfAllowed(context, millis, snoozeIntent(taskId))
    }

    private fun snoozeIntent(taskId: Long): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            (taskId.toString() + ACTION_SNOOZE_FIRE).hashCode(),
            Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_SNOOZE_FIRE
                putExtra(EXTRA_TASK_ID, taskId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun pendingIntent(taskId: Long): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            Intent(context, TaskAlarmReceiver::class.java).putExtra(EXTRA_TASK_ID, taskId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}
