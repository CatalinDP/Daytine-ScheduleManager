package io.github.catalindp.dailytask.notifications

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import io.github.catalindp.dailytask.DailyTaskApplication
import io.github.catalindp.dailytask.MainActivity
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.notifications.standUp.STAND_UP_REQUEST_CODE
import io.github.catalindp.dailytask.utils.formatShort
import java.time.Duration
import java.time.LocalTime

class TaskNotifier(private val context: Context) : ReminderNotifier {

    @SuppressLint("MissingPermission")
    override fun show(task: Task, silent: Boolean) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val remaining = Duration.between(LocalTime.now(), task.endingTime)
        if (remaining.isNegative || remaining.isZero) return

        val channel = if (silent) DailyTaskApplication.CHANNEL_ONGOING_ID
        else DailyTaskApplication.CHANNEL_ID
        val endText = task.endingTime.formatShort(context)

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(task.name)
            .setContentText(context.getString(R.string.notification_until, endText))
            .setOngoing(true)
            .setAutoCancel(false)
            .setTimeoutAfter(remaining.toMillis())
            .setContentIntent(openAppIntent(task.id))
            .addAction(0, context.getString(R.string.action_complete), actionIntent(task.id, ACTION_COMPLETE))
            .addAction(0, context.getString(R.string.action_snooze), actionIntent(task.id, ACTION_SNOOZE))
            .build()

        manager.notify(task.id.toInt(), notification)
    }

    @SuppressLint("MissingPermission")
    override fun showStandUp() {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val notification = NotificationCompat.Builder(context, DailyTaskApplication.CHANNEL_STAND_UP_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.standup_title))
            .setContentText(context.getString(R.string.standup_text))
            .setContentIntent(openAppIntent(STAND_UP_REQUEST_CODE.toLong()))
            .setAutoCancel(true)
            .build()

        manager.notify(STAND_UP_REQUEST_CODE, notification)
    }

    override fun cancel(taskId: Long) {
        NotificationManagerCompat.from(context).cancel(taskId.toInt())
    }

    private fun openAppIntent(taskId: Long): PendingIntent =
        PendingIntent.getActivity(
            context,
            taskId.toInt(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    private fun actionIntent(taskId: Long, action: String): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            (taskId.toString() + action).hashCode(),
            Intent(context, NotificationActionReceiver::class.java).apply {
                this.action = action
                putExtra(EXTRA_TASK_ID, taskId)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
}