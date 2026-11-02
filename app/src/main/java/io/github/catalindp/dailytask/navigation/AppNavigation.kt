package io.github.catalindp.dailytask.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.catalindp.dailytask.components.AppBottomBar
import io.github.catalindp.dailytask.views.HomeView
import io.github.catalindp.dailytask.views.OnboardingView
import io.github.catalindp.dailytask.views.SettingsView
import io.github.catalindp.dailytask.views.TaskView

@Composable
fun AppNavigation(
    initialStart: StartDestination
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val canShowBottomBar = topLevelDestinations.any { dest ->
        currentDestination?.hasRoute(dest.route::class) == true
    }
    val startAtHome = rememberSaveable { initialStart == StartDestination.Home }
    // The bar lives in the Scaffold so screens get its height as padding instead of guessing it.
    // No window insets here: each screen's own Scaffold handles the status bar, and the bar
    // pads itself for the navigation bar, which is then consumed so screens don't add it twice.
    Scaffold(
        bottomBar = {
            if (canShowBottomBar) {
                AppBottomBar(
                    currentDestination = currentDestination,
                    onNavigate = navController::navigateToTopLevel,
                )
            }
        },
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (startAtHome) HomeRoute else OnboardingRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable<OnboardingRoute> {
                OnboardingView(
                    onNavigateToHome = {
                        navController.navigate(HomeRoute) {
                            popUpTo<OnboardingRoute> { inclusive = true }
                        }
                    }
                )
            }

            composable<TasksRoute> {
                TaskView()
            }

            composable<HomeRoute> {
                HomeView(
                    onSeeMoreTasksTap = { navController.navigateToTopLevel(TasksRoute) }
                )
            }
            composable<SettingsRoute> {
                SettingsView()
            }
        }
    }
}

/**
 * Navigates between bottom-bar destinations keeping a single [HomeRoute] at the root.
 *
 * Pops up to [HomeRoute] instead of the graph's start destination: after the first
 * onboarding the start destination ([OnboardingRoute]) is no longer on the back stack,
 * so popping to it would be ignored and the stack would grow on every tab change.
 */
fun NavController.navigateToTopLevel(route: Any) {
    navigate(route) {
        popUpTo<HomeRoute> {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
