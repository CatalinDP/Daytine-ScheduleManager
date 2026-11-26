package io.github.catalindp.daytine.utils

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Context.is24Hour(): Boolean = DateFormat.is24HourFormat(this)

fun LocalTime.formatShort(context: Context, locale: Locale = Locale.getDefault()): String {
    val skeleton = if (context.is24Hour()) "Hm" else "hm"
    return format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale))
}

@Composable
fun rememberIs24Hour(): Boolean {
    val context = LocalContext.current
    return remember(context) { context.is24Hour() }
}

@Composable
fun LocalTime.formatShort(): String = formatShort(LocalContext.current)

fun LocalDate.formatHeader(locale: Locale = Locale.getDefault()): String {
    val pattern = DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM")
    return format(DateTimeFormatter.ofPattern(pattern, locale))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
}
