package com.barecast.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.barecast.app.ui.details.DayDetailsScreen
import com.barecast.app.ui.home.HomeScreen
import com.barecast.app.ui.location.LocationScreen
import com.barecast.app.ui.settings.SettingsScreen

/**
 * Navigation routes
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Location : Screen("location")
    object Settings : Screen("settings")
    object DayDetails : Screen("day_details/{dayTimestamp}") {
        fun createRoute(dayTimestamp: Long) = "day_details/$dayTimestamp"
    }
}

/**
 * Main navigation host
 */
@Composable
fun BareCastNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToLocation = {
                    navController.navigate(Screen.Location.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToDayDetails = { dayTimestamp ->
                    navController.navigate(Screen.DayDetails.createRoute(dayTimestamp))
                }
            )
        }
        
        composable(Screen.Location.route) {
            LocationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLocationSelected = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.DayDetails.route,
            arguments = listOf(
                navArgument("dayTimestamp") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val dayTimestamp = backStackEntry.arguments?.getLong("dayTimestamp") ?: 0L
            DayDetailsScreen(
                dayTimestamp = dayTimestamp,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
