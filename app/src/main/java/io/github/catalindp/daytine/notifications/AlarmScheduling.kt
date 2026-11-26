package io.github.catalindp.daytine.notifications

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import io.github.catalindp.daytine.utils.canScheduleExactAlarms
import timber.log.Timber

@SuppressLint("ScheduleExactAlarm") // Guarded by canScheduleExactAlarms()
fun AlarmManager.setExactIfAllowed(context: Context, millis: Long, pi: PendingIntent) {
    try {
        if (context.canScheduleExactAlarms()) {
            setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        } else {
            setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    } catch (e: SecurityException) {
        Timber.w(e, "Exact alarm denied, falling back to inexact")
        setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
    }
}
