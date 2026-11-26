package io.github.catalindp.daytine.utils

import io.github.catalindp.daytine.model.Day
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

fun LocalDate.toDay(): Day = Day.valueOf(dayOfWeek.name)

fun narrowDayLabel(date: LocalDate, locale: Locale = Locale.getDefault()): String =
    DayOfWeek.from(date).getDisplayName(TextStyle.NARROW, locale)
