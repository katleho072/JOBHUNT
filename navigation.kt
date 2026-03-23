package com.example.jobhunt.nav
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.jobhunt.ui_screens.screens.DashboardScreen
import com.example.jobhunt.ui_screens.screens.JobMatchesScreen
import com.example.jobhunt.ui_screens.screens.JobPreferencesScreen
import com.example.jobhunt.ui_screens.screens.ProfileSetupScreen
import com.example.jobhunt.ui_screens.screens.SettingsScreen
import com.example.jobhunt.ui_screens.screens.WelcomeScreen


sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object ProfileSetup : Screen("profile_setup")
    object JobPreferences : Screen("job_preferences")
    object Dashboard : Screen("dashboard")
    object JobMatches : Screen("job_matches")
    object Settings : Screen("settings")
}

@Composable
fun JobHunterNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Welcome.route
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(navController)
        }
        composable(Screen.ProfileSetup.route) {
            ProfileSetupScreen(navController)
        }
        composable(Screen.JobPreferences.route) {
           JobPreferencesScreen(navController)
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController)
        }
        composable(Screen.JobMatches.route) {
            JobMatchesScreen(navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController)
        }
    }
}
