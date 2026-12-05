package com.nebulatech.halo.ui.screens.alarms_map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.nebulatech.halo.R
import com.nebulatech.halo.domain.AlarmClusterer
import com.nebulatech.halo.domain.model.Alarm
import com.nebulatech.halo.ui.components.BottomNavBar
import com.nebulatech.halo.ui.viewmodel.AlarmsMapViewModel
import kotlinx.coroutines.launch

@Composable
fun AlarmsMapScreen(
    onNavigateToEditAlarm: (Long) -> Unit,
    onNavigateToAddAlarm: () -> Unit,
    navController: NavController,
    viewModel: AlarmsMapViewModel = hiltViewModel(),
) {
    val alarms by viewModel.alarms.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()
    val showActiveOnly by viewModel.showActiveOnly.collectAsState()

    val displayedAlarms = remember(alarms, showActiveOnly) {
        if (showActiveOnly) alarms.filter { it.isEnabled } else alarms
    }

    var selectedAlarmId by remember { mutableStateOf<Long?>(null) }
    val selectedAlarm: Alarm? = remember(alarms, selectedAlarmId) {
        alarms.find { it.id == selectedAlarmId }
    }

    val initialLatLng = remember(displayedAlarms, currentLocation) {
        displayedAlarms.firstOrNull()?.let { LatLng(it.latitude, it.longitude) }
            ?: currentLocation
            ?: LatLng(0.0, 0.0)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialLatLng, if (displayedAlarms.isNotEmpty() || currentLocation != null) 12f else 2f)
    }
    var hasCentered by remember { mutableStateOf(false) }

    LaunchedEffect(displayedAlarms, currentLocation) {
        if (!hasCentered) {
            val target = displayedAlarms.firstOrNull()?.let { LatLng(it.latitude, it.longitude) }
                ?: currentLocation
            if (target != null) {
                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(target, 12f))
                hasCentered = true
            }
        }
    }

    val scope = rememberCoroutineScope()
    val clusters = remember(displayedAlarms, cameraPositionState.position.zoom) {
        AlarmClusterer.cluster(displayedAlarms, cameraPositionState.position.zoom)
    }

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    myLocationButtonEnabled = false
                ),
                onMapClick = { selectedAlarmId = null }
            ) {
                currentLocation?.let { loc ->
                    Marker(
                        state = MarkerState(position = loc),
                        title = stringResource(R.string.cd_my_location),
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                    )
                }

                clusters.forEach { cluster ->
                    if (cluster.alarms.size == 1) {
                        val alarm = cluster.alarms.first()
                        val pos = LatLng(alarm.latitude, alarm.longitude)
                        val hue = if (alarm.isEnabled) BitmapDescriptorFactory.HUE_RED else BitmapDescriptorFactory.HUE_VIOLET
                        Marker(
                            state = MarkerState(position = pos),
                            title = alarm.name,
                            icon = BitmapDescriptorFactory.defaultMarker(hue),
                            onClick = {
                                selectedAlarmId = alarm.id
                                true
                            }
                        )
                        Circle(
                            center = pos,
                            radius = alarm.radius,
                            strokeColor = if (alarm.isEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                            fillColor = if (alarm.isEnabled) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
                            },
                            strokeWidth = 2f
                        )
                    } else {
                        val clusterPos = LatLng(cluster.centerLat, cluster.centerLng)
                        Marker(
                            state = MarkerState(position = clusterPos),
                            title = stringResource(R.string.map_cluster_count, cluster.alarms.size),
                            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE),
                            onClick = {
                                scope.launch {
                                    cameraPositionState.animate(
                                        CameraUpdateFactory.newLatLngZoom(
                                            clusterPos,
                                            (cameraPositionState.position.zoom + 2.5f).coerceAtMost(17f)
                                        )
                                    )
                                }
                                true
                            }
                        )
                    }
                }
            }

            // Top Filter Bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showActiveOnly,
                    onClick = { viewModel.toggleShowActiveOnly(false) },
                    label = { Text(stringResource(R.string.map_filter_all, alarms.size)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    )
                )
                FilterChip(
                    selected = showActiveOnly,
                    onClick = { viewModel.toggleShowActiveOnly(true) },
                    label = {
                        Text(stringResource(R.string.map_filter_active, alarms.count { it.isEnabled }))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    )
                )
            }

            // Right-side Controls
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(
                    onClick = {
                        viewModel.refreshLocation()
                        currentLocation?.let { loc ->
                            scope.launch {
                                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(loc, 14f))
                            }
                        }
                    },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.cd_my_location))
                }

                FloatingActionButton(
                    onClick = onNavigateToAddAlarm,
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.AddAlarm, contentDescription = stringResource(R.string.cd_add_alarm))
                }
            }

            // Selected Alarm Info Card
            if (selectedAlarm != null) {
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedAlarm.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val radiusText = if (selectedAlarm.radius >= 1000.0) {
                                    stringResource(R.string.radius_format_km, selectedAlarm.radius / 1000.0)
                                } else {
                                    stringResource(R.string.radius_format_m, selectedAlarm.radius.toInt())
                                }
                                Text(
                                    text = "${selectedAlarm.category} • ${selectedAlarm.triggerType} • $radiusText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = selectedAlarm.isEnabled,
                                onCheckedChange = { viewModel.toggleAlarm(selectedAlarm, it) }
                            )

                            IconButton(onClick = { selectedAlarmId = null }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close_btn))
                            }
                        }

                        if (selectedAlarm.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = selectedAlarm.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp),
                                    maxLines = 2
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { onNavigateToEditAlarm(selectedAlarm.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.edit_alarm_title), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
