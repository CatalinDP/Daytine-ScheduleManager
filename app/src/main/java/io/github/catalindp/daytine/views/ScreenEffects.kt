package io.github.catalindp.daytine.views

import android.content.Context
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalResources
import androidx.core.app.NotificationManagerCompat
import io.github.catalindp.daytine.R
import io.github.catalindp.daytine.utils.openNotificationSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Composable
fun ErrorSnackbarEffect(messages: Flow<Int>, snackbarHostState: SnackbarHostState) {
    val resources = LocalResources.current
    LaunchedEffect(messages) {
        messages.collect { snackbarHostState.showSnackbar(resources.getString(it)) }
    }
}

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
