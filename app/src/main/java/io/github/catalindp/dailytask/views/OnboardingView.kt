package io.github.catalindp.dailytask.views

import io.github.catalindp.dailytask.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.catalindp.dailytask.components.TimeInputComponent
import io.github.catalindp.dailytask.ui.messageRes
import io.github.catalindp.dailytask.uistate.UserInfoValidationError
import io.github.catalindp.dailytask.notifications.rememberNotificationPermissionRequester
import io.github.catalindp.dailytask.utils.formatHeader
import io.github.catalindp.dailytask.utils.rememberIs24Hour
import io.github.catalindp.dailytask.utils.outlinedTextFieldColors
import io.github.catalindp.dailytask.viewmodel.UserViewModel
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingView(
    modifier: Modifier = Modifier,
    onNavigateToHome: () -> Unit,
    userViewModel: UserViewModel = koinViewModel(),
) {
    val scrollState = rememberScrollState()
    var error by rememberSaveable { mutableStateOf<UserInfoValidationError?>(null) }
    val state by userViewModel.uiState.collectAsStateWithLifecycle()
    val startTimeState = rememberTimePickerState(initialHour = 8, initialMinute = 0, is24Hour = rememberIs24Hour())
    val snackbarHostState = remember { SnackbarHostState() }
    ErrorSnackbarEffect(userViewModel.errors.messages, snackbarHostState)

    // Asked here, right after explaining why, instead of interrupting the first task save.
    // The routine is created whatever the answer; Settings shows the permission state later.
    val requestNotificationPermission = rememberNotificationPermissionRequester { _ ->
        userViewModel.onSaveUserInfo(onSave = onNavigateToHome, onError = { error = it })
    }

    Scaffold(modifier =
        Modifier
            .fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                title = {
                    Text(
                        text = stringResource(
                            R.string.onboarding_title,
                            LocalDate.now().formatHeader()
                        ),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            )
        }
    ) { innerPadding ->
        Row(modifier = Modifier.padding(innerPadding)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 24.dp)
                    .imePadding()
                    .verticalScroll(scrollState)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.starter_icon),
                        contentDescription = stringResource(R.string.onboarding_image_description),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                            .padding(vertical = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.onboarding_welcome),
                        fontStyle = MaterialTheme.typography.labelSmall.fontStyle,
                        fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = stringResource(R.string.onboarding_tagline),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.onboarding_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TimeInputComponent(
                    startTimeState = startTimeState,
                    startText = stringResource(R.string.onboarding_start_time_question),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_enter_name),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = userViewModel::onNameChange,
                        label = { Text(stringResource(R.string.onboarding_name_label)) },
                        // Attached to the field, so TalkBack reads the error together with it
                        isError = error != null,
                        supportingText = error?.let { { Text(stringResource(it.messageRes())) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = outlinedTextFieldColors(),
                        maxLines = 1
                    )
                }
                NotificationsExplanation()
                FilledTonalButton(
                    onClick = {
                        userViewModel.onStartingHourChange(LocalTime.of(startTimeState.hour, startTimeState.minute))
                        error = null
                        if (state.canSave) requestNotificationPermission()
                        else error = UserInfoValidationError.NAME_EMPTY
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_create_routine),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

/** Why the app will ask for notifications, shown before the system dialog appears. */
@Composable
private fun NotificationsExplanation() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(16.dp)
    ) {
        Icon(
            Icons.Outlined.NotificationsActive,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.onboarding_notifications_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = stringResource(R.string.onboarding_notifications_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
