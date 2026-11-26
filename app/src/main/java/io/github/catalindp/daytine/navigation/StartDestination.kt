package io.github.catalindp.daytine.navigation

sealed interface StartDestination {
    data object Onboarding : StartDestination
    data object Home : StartDestination
}
