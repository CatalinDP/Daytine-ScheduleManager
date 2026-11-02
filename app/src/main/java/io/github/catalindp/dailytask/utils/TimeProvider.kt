package io.github.catalindp.dailytask.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import java.time.LocalDate
import java.time.LocalDateTime

/** Single source of "now", so screens agree on the date and tests can fix it. */
interface TimeProvider {
    fun now(): LocalDateTime

    /** Emits [now] right away, then every minute and whenever the date, time or time zone changes. */
    val ticks: Flow<LocalDateTime>
}

fun TimeProvider.today(): LocalDate = now().toLocalDate()

/**
 * Uses the system clock and broadcasts instead of polling: `TIME_TICK` arrives every minute
 * while the screen is on, and the change broadcasts cover midnight, manual changes and travel.
 */
class SystemTimeProvider(private val context: Context) : TimeProvider {
    // Reads the default zone on every call, so a time zone change is picked up immediately
    override fun now(): LocalDateTime = LocalDateTime.now()

    override val ticks: Flow<LocalDateTime> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(now())
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        // System broadcasts still reach a not-exported receiver
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        trySend(now())
        awaitClose { context.unregisterReceiver(receiver) }
    }.conflate()
}
