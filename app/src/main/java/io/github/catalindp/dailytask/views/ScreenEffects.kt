package io.github.catalindp.dailytask.views

import android.content.Context
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalResources
import androidx.core.app.NotificationManagerCompat
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.utils.openNotificationSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** Shows each error message from a ViewModel's [io.github.catalindp.dailytask.viewmodel.UiErrors] once. */
@Composable
fun ErrorSnackbarEffect(messages: Flow<Int>, snackbarHostState: SnackbarHostState) {
    val resources = LocalResources.current
    LaunchedEffect(messages) {
        messages.collect { snackbarHostState.showSnackbar(resources.getString(it)) }
    }
}

/**
 * After saving a task: if notifications are off (denied, or turned off later in system settings,
 * any Android version) the task would never remind, so say so and offer the settings screen.
 */
fun showNotificationsOffSnackbarIfNeeded(
    context: Context,
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
) {
    if (NotificationManagerCompat.from(context).areNotificationsEnabled()) return
    scope.launch {
        val result = snackbarHostState.showSnackbar(
            message = context.getString(R.string.notifications_off_snackbar),
            actionLabel = context.getString(R.string.common_open_settings),
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) context.openNotificationSettings()
    }
}
