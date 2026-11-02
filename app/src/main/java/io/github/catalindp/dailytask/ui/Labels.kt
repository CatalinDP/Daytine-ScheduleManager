package io.github.catalindp.dailytask.ui

import androidx.annotation.StringRes
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.ErrorReason
import io.github.catalindp.dailytask.model.TempUnit
import io.github.catalindp.dailytask.model.ThemeMode
import io.github.catalindp.dailytask.uistate.CreateTaskValidationError
import io.github.catalindp.dailytask.uistate.UserInfoValidationError

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

@StringRes
fun TempUnit.labelRes(): Int = when (this) {
    TempUnit.CELSIUS -> R.string.temp_unit_celsius
    TempUnit.FAHRENHEIT -> R.string.temp_unit_fahrenheit
}

/** "°C" / "°F", for next to a number. */
@StringRes
fun TempUnit.symbolRes(): Int = when (this) {
    TempUnit.CELSIUS -> R.string.temp_unit_celsius_symbol
    TempUnit.FAHRENHEIT -> R.string.temp_unit_fahrenheit_symbol
}

@StringRes
fun Day.labelRes(): Int = when (this) {
    Day.MONDAY -> R.string.day_monday
    Day.TUESDAY -> R.string.day_tuesday
    Day.WEDNESDAY -> R.string.day_wednesday
    Day.THURSDAY -> R.string.day_thursday
    Day.FRIDAY -> R.string.day_friday
    Day.SATURDAY -> R.string.day_saturday
    Day.SUNDAY -> R.string.day_sunday
}

@StringRes
fun ErrorReason.messageRes(): Int = when (this) {
    ErrorReason.NETWORK -> R.string.weather_error_network
    ErrorReason.SERVER -> R.string.weather_error_server
    ErrorReason.LOCATION_DENIED -> R.string.weather_error_location_denied
    ErrorReason.LOCATION_UNAVAILABLE -> R.string.weather_error_location_unavailable
}

/** Label of the button that fixes the error: retry for network problems, settings for location. */
@StringRes
fun ErrorReason.actionRes(): Int = when (this) {
    ErrorReason.NETWORK, ErrorReason.SERVER -> R.string.common_retry
    ErrorReason.LOCATION_DENIED, ErrorReason.LOCATION_UNAVAILABLE -> R.string.common_open_settings
}

@StringRes
fun UserInfoValidationError.messageRes(): Int = when (this) {
    UserInfoValidationError.NAME_EMPTY -> R.string.error_name_empty
}

@StringRes
fun CreateTaskValidationError.messageRes(): Int = when (this) {
    CreateTaskValidationError.NAME_EMPTY -> R.string.create_task_error_name_empty
    CreateTaskValidationError.NO_DAYS -> R.string.create_task_error_no_days
    CreateTaskValidationError.END_NOT_AFTER_START -> R.string.create_task_error_time_range
}
