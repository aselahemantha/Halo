package com.nebulatech.halo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nebulatech.halo.ui.screens.add_location_alarm.AddLocationAlarmScreen
import com.nebulatech.halo.ui.screens.alarm_trigger.AlarmTriggerScreen
import com.nebulatech.halo.ui.screens.alarms_map.AlarmsMapScreen
import com.nebulatech.halo.ui.screens.home.HomeScreen
import com.nebulatech.halo.ui.screens.settings.SettingsScreen
import com.nebulatech.halo.ui.screens.walkthrough.WalkthroughScreen
import com.nebulatech.halo.ui.screens.splash.SplashScreen
import com.nebulatech.halo.ui.screens.alarm_history.AlarmHistoryScreen

@Composable
fun HaloNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Walkthrough.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToPermissions = {
                    navController.navigate(Screen.Permissions.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Permissions.route) {
            com.nebulatech.halo.ui.screens.permissions.PermissionRequestScreen(
                onAllPermissionsGranted = {
                    // Check where to go after permissions are granted
                    // We can use a simple way: navigate to Splash again or check ViewModel
                    navController.navigate(Screen.Splash.route) {
                        popUpTo(Screen.Permissions.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToAddAlarm = { navController.navigate(Screen.AddAlarm.BASE_ROUTE) },
                onNavigateToEditAlarm = { alarmId -> navController.navigate(Screen.EditAlarm.createRoute(alarmId)) },
                onNavigateToHistory = { navController.navigate(Screen.AlarmHistory.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                navController = navController
            )
        }
        composable(Screen.AlarmsMap.route) {
            AlarmsMapScreen(
                onNavigateToEditAlarm = { alarmId -> navController.navigate(Screen.EditAlarm.createRoute(alarmId)) },
                onNavigateToAddAlarm = { navController.navigate(Screen.AddAlarm.BASE_ROUTE) },
                navController = navController
            )
        }
        composable(
            route = Screen.AddAlarm.route,
            arguments = listOf(
                navArgument("shared_name") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("shared_lat") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("shared_lng") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("shared_radius") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("shared_category") { type = NavType.StringType; nullable = true; defaultValue = null },
            )
        ) {
            AddLocationAlarmScreen(
                onNavigateBack = { navController.popBackStack() },
                onAlarmSaved = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.AlarmTrigger.route,
            arguments = listOf(navArgument("alarmId") { type = NavType.StringType })
        ) { backStackEntry ->
            val alarmId = backStackEntry.arguments?.getString("alarmId") ?: ""
            AlarmTriggerScreen(
                alarmId = alarmId,
                onNavigateBack = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Screen.EditAlarm.route,
            arguments = listOf(navArgument("alarmId") { type = NavType.LongType })
        ) {
            AddLocationAlarmScreen(
                onNavigateBack = { navController.popBackStack() },
                onAlarmSaved = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.AlarmHistory.route) {
            AlarmHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                navController = navController
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToWalkthrough = { navController.navigate(Screen.Walkthrough.route) },
                navController = navController
            )
        }
        composable(Screen.Walkthrough.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            WalkthroughScreen(
                onNavigateToHome = {
                    val destination = if (com.nebulatech.halo.utils.PermissionUtils.areMandatoryPermissionsGranted(context)) {
                        Screen.Home.route
                    } else {
                        Screen.Permissions.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Walkthrough.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
