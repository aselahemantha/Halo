package com.nebulatech.halo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebulatech.halo.domain.GeofenceManager
import com.nebulatech.halo.domain.TestAlarmPreviewHolder
import com.nebulatech.halo.domain.VibrationPatterns
import com.nebulatech.halo.domain.model.Alarm
import com.nebulatech.halo.domain.model.SavedPlace
import com.nebulatech.halo.domain.repository.AlarmRepository
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.nebulatech.halo.R

@HiltViewModel
class AddAlarmViewModel @Inject constructor(
    private val repository: AlarmRepository,
    private val geofenceManager: GeofenceManager,
    private val userPreferencesRepository: com.nebulatech.halo.data.repository.UserPreferencesRepository,
    private val fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient,
    private val placesClient: com.google.android.libraries.places.api.net.PlacesClient,
    private val testAlarmPreviewHolder: TestAlarmPreviewHolder,
    savedStateHandle: androidx.lifecycle.SavedStateHandle,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context
) : ViewModel() {

    private val _selectedLocation = MutableStateFlow<LatLng?>(null)
    val selectedLocation: StateFlow<LatLng?> = _selectedLocation.asStateFlow()

    private val _userLocation = MutableStateFlow<LatLng?>(null)
    val userLocation: StateFlow<LatLng?> = _userLocation.asStateFlow()

    private var autocompleteSessionToken: AutocompleteSessionToken? = null
    private var autocompleteJob: Job? = null

    private val _radius = MutableStateFlow(800.0) // Default 800m
    val radius: StateFlow<Double> = _radius.asStateFlow()

    private val _locationName = MutableStateFlow("")
    val locationName: StateFlow<String> = _locationName.asStateFlow()

    private val _editingAlarmId = MutableStateFlow<Long?>(null)
    val editingAlarmId: StateFlow<Long?> = _editingAlarmId.asStateFlow()

    private var editingCreatedDate: Long? = null

    private val _category = MutableStateFlow("General")
    val category: StateFlow<String> = _category.asStateFlow()

    private val _daysOfWeek = MutableStateFlow<List<Int>>(emptyList())
    val daysOfWeek: StateFlow<List<Int>> = _daysOfWeek.asStateFlow()

    private val _startTimeHour = MutableStateFlow<Int?>(null)
    val startTimeHour: StateFlow<Int?> = _startTimeHour.asStateFlow()
    
    private val _startTimeMinute = MutableStateFlow<Int?>(null)
    val startTimeMinute: StateFlow<Int?> = _startTimeMinute.asStateFlow()

    private val _endTimeHour = MutableStateFlow<Int?>(null)
    val endTimeHour: StateFlow<Int?> = _endTimeHour.asStateFlow()

    private val _endTimeMinute = MutableStateFlow<Int?>(null)
    val endTimeMinute: StateFlow<Int?> = _endTimeMinute.asStateFlow()

    private val _triggerType = MutableStateFlow("ENTER")
    val triggerType: StateFlow<String> = _triggerType.asStateFlow()

    private val _dwellTimeMinutes = MutableStateFlow<Int?>(null)
    val dwellTimeMinutes: StateFlow<Int?> = _dwellTimeMinutes.asStateFlow()

    private val _notes = MutableStateFlow("")
    val notes: StateFlow<String> = _notes.asStateFlow()

    private val _isRecurring = MutableStateFlow(false)
    val isRecurring: StateFlow<Boolean> = _isRecurring.asStateFlow()

    private val _headphonesOnly = MutableStateFlow(false)
    val headphonesOnly: StateFlow<Boolean> = _headphonesOnly.asStateFlow()

    private val _gradualVolume = MutableStateFlow(false)
    val gradualVolume: StateFlow<Boolean> = _gradualVolume.asStateFlow()

    private val _vibrationEnabled = MutableStateFlow(true)
    val vibrationEnabled: StateFlow<Boolean> = _vibrationEnabled.asStateFlow()

    private val _vibrationPattern = MutableStateFlow(VibrationPatterns.DEFAULT)
    val vibrationPattern: StateFlow<String> = _vibrationPattern.asStateFlow()

    private val _volumeLevel = MutableStateFlow(100)
    val volumeLevel: StateFlow<Int> = _volumeLevel.asStateFlow()

    val savedPlaces: StateFlow<List<SavedPlace>> = repository.getSavedPlaces()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    // Default to "Default" until loaded
    private val _alertSound = MutableStateFlow(context.getString(R.string.sound_default))
    val alertSound: StateFlow<String> = _alertSound.asStateFlow()

    private val _alertSoundUri = MutableStateFlow<String?>(null)
    val alertSoundUri: StateFlow<String?> = _alertSoundUri.asStateFlow()
    
    private val _searchSuggestions = MutableStateFlow<List<com.google.android.libraries.places.api.model.AutocompletePrediction>>(emptyList())
    val searchSuggestions: StateFlow<List<com.google.android.libraries.places.api.model.AutocompletePrediction>> = _searchSuggestions.asStateFlow()

    private val _availableRingtones = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val availableRingtones: StateFlow<List<Pair<String, String>>> = _availableRingtones.asStateFlow()

    fun fetchRingtones() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val ringtoneManager = android.media.RingtoneManager(context)
            ringtoneManager.setType(android.media.RingtoneManager.TYPE_ALARM)
            val cursor = ringtoneManager.cursor
            val list = mutableListOf<Pair<String, String>>()
            
            // Add Default and Silent options manually if desired, or rely on system
            list.add("" to context.getString(R.string.sound_silent))
            
            while (cursor.moveToNext()) {
                val title = cursor.getString(android.media.RingtoneManager.TITLE_COLUMN_INDEX)
                val uriPrefix = cursor.getString(android.media.RingtoneManager.URI_COLUMN_INDEX)
                val id = cursor.getString(android.media.RingtoneManager.ID_COLUMN_INDEX)
                val uri = "$uriPrefix/$id"
                list.add(uri to title)
            }
            
            _availableRingtones.value = list
        }
    }

    init {
        val alarmId = savedStateHandle.get<Long>("alarmId")
        if (alarmId != null && alarmId != -1L) {
            _editingAlarmId.value = alarmId
            loadAlarmData(alarmId)
        } else {
            // Check for shared parameters from deep link (passed as optional query args)
            val sharedName = savedStateHandle.get<String>("shared_name")
            val sharedLat = savedStateHandle.get<String>("shared_lat")?.toDoubleOrNull()
            val sharedLng = savedStateHandle.get<String>("shared_lng")?.toDoubleOrNull()
            val sharedRadius = savedStateHandle.get<String>("shared_radius")?.toDoubleOrNull()
            val sharedCat = savedStateHandle.get<String>("shared_category")

            if (sharedLat != null && sharedLng != null && sharedLat in -90.0..90.0 && sharedLng in -180.0..180.0) {
                if (!sharedName.isNullOrBlank()) {
                    _locationName.value = sharedName
                }
                _selectedLocation.value = LatLng(sharedLat, sharedLng)
                _radius.value = (sharedRadius ?: 800.0).coerceIn(100.0, 5000.0)
                _category.value = sharedCat ?: "General"
            } else {
                fetchInitialUserLocation()
            }

            viewModelScope.launch {
                userPreferencesRepository.alarmSound.collect { (uri, title) ->
                    if (_alertSoundUri.value == null) { // Only set if not already set (e.g. rotation)
                        _alertSound.value = title
                        _alertSoundUri.value = uri
                    }
                }
            }
        }
    }

    private fun loadAlarmData(alarmId: Long) {
        viewModelScope.launch {
            val alarm = repository.getAlarmById(alarmId)
            if (alarm != null) {
                editingCreatedDate = alarm.createdDate
                _selectedLocation.value = LatLng(alarm.latitude, alarm.longitude)
                _radius.value = alarm.radius
                _locationName.value = alarm.name
                _alertSound.value = alarm.soundTitle ?: context.getString(R.string.sound_default)
                _alertSoundUri.value = alarm.soundUri
                _category.value = alarm.category
                _daysOfWeek.value = alarm.daysOfWeek
                _startTimeHour.value = alarm.startTimeHour
                _startTimeMinute.value = alarm.startTimeMinute
                _endTimeHour.value = alarm.endTimeHour
                _endTimeMinute.value = alarm.endTimeMinute
                _triggerType.value = alarm.triggerType
                _dwellTimeMinutes.value = alarm.dwellTimeMinutes
                _notes.value = alarm.notes
                _isRecurring.value = alarm.isRecurring || alarm.daysOfWeek.isNotEmpty()
                _headphonesOnly.value = alarm.headphonesOnly
                _gradualVolume.value = alarm.gradualVolume
                _vibrationEnabled.value = alarm.vibrationEnabled
                _vibrationPattern.value = alarm.vibrationPattern
                _volumeLevel.value = alarm.volumeLevel
            }
        }
    }

    fun updateCategory(newCategory: String) {
        _category.value = newCategory
    }

    fun toggleDayOfWeek(day: Int) {
        val currentDays = _daysOfWeek.value.toMutableList()
        if (currentDays.contains(day)) {
            currentDays.remove(day)
        } else {
            currentDays.add(day)
            _isRecurring.value = true
        }
        _daysOfWeek.value = currentDays.sorted()
    }

    fun updateNotes(newNotes: String) {
        _notes.value = newNotes
    }

    fun updateIsRecurring(recurring: Boolean) {
        _isRecurring.value = recurring
    }

    fun updateHeadphonesOnly(enabled: Boolean) {
        _headphonesOnly.value = enabled
    }

    fun updateGradualVolume(enabled: Boolean) {
        _gradualVolume.value = enabled
    }

    fun updateVibrationEnabled(enabled: Boolean) {
        _vibrationEnabled.value = enabled
    }

    fun updateVibrationPattern(pattern: String) {
        _vibrationPattern.value = pattern
    }

    fun updateVolumeLevel(level: Int) {
        _volumeLevel.value = level.coerceIn(0, 100)
    }

    fun saveCurrentLocationAsPlace() {
        val location = _selectedLocation.value ?: return
        val name = _locationName.value.ifBlank { context.getString(R.string.default_alarm_name) }
        viewModelScope.launch {
            repository.insertSavedPlace(
                SavedPlace(
                    name = name,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    category = _category.value
                )
            )
        }
    }

    fun selectSavedPlace(place: SavedPlace) {
        _selectedLocation.value = LatLng(place.latitude, place.longitude)
        _locationName.value = place.name
        _category.value = place.category
        _searchSuggestions.value = emptyList()
    }

    fun deleteSavedPlace(place: SavedPlace) {
        viewModelScope.launch {
            repository.deleteSavedPlace(place)
        }
    }

    fun testCurrentAlarm() {
        val location = _selectedLocation.value ?: LatLng(0.0, 0.0)
        val preview = buildAlarmFromState(
            id = _editingAlarmId.value ?: 0L,
            location = location,
            name = _locationName.value.ifBlank { context.getString(R.string.default_alarm_name) }
        )
        testAlarmPreviewHolder.previewAlarm = preview
        val intent = android.content.Intent(context, com.nebulatech.halo.services.LocationForegroundService::class.java).apply {
            action = com.nebulatech.halo.services.LocationForegroundService.ACTION_TEST_ALARM
            putExtra(
                com.nebulatech.halo.services.LocationForegroundService.EXTRA_ALARM_ID,
                if (preview.id > 0L) preview.id.toString() else "preview"
            )
        }
        context.startForegroundService(intent)
    }

    private fun buildAlarmFromState(id: Long, location: LatLng, name: String): Alarm {
        return Alarm(
            id = id,
            latitude = location.latitude,
            longitude = location.longitude,
            radius = _radius.value,
            name = name,
            isEnabled = true,
            createdDate = editingCreatedDate ?: System.currentTimeMillis(),
            soundUri = _alertSoundUri.value,
            soundTitle = _alertSound.value,
            category = _category.value,
            daysOfWeek = _daysOfWeek.value,
            startTimeHour = _startTimeHour.value,
            startTimeMinute = _startTimeMinute.value,
            endTimeHour = _endTimeHour.value,
            endTimeMinute = _endTimeMinute.value,
            triggerType = _triggerType.value,
            dwellTimeMinutes = _dwellTimeMinutes.value,
            notes = _notes.value,
            isRecurring = _isRecurring.value,
            headphonesOnly = _headphonesOnly.value,
            gradualVolume = _gradualVolume.value,
            vibrationEnabled = _vibrationEnabled.value,
            vibrationPattern = _vibrationPattern.value,
            volumeLevel = _volumeLevel.value
        )
    }

    fun updateTimeWindow(startHour: Int?, startMinute: Int?, endHour: Int?, endMinute: Int?) {
        _startTimeHour.value = startHour
        _startTimeMinute.value = startMinute
        _endTimeHour.value = endHour
        _endTimeMinute.value = endMinute
    }

    fun updateTriggerType(type: String) {
        _triggerType.value = type
    }
    
    fun updateDwellTime(minutes: Int?) {
        _dwellTimeMinutes.value = minutes
    }

    fun updateLocation(latLng: LatLng) {
        _selectedLocation.value = latLng
        _searchSuggestions.value = emptyList() // Clear suggestions on selection
    }

    fun updateRadius(newRadius: Double) {
        _radius.value = newRadius.coerceIn(100.0, 5000.0)
    }

    fun updateName(newName: String) {
        _locationName.value = newName
    }
    
    private fun fetchInitialUserLocation() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    _userLocation.value = LatLng(location.latitude, location.longitude)
                } else {
                    try {
                        fusedLocationClient.getCurrentLocation(
                            com.google.android.gms.location.Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                            null
                        ).addOnSuccessListener { fresh ->
                            if (fresh != null) {
                                _userLocation.value = LatLng(fresh.latitude, fresh.longitude)
                            }
                        }
                    } catch (_: SecurityException) {
                    }
                }
            }
        } catch (_: SecurityException) {
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        autocompleteJob?.cancel()
        if (query.isBlank()) {
            _searchSuggestions.value = emptyList()
            autocompleteSessionToken = null
            return
        }
        autocompleteJob = viewModelScope.launch {
            delay(300)
            fetchPredictions(query)
        }
    }

    private fun fetchPredictions(query: String) {
        if (query.isBlank()) {
            _searchSuggestions.value = emptyList()
            return
        }

        val token = autocompleteSessionToken
            ?: AutocompleteSessionToken.newInstance().also { autocompleteSessionToken = it }
        val request = com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest.builder()
            .setSessionToken(token)
            .setQuery(query)
            .build()

        placesClient.findAutocompletePredictions(request)
            .addOnSuccessListener { response ->
                _searchSuggestions.value = response.autocompletePredictions
            }
            .addOnFailureListener { exception ->
                exception.printStackTrace()
                _searchSuggestions.value = emptyList()
            }
    }

    fun onSuggestionSelected(placeId: String, primaryText: String) {
        val placeFields = listOf(
            com.google.android.libraries.places.api.model.Place.Field.LAT_LNG,
            com.google.android.libraries.places.api.model.Place.Field.NAME
        )
        val requestBuilder = com.google.android.libraries.places.api.net.FetchPlaceRequest
            .builder(placeId, placeFields)
        autocompleteSessionToken?.let { requestBuilder.setSessionToken(it) }

        placesClient.fetchPlace(requestBuilder.build())
            .addOnSuccessListener { response ->
                val place = response.place
                place.latLng?.let { latLng ->
                    updateLocation(latLng)
                    _locationName.value = place.name ?: primaryText
                    _searchQuery.value = place.name ?: primaryText
                    _searchSuggestions.value = emptyList()
                }
                autocompleteSessionToken = null
            }
            .addOnFailureListener { exception ->
                exception.printStackTrace()
                autocompleteSessionToken = null
            }
    }
    
    fun performSearch(query: String) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            if (query.isBlank()) return@launch
            try {
                val geocoder = android.location.Geocoder(context)
                val addresses = geocoder.getFromLocationName(query, 1)
                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]
                    val latLng = LatLng(address.latitude, address.longitude)
                    _selectedLocation.value = latLng
                    
                    // Always update name to the found address
                    _locationName.value = address.featureName ?: address.locality ?: query
                    _searchSuggestions.value = emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun getCurrentLocation() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    _selectedLocation.value = LatLng(location.latitude, location.longitude)
                    _searchSuggestions.value = emptyList()
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
    
    fun updateAlertSound(uri: String, title: String) {
        _alertSound.value = title
        _alertSoundUri.value = uri
    }

    fun saveAlarm(onSuccess: () -> Unit) {
        val location = _selectedLocation.value ?: return
        val name = _locationName.value.ifBlank { context.getString(R.string.default_alarm_name) }

        viewModelScope.launch {
            val isEdit = _editingAlarmId.value != null
            val alarmId = _editingAlarmId.value ?: 0L
            val alarm = buildAlarmFromState(alarmId, location, name)
            val isPaused = userPreferencesRepository.isAllPaused.first()

            if (isEdit) {
                repository.updateAlarm(alarm)
                if (!isPaused) {
                    geofenceManager.addGeofenceSafely(alarm)
                }
            } else {
                val newId = repository.insertAlarm(alarm)
                if (!isPaused) {
                    geofenceManager.addGeofenceSafely(alarm.copy(id = newId))
                }
            }

            onSuccess()
        }
    }
}
