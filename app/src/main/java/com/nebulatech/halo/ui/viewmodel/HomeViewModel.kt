package com.nebulatech.halo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebulatech.halo.R
import com.nebulatech.halo.data.repository.TravelMode
import com.nebulatech.halo.data.repository.UserPreferencesRepository
import com.nebulatech.halo.domain.GeofenceHealthChecker
import com.nebulatech.halo.domain.GeofenceHealthStatus
import com.nebulatech.halo.domain.GeofenceManager
import com.nebulatech.halo.domain.model.Alarm
import com.nebulatech.halo.domain.repository.AlarmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AlarmFilter {
    ALL,
    ACTIVE,
    INACTIVE,
    PROXIMITY,
}

enum class BatteryImpactLevel {
    LOW,
    MEDIUM,
    HIGH,
}

data class UpdateInfo(
    val latestVersion: Int,
    val isUpdateAvailable: Boolean = false,
    val updateUrl: String = "https://play.google.com/store/apps/details?id=com.nebulatech.halo"
)

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val repository: AlarmRepository,
        private val geofenceManager: GeofenceManager,
        private val fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient,
        private val userPreferencesRepository: UserPreferencesRepository,
        private val healthChecker: GeofenceHealthChecker,
        @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context,
    ) : ViewModel() {
        private val _currentLocation = kotlinx.coroutines.flow.MutableStateFlow<com.google.android.gms.maps.model.LatLng?>(null)
        val currentLocation: StateFlow<com.google.android.gms.maps.model.LatLng?> =
            _currentLocation.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null,
            )
        
        private val _updateInfo = MutableStateFlow<UpdateInfo?>(null)
        val updateInfo: StateFlow<UpdateInfo?> = _updateInfo.asStateFlow()

        val isAllPaused: StateFlow<Boolean> =
            userPreferencesRepository.isAllPaused.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = false,
            )

        val travelMode: StateFlow<TravelMode> =
            userPreferencesRepository.travelMode.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = TravelMode.WALK,
            )

        private val _healthStatus = MutableStateFlow(healthChecker.check())
        val healthStatus: StateFlow<GeofenceHealthStatus> = _healthStatus.asStateFlow()

        val geofenceError: StateFlow<String?> = geofenceManager.lastError

        private val _currentAddress = kotlinx.coroutines.flow.MutableStateFlow(context.getString(R.string.locating_address))
        val currentAddress: StateFlow<String> =
            _currentAddress.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = context.getString(R.string.locating_address),
            )

        private val _searchQuery = kotlinx.coroutines.flow.MutableStateFlow("")
        val searchQuery: StateFlow<String> =
            _searchQuery.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = "",
            )

        private val _selectedFilter = kotlinx.coroutines.flow.MutableStateFlow(AlarmFilter.ALL)
        val selectedFilter: StateFlow<AlarmFilter> =
            _selectedFilter.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = AlarmFilter.ALL,
            )

        val alarms: StateFlow<List<Alarm>> =
            combine(
                repository.getAllAlarms(),
                _searchQuery,
                _selectedFilter,
                _currentLocation,
            ) { allAlarms, query, filter, location ->
                var filteredList = allAlarms

                // 1. Search filter
                if (query.isNotBlank()) {
                    filteredList =
                        filteredList.filter {
                            it.name.contains(query, ignoreCase = true)
                        }
                }

                // 2. Type filter
                filteredList =
                    when (filter) {
                        AlarmFilter.ACTIVE -> filteredList.filter { it.isEnabled }
                        AlarmFilter.INACTIVE -> filteredList.filter { !it.isEnabled }
                        else -> filteredList
                    }

                // 3. Proximity Sort
                if (filter == AlarmFilter.PROXIMITY && location != null) {
                    filteredList =
                        filteredList.sortedBy { alarm ->
                            val results = FloatArray(1)
                            android.location.Location.distanceBetween(
                                location.latitude,
                                location.longitude,
                                alarm.latitude,
                                alarm.longitude,
                                results,
                            )
                            results[0]
                        }
                } else {
                    // Default sort by newest if no proximity is requested
                    filteredList = filteredList.sortedByDescending { it.createdDate }
                }

                filteredList
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

        val alarmsThisWeek: StateFlow<Int> =
            repository
                .getAlarmHistory()
                .map { historyList ->
                    val oneWeekAgo = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000
                    historyList.count { it.triggerTime > oneWeekAgo }
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = 0,
                )

        val totalAlarmsCount: StateFlow<Int> =
            repository.getAllAlarms().map { it.size }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0,
            )

        val batteryImpactLevel: StateFlow<BatteryImpactLevel> =
            alarms
                .map { alarmList ->
                    val activeCount = alarmList.count { it.isEnabled }
                    when {
                        activeCount < 3 -> BatteryImpactLevel.LOW
                        activeCount < 6 -> BatteryImpactLevel.MEDIUM
                        else -> BatteryImpactLevel.HIGH
                    }
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = BatteryImpactLevel.LOW,
                )

        val batteryImpact: StateFlow<String> =
            batteryImpactLevel
                .map { level ->
                    when (level) {
                        BatteryImpactLevel.LOW -> context.getString(R.string.battery_impact_low)
                        BatteryImpactLevel.MEDIUM -> context.getString(R.string.battery_impact_medium)
                        BatteryImpactLevel.HIGH -> context.getString(R.string.battery_impact_high)
                    }
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = context.getString(R.string.battery_impact_low),
                )

        init {
            refreshLocation()
        }

        fun onUpdatePromptDismissed() {
            viewModelScope.launch {
                _updateInfo.value?.let { info ->
                    userPreferencesRepository.setLastPromptedVersion(info.latestVersion)
                }
                _updateInfo.value = null
            }
        }

        fun updateSearchQuery(query: String) {
            _searchQuery.value = query
        }

        fun updateSelectedFilter(filter: AlarmFilter) {
            _selectedFilter.value = filter
        }

        fun toggleAlarm(
            alarm: Alarm,
            isEnabled: Boolean,
        ) {
            viewModelScope.launch {
                val updatedAlarm = alarm.copy(isEnabled = isEnabled)
                repository.updateAlarm(updatedAlarm)

                if (isEnabled) {
                    if (!userPreferencesRepository.isAllPaused.first()) {
                        geofenceManager.addGeofenceSafely(updatedAlarm)
                    }
                } else {
                    try {
                        geofenceManager.removeGeofence(updatedAlarm.id)
                    } catch (_: Exception) {
                    }
                }
            }
        }

        fun togglePauseAll() {
            viewModelScope.launch {
                val newPaused = !userPreferencesRepository.isAllPaused.first()
                userPreferencesRepository.setAllPaused(newPaused)
                val activeAlarms = repository.getActiveAlarms().first()
                if (newPaused) {
                    geofenceManager.pauseAllGeofences(activeAlarms)
                } else {
                    geofenceManager.resumeAllGeofences(activeAlarms)
                }
            }
        }

        fun updateTravelMode(mode: TravelMode) {
            viewModelScope.launch {
                userPreferencesRepository.setTravelMode(mode)
            }
        }

        fun refreshHealthStatus() {
            _healthStatus.value = healthChecker.check()
        }

        fun dismissGeofenceError() {
            geofenceManager.clearError()
        }

        fun duplicateAlarm(alarm: Alarm) {
            viewModelScope.launch {
                val copy = alarm.copy(
                    id = 0,
                    name = "${alarm.name} (Copy)",
                    isEnabled = true,
                    createdDate = System.currentTimeMillis(),
                )
                val newId = repository.insertAlarm(copy)
                if (!userPreferencesRepository.isAllPaused.first()) {
                    geofenceManager.addGeofenceSafely(copy.copy(id = newId))
                }
            }
        }

        fun deleteAlarm(alarm: Alarm) {
            viewModelScope.launch {
                repository.deleteAlarm(alarm)
                try {
                    geofenceManager.removeGeofence(alarm.id)
                } catch (_: Exception) {
                }
            }
        }

        fun refreshLocation() {
            try {
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            val latLng =
                                com.google.android.gms.maps.model
                                    .LatLng(location.latitude, location.longitude)
                            _currentLocation.value = latLng
                            reverseGeocode(latLng)
                        } else {
                            // If last location is null, try to get a one-time fresh location
                            val hasFineLocation =
                                androidx.core.content.ContextCompat.checkSelfPermission(
                                    context,
                                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                            val hasCoarseLocation =
                                androidx.core.content.ContextCompat.checkSelfPermission(
                                    context,
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                            val priority =
                                when {
                                    hasFineLocation -> com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY
                                    hasCoarseLocation -> com.google.android.gms.location.Priority.PRIORITY_BALANCED_POWER_ACCURACY
                                    else -> null
                                }

                            if (priority != null) {
                                fusedLocationClient
                                    .getCurrentLocation(priority, null)
                                    .addOnSuccessListener { freshLocation ->
                                        if (freshLocation != null) {
                                            val latLng =
                                                com.google.android.gms.maps.model.LatLng(
                                                    freshLocation.latitude,
                                                    freshLocation.longitude,
                                                )
                                            _currentLocation.value = latLng
                                            reverseGeocode(latLng)
                                        } else {
                                            _currentAddress.value = context.getString(R.string.location_not_found)
                                        }
                                    }.addOnFailureListener { e ->
                                        e.printStackTrace()
                                        _currentAddress.value = context.getString(R.string.location_not_found)
                                    }
                            } else {
                                _currentAddress.value = context.getString(R.string.permission_denied)
                            }
                        }
                    }.addOnFailureListener { e ->
                        e.printStackTrace()
                        _currentAddress.value = context.getString(R.string.error_fetching_address)
                    }
            } catch (e: SecurityException) {
                e.printStackTrace()
                _currentAddress.value = context.getString(R.string.permission_denied)
            }
        }

        private fun reverseGeocode(latLng: com.google.android.gms.maps.model.LatLng) {
            viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val geocoder = android.location.Geocoder(context, java.util.Locale.getDefault())
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1) { addresses ->
                            if (addresses.isNotEmpty()) {
                                val address = addresses[0]
                                _currentAddress.value = address.getAddressLine(0) ?: context.getString(R.string.unknown_address)
                            } else {
                                _currentAddress.value = context.getString(R.string.unknown_address)
                            }
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                        if (!addresses.isNullOrEmpty()) {
                            _currentAddress.value = addresses[0].getAddressLine(0) ?: context.getString(R.string.unknown_address)
                        } else {
                            _currentAddress.value = context.getString(R.string.unknown_address)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    _currentAddress.value = context.getString(R.string.error_fetching_address)
                }
            }
        }
    }
