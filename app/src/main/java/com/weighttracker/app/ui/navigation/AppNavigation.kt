package com.weighttracker.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.weighttracker.app.data.WeightRepository
import com.weighttracker.app.ui.screens.DashboardScreen
import com.weighttracker.app.ui.screens.HistoryScreen
import com.weighttracker.app.ui.screens.SettingsScreen
import com.weighttracker.app.ui.screens.WeightEntryScreen

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object WeightEntry : Screen("weight_entry")
    data object History : Screen("history")
    data object Settings : Screen("settings")
}

@Composable
fun AppNavigation(
    weightRepository: WeightRepository,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                weightRepository = weightRepository,
                onAddEntry = { navController.navigate(Screen.WeightEntry.route) },
                onViewHistory = { navController.navigate(Screen.History.route) },
                onSettings = { navController.navigate(Screen.Settings.route) },
                onNavigate = { navController.navigate(it.route) }
            )
        }
        composable(Screen.WeightEntry.route) {
            WeightEntryScreen(
                weightRepository = weightRepository,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() },
                onNavigate = { navController.navigate(it.route) }
            )
        }
        composable(Screen.History.route) {
            HistoryScreen(
                weightRepository = weightRepository,
                onAddEntry = { navController.navigate(Screen.WeightEntry.route) },
                onNavigate = { navController.navigate(it.route) }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                weightRepository = weightRepository,
                onSave = { /* Stay on screen after save */ },
                onNavigate = { navController.navigate(it.route) }
            )
        }
    }
}
