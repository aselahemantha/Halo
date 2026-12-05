package com.nebulatech.halo.domain

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.nebulatech.halo.domain.model.Alarm
import com.nebulatech.halo.receivers.GeofenceBroadcastReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeofenceManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val client: GeofencingClient
) {
    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    fun clearError() {
        _lastError.value = null
    }

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    @SuppressLint("MissingPermission") // Permissions are handled in UI
    suspend fun addGeofence(alarm: Alarm) {
        val transitionType = when (alarm.triggerType) {
            "EXIT" -> Geofence.GEOFENCE_TRANSITION_EXIT
            "DWELL" -> Geofence.GEOFENCE_TRANSITION_DWELL
            else -> Geofence.GEOFENCE_TRANSITION_ENTER
        }

        val geofenceBuilder = Geofence.Builder()
            .setRequestId(alarm.id.toString())
            .setCircularRegion(alarm.latitude, alarm.longitude, alarm.radius.toFloat())
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(transitionType)

        if (transitionType == Geofence.GEOFENCE_TRANSITION_DWELL) {
            val minutes = alarm.dwellTimeMinutes ?: 5
            geofenceBuilder.setLoiteringDelay(minutes * 60 * 1000)
        }

        val geofence = geofenceBuilder.build()

        val initialTrigger = when (transitionType) {
            Geofence.GEOFENCE_TRANSITION_EXIT -> GeofencingRequest.INITIAL_TRIGGER_EXIT
            Geofence.GEOFENCE_TRANSITION_DWELL -> GeofencingRequest.INITIAL_TRIGGER_DWELL
            else -> GeofencingRequest.INITIAL_TRIGGER_ENTER
        }

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(initialTrigger)
            .addGeofence(geofence)
            .build()

        client.addGeofences(request, geofencePendingIntent).await()
    }

    suspend fun addGeofenceSafely(alarm: Alarm): Boolean {
        return try {
            addGeofence(alarm)
            _lastError.value = null
            true
        } catch (e: SecurityException) {
            _lastError.value = "Location permission missing for geofencing."
            false
        } catch (e: ApiException) {
            _lastError.value = when (e.statusCode) {
                GeofenceStatusCodes.GEOFENCE_NOT_AVAILABLE ->
                    "Geofence service unavailable. Enable Location Services."
                GeofenceStatusCodes.GEOFENCE_TOO_MANY_GEOFENCES ->
                    "Maximum active geofences limit reached."
                GeofenceStatusCodes.GEOFENCE_INSUFFICIENT_LOCATION_PERMISSION ->
                    "Background location permission is required for reliable alerts."
                else -> "Failed to register geofence (${e.statusCode})."
            }
            false
        } catch (e: Exception) {
            _lastError.value = e.localizedMessage ?: "Failed to register geofence."
            false
        }
    }

    suspend fun pauseAllGeofences(alarms: List<Alarm>) {
        if (alarms.isNotEmpty()) {
            try {
                removeGeofences(alarms.map { it.id })
            } catch (_: Exception) {
            }
        }
    }

    suspend fun resumeAllGeofences(alarms: List<Alarm>) {
        alarms.filter { it.isEnabled }.forEach { alarm ->
            addGeofenceSafely(alarm)
        }
    }

    suspend fun removeGeofence(alarmId: Long) {
        client.removeGeofences(listOf(alarmId.toString())).await()
    }

    suspend fun removeGeofences(alarmIds: List<Long>) {
        if (alarmIds.isNotEmpty()) {
            client.removeGeofences(alarmIds.map { it.toString() }).await()
        }
    }
}
