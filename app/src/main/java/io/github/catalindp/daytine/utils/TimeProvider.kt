package io.github.catalindp.daytine.utils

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

interface TimeProvider {
    fun now(): LocalDateTime

    val ticks: Flow<LocalDateTime>
}

fun TimeProvider.today(): LocalDate = now().toLocalDate()

class SystemTimeProvider(private val context: Context) : TimeProvider {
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
