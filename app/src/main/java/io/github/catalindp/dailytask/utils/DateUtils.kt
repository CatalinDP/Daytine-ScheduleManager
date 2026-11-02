package io.github.catalindp.dailytask.utils

import io.github.catalindp.dailytask.model.Day
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

fun LocalDate.toDay(): Day = Day.valueOf(dayOfWeek.name)

/** One-letter label for [date]'s week day, e.g. "X" for Wednesday in Spanish. */
fun narrowDayLabel(date: LocalDate, locale: Locale = Locale.getDefault()): String =
    DayOfWeek.from(date).getDisplayName(TextStyle.NARROW, locale)
