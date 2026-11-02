package io.github.catalindp.dailytask.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.catalindp.dailytask.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/** One-off error messages for the screen to show once, e.g. in a snackbar. */
class UiErrors {
    private val channel = Channel<Int>(Channel.BUFFERED)
    val messages: Flow<Int> = channel.receiveAsFlow()

    fun send(@StringRes message: Int) {
        channel.trySend(message)
    }
}

/**
 * Like [launch], but a failing write (DataStore, Room, AlarmManager) is logged and reported
 * through [errors] instead of crashing the app.
 */
fun ViewModel.launchCatching(
    errors: UiErrors,
    @StringRes message: Int = R.string.error_generic,
    block: suspend CoroutineScope.() -> Unit
): Job = viewModelScope.launch {
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Timber.e(e, "Operation failed")
        errors.send(message)
    }
}
