package com.nebulatech.halo.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AlarmsMap : Screen("alarms_map")
    object AddAlarm : Screen(
        "add_alarm?shared_name={shared_name}&shared_lat={shared_lat}&shared_lng={shared_lng}&shared_radius={shared_radius}&shared_category={shared_category}"
    ) {
        const val BASE_ROUTE = "add_alarm"

        fun createRoute(
            name: String? = null,
            lat: Double? = null,
            lng: Double? = null,
            radius: Double? = null,
            category: String? = null
        ): String {
            val params = buildList {
                if (!name.isNullOrBlank()) add("shared_name=${android.net.Uri.encode(name)}")
                if (lat != null) add("shared_lat=$lat")
                if (lng != null) add("shared_lng=$lng")
                if (radius != null) add("shared_radius=$radius")
                if (!category.isNullOrBlank()) add("shared_category=${android.net.Uri.encode(category)}")
            }
            return if (params.isEmpty()) BASE_ROUTE else "$BASE_ROUTE?${params.joinToString("&")}"
        }
    }
    object AlarmTrigger : Screen("alarm_trigger/{alarmId}") {
        fun createRoute(alarmId: String) = "alarm_trigger/$alarmId"
    }
    object EditAlarm : Screen("edit_alarm/{alarmId}") {
        fun createRoute(alarmId: Long) = "edit_alarm/$alarmId"
    }
    object AlarmHistory : Screen("alarm_history")
    object Settings : Screen("settings")
    object Walkthrough : Screen("walkthrough")
    object Splash : Screen("splash")
    object Permissions : Screen("permissions")
}
