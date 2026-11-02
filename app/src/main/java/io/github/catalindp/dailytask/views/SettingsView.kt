package io.github.catalindp.dailytask.views

import android.Manifest
import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowRight
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.utils.rememberIs24Hour
import io.github.catalindp.dailytask.utils.openPrivacyPolicy
import io.github.catalindp.dailytask.utils.formatShort
import io.github.catalindp.dailytask.BuildConfig
import io.github.catalindp.dailytask.components.AppDialog
import io.github.catalindp.dailytask.components.AppTopBar
import io.github.catalindp.dailytask.components.BigDoubleLineSection
import io.github.catalindp.dailytask.components.OptionDialog
import io.github.catalindp.dailytask.components.SingleLineSettingButtonSection
import io.github.catalindp.dailytask.components.TextFieldDialog
import io.github.catalindp.dailytask.components.TimeInputDialog
import io.github.catalindp.dailytask.model.StandUpInterval
import io.github.catalindp.dailytask.model.TempUnit
import io.github.catalindp.dailytask.model.ThemeMode
import io.github.catalindp.dailytask.ui.labelRes
import io.github.catalindp.dailytask.utils.canScheduleExactAlarms
import io.github.catalindp.dailytask.utils.hasLocationPermission
import io.github.catalindp.dailytask.utils.openAppSettings
import io.github.catalindp.dailytask.utils.openExactAlarmSettings
import io.github.catalindp.dailytask.utils.openNotificationSettings
import io.github.catalindp.dailytask.utils.sendFeedback
import io.github.catalindp.dailytask.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnrememberedMutableState")
@Composable
fun SettingsView(
    settingsViewModel: SettingsViewModel = koinViewModel()
) {
    val context = LocalContext.current

    var notificationsOn by remember { mutableStateOf(false) }
    var exactAlarmsOn by remember { mutableStateOf(false) }
    var locationOn by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showUnitDialog by remember { mutableStateOf(false) }
    var showStandUpIntervalDialog by remember { mutableStateOf(false) }
    var showStandUpTimeDialog by remember { mutableStateOf(false) }
    var showUserNameDialog by remember { mutableStateOf(false) }
    var showUserStartingTimeDialog by remember { mutableStateOf(false) }

    val enabledText = stringResource(R.string.common_enabled)
    val disabledText = stringResource(R.string.common_disabled)
    val notificationsText = if (notificationsOn) enabledText else disabledText
    val exactAlarmsText = if (exactAlarmsOn) enabledText else disabledText
    val locationText = if (locationOn) enabledText else disabledText
    val loadedState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val is24Hour = rememberIs24Hour()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackText = stringResource(R.string.hint_setting_reset_confirmation)
    val locationDeniedText = stringResource(R.string.weather_location_denied_snackbar)
    val openSettingsText = stringResource(R.string.common_open_settings)
    var showLocationRationale by remember { mutableStateOf(false) }

    // Weather is only turned on once location is granted, so Home never has to ask for it.
    // After a permanent denial the system dialog is skipped and this reports false straight away.
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            settingsViewModel.setShowWeather(true)
        } else {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = locationDeniedText,
                    actionLabel = openSettingsText,
                    duration = SnackbarDuration.Long
                )
                if (result == SnackbarResult.ActionPerformed) context.openAppSettings()
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notificationsOn = NotificationManagerCompat.from(context).areNotificationsEnabled()
        exactAlarmsOn = context.canScheduleExactAlarms()
        locationOn = context.hasLocationPermission()
    }
    ErrorSnackbarEffect(settingsViewModel.errors.messages, snackbarHostState)

    // Nothing to show until the stored values are loaded (a few ms), instead of defaults that flicker
    val state = loadedState ?: return
    val config = state.standUp
    val standUpStartState = key(config) { rememberTimePickerState(config.start.hour, config.start.minute, is24Hour = is24Hour) }
    val standUpEndState = key(config) { rememberTimePickerState(config.end.hour, config.end.minute, is24Hour = is24Hour) }

    fun isTimeWindowValid(): Boolean {
        return LocalTime.of(standUpStartState.hour, standUpStartState.minute)
            .isBefore(LocalTime.of(standUpEndState.hour, standUpEndState.minute))
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.settings_title),
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionTitle(stringResource(R.string.settings_notifications_section))
            CardSettingContainer {
                BigDoubleLineSection(
                    title = stringResource(R.string.settings_notification_permission),
                    settingState = notificationsText
                ) {
                    context.openNotificationSettings()
                }
                SettingDivider()
                BigDoubleLineSection(
                    title = stringResource(R.string.settings_exact_alarms),
                    settingState = exactAlarmsText
                ) {
                    context.openExactAlarmSettings()
                }
            }
            SectionTitle(stringResource(R.string.settings_location_section))
            CardSettingContainer {
                BigDoubleLineSection(
                    title = stringResource(R.string.settings_location_permission),
                    settingState = locationText
                ) {
                    context.openAppSettings()
                }
            }
            SectionTitle(stringResource(R.string.settings_appearance_section))
            CardSettingContainer {
                SingleLineSettingButtonSection(
                    label = stringResource(R.string.settings_theme),
                    settingState = stringResource(state.theme.labelRes()),
                ) { showThemeDialog = true }
            }
            SectionTitle(stringResource(R.string.settings_standup_section))
            CardSettingContainer {
                SingleLineSettingButtonSection(
                    label = stringResource(R.string.settings_standup_title),
                    settingState = stringResource(config.interval.labelRes),
                ) {
                    showStandUpIntervalDialog = true
                }
                SettingDivider()
                SingleLineSettingButtonSection(
                    label = stringResource(R.string.standup_settings_window_selection),
                    settingState = stringResource(R.string.task_time_range, config.start.formatShort(), config.end.formatShort()),
                    height = 68.dp
                ) {
                    showStandUpTimeDialog = true
                }
            }
            SectionTitle(stringResource(R.string.settings_weather_section))
            CardSettingContainer {
                ShowTimeSection(isChecked = state.showWeather, onCheckedChange = { enable ->
                    when {
                        !enable -> settingsViewModel.setShowWeather(false)
                        context.hasLocationPermission() -> settingsViewModel.setShowWeather(true)
                        else -> showLocationRationale = true
                    }
                })
                SettingDivider()
                SingleLineSettingButtonSection(
                    label = stringResource(R.string.settings_units),
                    settingState = stringResource(state.unit.labelRes())
                ) { showUnitDialog = true }
            }
            SectionTitle(stringResource(R.string.settings_user_section_title))
            CardSettingContainer {
                SingleLineSettingButtonSection(
                    label = stringResource(R.string.setting_change_user_name),
                    settingState = state.user?.name.orEmpty()
                ) {
                    showUserNameDialog = true
                }
                SettingDivider()
                SingleLineSettingButtonSection(
                    label = stringResource(R.string.setting_change_starting_time),
                    settingState = state.user?.startingTime?.formatShort().orEmpty()
                ) {
                    showUserStartingTimeDialog = true
                }
            }
            SectionTitle(stringResource(R.string.hint_setting_section_title))
            CardSettingContainer {
                SingleLineSettingButtonSection(
                    label = stringResource(R.string.hint_setting_reset_hints),
                ) {
                    settingsViewModel.resetHints()
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = snackText,
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
            SectionTitle(stringResource(R.string.settings_about_section))
            CardSettingContainer {
                VersionSection()
                SettingDivider()
                SingleLineSettingButtonSection(
                    label = stringResource(R.string.settings_privacy_policy)
                ) { context.openPrivacyPolicy() }
                SettingDivider()
                SingleLineSettingButtonSection(
                    label = stringResource(R.string.settings_send_feedback)
                ) { context.sendFeedback() }
            }
            if (showThemeDialog) {
                OptionDialog(
                    title = stringResource(R.string.settings_theme),
                    options = ThemeMode.entries,
                    selected = state.theme,
                    label = { stringResource(it.labelRes()) },
                    onSelect = { settingsViewModel.setTheme(it) },
                    onDismiss = { showThemeDialog = false }
                )
            }
            if (showUnitDialog) {
                OptionDialog(
                    title = stringResource(R.string.settings_unit_dialog_title),
                    options = TempUnit.entries,
                    selected = state.unit,
                    label = { stringResource(it.labelRes()) },
                    onSelect = { settingsViewModel.setUnit(it) },
                    onDismiss = { showUnitDialog = false }
                )
            }
            if (showStandUpIntervalDialog) {
                OptionDialog(
                    title = stringResource(R.string.standup_title),
                    options = StandUpInterval.entries,
                    selected = config.interval,
                    label = { stringResource(it.labelRes) },
                    onSelect = { settingsViewModel.setStandUpInterval(it) },
                    onDismiss = { showStandUpIntervalDialog = false }
                )
            }
            if (showUserNameDialog) {
                TextFieldDialog(
                    title = stringResource(R.string.setting_change_user_name),
                    label = stringResource(R.string.onboarding_name_label),
                    initialText = state.user?.name.orEmpty(),
                    onDismiss = { showUserNameDialog = false }
                ) {
                    settingsViewModel.changeUserName(it)
                    showUserNameDialog = false
                }
            }
            if (showLocationRationale) {
                AppDialog(
                    title = stringResource(R.string.weather_location_rationale_title),
                    icon = Icons.Outlined.LocationOn,
                    confirmText = stringResource(R.string.common_continue),
                    onDismiss = { showLocationRationale = false },
                    onConfirm = {
                        showLocationRationale = false
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.weather_location_rationale_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (showUserStartingTimeDialog) {
                val startingTimeState = rememberTimePickerState(
                    initialHour = (state.user?.startingTime ?: LocalTime.of(8, 0)).hour,
                    initialMinute = (state.user?.startingTime ?: LocalTime.of(8, 0)).minute,
                    is24Hour = is24Hour
                )
                TimeInputDialog(
                    title = stringResource(R.string.setting_change_starting_time),
                    startState = startingTimeState,
                    startText = stringResource(R.string.settings_starting_time_dialog),
                    onConfirm = {
                        settingsViewModel.changeStartingTime(
                            LocalTime.of(startingTimeState.hour, startingTimeState.minute)
                        )
                        showUserStartingTimeDialog = false
                    },
                    onDismiss = { showUserStartingTimeDialog = false }
                )
            }
            if (showStandUpTimeDialog) {
                TimeInputDialog(
                    title = stringResource(R.string.settings_standup_title),
                    startState = standUpStartState,
                    startText = stringResource(R.string.standup_start_title),
                    endState = standUpEndState,
                    endText = stringResource(R.string.standup_end_title),
                    errorText = if (isTimeWindowValid()) null else stringResource(R.string.standup_time_error),
                    onConfirm = {
                        settingsViewModel.setStandUpWindow(
                            LocalTime.of(standUpStartState.hour, standUpStartState.minute),
                            LocalTime.of(standUpEndState.hour, standUpEndState.minute)
                        )
                        showStandUpTimeDialog = false
                    },
                    onDismiss = { showStandUpTimeDialog = false }
                )
            }
        }
    }
}

@Composable
fun CardSettingContainer(
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSecondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        content()
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
fun SettingDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}

@Composable
fun ShowTimeSection(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    // The whole row toggles and is announced as one switch with its label
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = isChecked, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 60.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_show_weather_home),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f, fill = false)
        )
        Switch(
            onCheckedChange = null,
            checked = isChecked,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.secondary,
                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                checkedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@Composable
fun VersionSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_version),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            // Single source of truth: versionName in app/build.gradle.kts
            text = BuildConfig.VERSION_NAME,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

