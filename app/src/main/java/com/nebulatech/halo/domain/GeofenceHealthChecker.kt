package com.nebulatech.halo.domain

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class HealthIssueType {
    LOCATION_SERVICES_OFF,
    POWER_SAVER_ON,
    BATTERY_OPTIMIZED,
    MISSING_BACKGROUND_LOCATION,
    MISSING_NOTIFICATIONS,
}

data class GeofenceHealthStatus(
    val issues: List<HealthIssueType> = emptyList(),
)

@Singleton
class GeofenceHealthChecker @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun check(): GeofenceHealthStatus {
        val issues = mutableListOf<HealthIssueType>()

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val locationEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            locationManager.isLocationEnabled
        } else {
            @Suppress("DEPRECATION")
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }
        if (!locationEnabled) {
            issues.add(HealthIssueType.LOCATION_SERVICES_OFF)
        }

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        if (powerManager.isPowerSaveMode) {
            issues.add(HealthIssueType.POWER_SAVER_ON)
        }
        if (!powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
            issues.add(HealthIssueType.BATTERY_OPTIMIZED)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val bgGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (!bgGranted) {
                issues.add(HealthIssueType.MISSING_BACKGROUND_LOCATION)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val notifGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!notifGranted) {
                issues.add(HealthIssueType.MISSING_NOTIFICATIONS)
            }
        }

        return GeofenceHealthStatus(issues)
    }
}
