package com.nebulatech.halo.ui.screens.add_location_alarm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nebulatech.halo.R
import com.nebulatech.halo.domain.VibrationPatterns
import com.nebulatech.halo.ui.screens.add_location_alarm.widgets.FloatingActionButton
import com.nebulatech.halo.ui.screens.add_location_alarm.widgets.SoundChip
import com.nebulatech.halo.ui.viewmodel.AddAlarmViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch

@Suppress("ktlint:standard:function-naming")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLocationAlarmScreen(
    onNavigateBack: () -> Unit,
    onAlarmSaved: () -> Unit,
    viewModel: AddAlarmViewModel = hiltViewModel(),
) {
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val radius by viewModel.radius.collectAsState()
    val locationName by viewModel.locationName.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val alertSoundUri by viewModel.alertSoundUri.collectAsState()
    val alertSound by viewModel.alertSound.collectAsState()
    val searchSuggestions by viewModel.searchSuggestions.collectAsState()
    val editingAlarmId by viewModel.editingAlarmId.collectAsState()
    val category by viewModel.category.collectAsState()
    val daysOfWeek by viewModel.daysOfWeek.collectAsState()
    val startTimeHour by viewModel.startTimeHour.collectAsState()
    val startTimeMinute by viewModel.startTimeMinute.collectAsState()
    val endTimeHour by viewModel.endTimeHour.collectAsState()
    val endTimeMinute by viewModel.endTimeMinute.collectAsState()
    val triggerType by viewModel.triggerType.collectAsState()
    val dwellTimeMinutes by viewModel.dwellTimeMinutes.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val isRecurring by viewModel.isRecurring.collectAsState()
    val headphonesOnly by viewModel.headphonesOnly.collectAsState()
    val gradualVolume by viewModel.gradualVolume.collectAsState()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsState()
    val vibrationPattern by viewModel.vibrationPattern.collectAsState()
    val volumeLevel by viewModel.volumeLevel.collectAsState()
    val savedPlaces by viewModel.savedPlaces.collectAsState()
    val isEditMode = editingAlarmId != null
    val context = androidx.compose.ui.platform.LocalContext.current

    val initialTarget = selectedLocation ?: userLocation ?: LatLng(0.0, 0.0)
    val initialZoom = if (selectedLocation != null) calculateZoomForRadius(radius) else if (userLocation != null) 14f else 2f
    val cameraPositionState =
        rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(initialTarget, initialZoom)
        }

    // Center on current user location when opening Add Alarm without a selected pin
    LaunchedEffect(userLocation) {
        if (selectedLocation == null) {
            userLocation?.let { loc ->
                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(loc, 14f))
            }
        }
    }

    // Animate camera to selected location & adjust zoom smoothly as radius changes
    LaunchedEffect(selectedLocation, radius) {
        selectedLocation?.let { loc ->
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(loc, calculateZoomForRadius(radius))
            )
        }
    }

    val scope = rememberCoroutineScope()
    val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    val scaffoldState = rememberBottomSheetScaffoldState()
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 220.dp,
        sheetDragHandle = { BottomSheetDefaults.DragHandle() },
        sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetContainerColor = MaterialTheme.colorScheme.surface,
        sheetTonalElevation = 8.dp,
        sheetContent = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = screenHeight * 0.72f)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(R.string.alarm_details_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = stringResource(R.string.alarm_details_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Saved Places Quick Pick
                if (savedPlaces.isNotEmpty()) {
                    Text(
                        stringResource(R.string.saved_places_label),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(savedPlaces.size) { index ->
                            val place = savedPlaces[index]
                            InputChip(
                                selected = false,
                                onClick = { viewModel.selectSavedPlace(place) },
                                label = { Text(place.name) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.cd_delete_alarm),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { viewModel.deleteSavedPlace(place) }
                                    )
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Location Name Input
                Text(
                    stringResource(R.string.location_name_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = locationName,
                    onValueChange = { viewModel.updateName(it) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor =
                                MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = 0.3f,
                                ),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                        ),
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Filled.Label, null, tint = MaterialTheme.colorScheme.primary)
                    },
                    trailingIcon = {
                        if (selectedLocation != null) {
                            IconButton(
                                onClick = {
                                    viewModel.saveCurrentLocationAsPlace()
                                    android.widget.Toast.makeText(
                                        context,
                                        context.getString(R.string.toast_saved_place),
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkAdd,
                                    contentDescription = stringResource(R.string.cd_save_place),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    placeholder = { Text(stringResource(R.string.location_name_hint)) },
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Notes / Arrival Checklist
                Text(
                    stringResource(R.string.notes_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { viewModel.updateNotes(it) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                    leadingIcon = {
                        Icon(Icons.Default.Notes, null, tint = MaterialTheme.colorScheme.primary)
                    },
                    placeholder = { Text(stringResource(R.string.notes_hint)) },
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Category Selection
                Text(
                    stringResource(R.string.category_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                val categories =
                    listOf(
                        Triple("General", R.string.cat_general, Icons.AutoMirrored.Filled.Label),
                        Triple("Work", R.string.cat_work, Icons.Default.Work),
                        Triple("Home", R.string.cat_home, Icons.Default.Home),
                        Triple("Travel", R.string.cat_travel, Icons.Default.Explore),
                        Triple("Store", R.string.cat_store, Icons.Default.Storefront),
                    )
                items(categories.size) { index ->
                    val (catKey, resId, icon) = categories[index]
                    FilterChip(
                        selected = category == catKey,
                        onClick = { viewModel.updateCategory(catKey) },
                        label = { Text(stringResource(resId)) },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors =
                            FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                    )
                }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Radius Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.geofence_radius_label),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (radius >= 1000.0) {
                            stringResource(R.string.radius_format_km, radius / 1000.0)
                        } else {
                            stringResource(R.string.radius_format_m, radius.toInt())
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = radius.toFloat(),
                    onValueChange = { viewModel.updateRadius(it.toDouble()) },
                    valueRange = 100f..5000f,
                    steps = 0,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val presets = listOf(200 to "200m", 500 to "500m", 1000 to "1km", 2000 to "2km")
                    presets.forEach { (valMeters, label) ->
                        val isSelected = radius.toInt() == valMeters
                        androidx.compose.material3.SuggestionChip(
                            onClick = { viewModel.updateRadius(valMeters.toDouble()) },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            colors = androidx.compose.material3.SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                labelColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = androidx.compose.material3.SuggestionChipDefaults.suggestionChipBorder(
                                enabled = true,
                                borderColor = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- Trigger Section ---
                Text(
                    stringResource(R.string.trigger_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val triggerOptions = listOf(
                        Triple("ENTER", stringResource(R.string.trigger_enter), Icons.AutoMirrored.Filled.Login),
                        Triple("EXIT", stringResource(R.string.trigger_exit), Icons.AutoMirrored.Filled.Logout),
                        Triple("DWELL", stringResource(R.string.trigger_dwell), Icons.Default.Timer),
                    )
                    triggerOptions.forEach { (type, label, icon) ->
                        val isSelected = triggerType == type
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                                .clickable { viewModel.updateTriggerType(type) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(8.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (triggerType == "DWELL") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.dwell_time_label),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            stringResource(R.string.dwell_time_format, dwellTimeMinutes ?: 5),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = (dwellTimeMinutes ?: 5).toFloat(),
                        onValueChange = { viewModel.updateDwellTime(it.toInt()) },
                        valueRange = 1f..60f,
                        steps = 58,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- Schedule Section ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                stringResource(R.string.repeat_alarm_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                stringResource(
                                    if (isRecurring || daysOfWeek.isNotEmpty()) R.string.repeat_alarm_on
                                    else R.string.repeat_alarm_off
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = isRecurring || daysOfWeek.isNotEmpty(),
                        onCheckedChange = { viewModel.updateIsRecurring(it) },
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    stringResource(R.string.schedule_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Day Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val days =
                        listOf(
                            java.util.Calendar.SUNDAY to "S",
                            java.util.Calendar.MONDAY to "M",
                            java.util.Calendar.TUESDAY to "T",
                            java.util.Calendar.WEDNESDAY to "W",
                            java.util.Calendar.THURSDAY to "T",
                            java.util.Calendar.FRIDAY to "F",
                            java.util.Calendar.SATURDAY to "S",
                        )
                    days.forEach { (calendarDay, label) ->
                        val isSelected = daysOfWeek.contains(calendarDay)
                        Box(
                            modifier =
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    ).clickable { viewModel.toggleDayOfWeek(calendarDay) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Time Limits
                var showStartTimePicker by androidx.compose.runtime.remember {
                    androidx.compose.runtime.mutableStateOf(
                        false,
                    )
                }
                var showEndTimePicker by androidx.compose.runtime.remember {
                    androidx.compose.runtime.mutableStateOf(
                        false,
                    )
                }

                val notSetStr = stringResource(R.string.time_not_set)
                val formatStr = stringResource(R.string.time_format)

                fun formatTime(
                    hour: Int?,
                    minute: Int?,
                ): String {
                    if (hour == null || minute == null) return notSetStr
                    val isPm = hour >= 12
                    val displayHour = if (hour == 0 || hour == 12) 12 else hour % 12
                    val period = if (isPm) "PM" else "AM"
                    return String.format(
                        java.util.Locale.US,
                        formatStr,
                        displayHour,
                        minute,
                        period,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Start Time Button
                    androidx.compose.material3.OutlinedButton(
                        onClick = { showStartTimePicker = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                stringResource(R.string.start_time_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                formatTime(startTimeHour, startTimeMinute),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    // End Time Button
                    androidx.compose.material3.OutlinedButton(
                        onClick = { showEndTimePicker = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                stringResource(R.string.end_time_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                formatTime(endTimeHour, endTimeMinute),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }

                // Start Time Dialog
                if (showStartTimePicker) {
                    val timePickerState =
                        rememberTimePickerState(
                            initialHour = startTimeHour ?: 8,
                            initialMinute = startTimeMinute ?: 0,
                            is24Hour = false,
                        )
                    AlertDialog(
                        onDismissRequest = { showStartTimePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.updateTimeWindow(
                                    timePickerState.hour,
                                    timePickerState.minute,
                                    endTimeHour,
                                    endTimeMinute,
                                )
                                showStartTimePicker = false
                            }) { Text(stringResource(R.string.ok_btn)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showStartTimePicker = false }) {
                                Text(
                                    stringResource(R.string.cancel_btn),
                                )
                            }
                        },
                        text = { TimePicker(state = timePickerState) },
                    )
                }

                // End Time Dialog
                if (showEndTimePicker) {
                    val timePickerState =
                        rememberTimePickerState(
                            initialHour = endTimeHour ?: 17,
                            initialMinute = endTimeMinute ?: 0,
                            is24Hour = false,
                        )
                    AlertDialog(
                        onDismissRequest = { showEndTimePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.updateTimeWindow(
                                    startTimeHour,
                                    startTimeMinute,
                                    timePickerState.hour,
                                    timePickerState.minute,
                                )
                                showEndTimePicker = false
                            }) { Text(stringResource(R.string.ok_btn)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showEndTimePicker = false }) {
                                Text(
                                    stringResource(R.string.cancel_btn),
                                )
                            }
                        },
                        text = { TimePicker(state = timePickerState) },
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                val availableRingtones by viewModel.availableRingtones.collectAsState()
                var showSoundDialog by androidx.compose.runtime.remember {
                    androidx.compose.runtime.mutableStateOf(
                        false,
                    )
                }

                LaunchedEffect(Unit) {
                    viewModel.fetchRingtones()
                }

                if (showSoundDialog) {
                    com.nebulatech.halo.ui.screens.settings.widgets.CustomSoundPickerDialog(
                        availableRingtones = availableRingtones,
                        currentUri = alertSoundUri ?: "",
                        onSoundSelected = { uri, title ->
                            viewModel.updateAlertSound(uri, title)
                            showSoundDialog = false
                        },
                        onDismiss = { showSoundDialog = false },
                    )
                }

                // Alert Sound
                Text(
                    stringResource(R.string.alert_sound_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.OutlinedButton(
                    onClick = { showSoundDialog = true },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    border =
                        BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        ),
                ) {
                    Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(alertSound, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        Icons.Default.MoreVert,
                        null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- Commuter & Audio Options ---
                Text(
                    stringResource(R.string.audio_commuter_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Headphones-Only Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Headphones, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        stringResource(R.string.headphones_only_label),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        stringResource(R.string.headphones_only_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = headphonesOnly,
                                onCheckedChange = { viewModel.updateHeadphonesOnly(it) }
                            )
                        }

                        // Gradual Volume Ramp Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.TrendingUp, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        stringResource(R.string.gradual_volume_label),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        stringResource(R.string.gradual_volume_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = gradualVolume,
                                onCheckedChange = { viewModel.updateGradualVolume(it) }
                            )
                        }

                        // Volume Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VolumeUp, null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        stringResource(R.string.volume_level_label),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = if (volumeLevel == 0) {
                                        stringResource(R.string.volume_vibrate_only)
                                    } else {
                                        "$volumeLevel%"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = volumeLevel.toFloat(),
                                onValueChange = { viewModel.updateVolumeLevel(it.toInt()) },
                                valueRange = 0f..100f
                            )
                        }

                        // Vibration Toggle & Pattern
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Vibration, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    stringResource(R.string.vibration_enabled_label),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Switch(
                                checked = vibrationEnabled,
                                onCheckedChange = { viewModel.updateVibrationEnabled(it) }
                            )
                        }

                        if (vibrationEnabled) {
                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(VibrationPatterns.allPatterns.size) { index ->
                                    val pattern = VibrationPatterns.allPatterns[index]
                                    val label = when (pattern) {
                                        VibrationPatterns.GENTLE -> stringResource(R.string.vib_gentle)
                                        VibrationPatterns.URGENT -> stringResource(R.string.vib_urgent)
                                        VibrationPatterns.HEARTBEAT -> stringResource(R.string.vib_heartbeat)
                                        else -> stringResource(R.string.vib_default)
                                    }
                                    FilterChip(
                                        selected = vibrationPattern == pattern,
                                        onClick = { viewModel.updateVibrationPattern(pattern) },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Test & Save Buttons
                OutlinedButton(
                    onClick = { viewModel.testCurrentAlarm() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.test_alarm_btn),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Save Button
                Button(
                    onClick = { viewModel.saveAlarm(onAlarmSaved) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    enabled = selectedLocation != null,
                ) {
                    Text(
                        if (isEditMode) {
                            stringResource(R.string.update_alarm_btn)
                        } else {
                            stringResource(
                                R.string.save_alarm_btn,
                            )
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // 1. Map Layer
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                contentPadding = PaddingValues(bottom = 220.dp),
                uiSettings =
                    MapUiSettings(
                        zoomControlsEnabled = false,
                        myLocationButtonEnabled = false,
                    ),
                onMapClick = { latLng ->
                    viewModel.updateLocation(latLng)
                },
                onMapLongClick = { latLng ->
                    viewModel.updateLocation(latLng)
                },
            ) {
                selectedLocation?.let { location ->
                    Marker(
                        state = MarkerState(position = location),
                        title = stringResource(R.string.cd_selected_location),
                    )
                    Circle(
                        center = location,
                        radius = radius,
                        strokeColor = MaterialTheme.colorScheme.primary,
                        fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        strokeWidth = 2f,
                    )
                }
            }

            // 2. Top Bar & Search Layer
            Column(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 12.dp, start = 16.dp, end = 16.dp),
            ) {
                // Unified Header Box
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shadowElevation = 4.dp,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier =
                            Modifier
                                .padding(end = 16.dp),
                    ) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back))
                        }
                        Text(
                            text =
                                if (isEditMode) {
                                    stringResource(R.string.edit_alarm_title)
                                } else {
                                    stringResource(
                                        R.string.set_new_alarm_title,
                                    )
                                },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                ) {
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions =
                            KeyboardActions(
                                onSearch = {
                                    viewModel.performSearch(searchQuery)
                                    keyboardController?.hide()
                                },
                            ),
                        decorationBox = { innerTextField ->
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    stringResource(R.string.cd_search),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            stringResource(R.string.search_location_hint),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodyLarge,
                                        )
                                    }
                                    innerTextField()
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                        Icon(
                                            Icons.Default.Close,
                                            stringResource(R.string.cd_clear),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        },
                    )
                }

                // Suggestions List
                if (searchSuggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                                .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(searchSuggestions.size) { index ->
                            val prediction = searchSuggestions[index]
                            val primaryText = prediction.getPrimaryText(null).toString()
                            val secondaryText = prediction.getSecondaryText(null).toString()

                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.onSuggestionSelected(prediction.placeId, primaryText)
                                            keyboardController?.hide()
                                        }.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        primaryText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (secondaryText.isNotBlank()) {
                                        Text(
                                            secondaryText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (selectedLocation == null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                        shadowElevation = 2.dp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = stringResource(R.string.map_tap_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // 3. Map Controls (Right Side)
            Column(
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 152.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                FloatingActionButton(
                    onClick = { viewModel.getCurrentLocation() },
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = CircleShape,
                    modifier = Modifier.size(50.dp),
                ) {
                    Icon(Icons.Default.MyLocation, stringResource(R.string.cd_my_location))
                }

                Column(
                    modifier =
                        Modifier
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                            .padding(8.dp),
                ) {
                    IconButton(
                        onClick = { scope.launch { cameraPositionState.animate(CameraUpdateFactory.zoomIn()) } },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(Icons.Default.Add, stringResource(R.string.cd_zoom_in))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    IconButton(
                        onClick = { scope.launch { cameraPositionState.animate(CameraUpdateFactory.zoomOut()) } },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(Icons.Default.Remove, stringResource(R.string.cd_zoom_out))
                    }
                }
            }
        }
    }
}

private fun calculateZoomForRadius(radiusMeters: Double): Float {
    val zoom = 16.0 - kotlin.math.ln(radiusMeters.coerceAtLeast(100.0) / 150.0) / kotlin.math.ln(2.0)
    return zoom.toFloat().coerceIn(11f, 17f)
}
