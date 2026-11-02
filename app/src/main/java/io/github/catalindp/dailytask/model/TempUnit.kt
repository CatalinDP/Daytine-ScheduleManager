package io.github.catalindp.dailytask.model

import io.github.catalindp.dailytask.model.TempUnit.CELSIUS
import io.github.catalindp.dailytask.model.TempUnit.FAHRENHEIT
import kotlin.math.roundToInt

enum class TempUnit { CELSIUS, FAHRENHEIT }

fun Double.toDisplay(unit: TempUnit): Int = when (unit) {
    CELSIUS -> roundToInt()
    FAHRENHEIT -> (this * 9 / 5 + 32).roundToInt()
}