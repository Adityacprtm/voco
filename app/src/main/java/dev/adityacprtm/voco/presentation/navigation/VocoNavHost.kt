package dev.adityacprtm.voco.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.adityacprtm.voco.presentation.dashboard.DashboardScreen
import dev.adityacprtm.voco.presentation.settings.SettingsScreen

private object VocoRoutes {
    const val DASHBOARD = "dashboard"
    const val SETTINGS = "settings"
}

@Composable
fun VocoNavHost() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = VocoRoutes.DASHBOARD
    ) {
        composable(VocoRoutes.DASHBOARD) {
            DashboardScreen(
                onOpenSettings = { navController.navigate(VocoRoutes.SETTINGS) }
            )
        }
        composable(VocoRoutes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
