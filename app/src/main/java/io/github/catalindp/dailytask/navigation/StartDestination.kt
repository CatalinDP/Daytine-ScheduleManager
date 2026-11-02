package io.github.catalindp.dailytask.navigation

sealed interface StartDestination {
    data object Onboarding : StartDestination
    data object Home : StartDestination
}
