package io.github.catalindp.daytine.navigation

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
import io.github.catalindp.daytine.components.AppBottomBar
import io.github.catalindp.daytine.views.HomeView
import io.github.catalindp.daytine.views.OnboardingView
import io.github.catalindp.daytine.views.SettingsView
import io.github.catalindp.daytine.views.TaskView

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
    // No insets here: each screen handles the status bar and the bar handles the navigation bar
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

// Pop to HomeRoute, the start destination is gone from the stack after onboarding
fun NavController.navigateToTopLevel(route: Any) {
    navigate(route) {
        popUpTo<HomeRoute> {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
