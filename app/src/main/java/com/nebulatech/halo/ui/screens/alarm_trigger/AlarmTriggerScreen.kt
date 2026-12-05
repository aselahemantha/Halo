package com.nebulatech.halo.ui.screens.alarm_trigger

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nebulatech.halo.R
import com.nebulatech.halo.services.LocationForegroundService
import com.nebulatech.halo.ui.screens.alarm_trigger.widgets.ArrivalAlertBadge
import com.nebulatech.halo.ui.screens.alarm_trigger.widgets.PulsatingRadarEmblem
import com.nebulatech.halo.ui.screens.alarm_trigger.widgets.SlideToStopControl
import com.nebulatech.halo.ui.screens.alarm_trigger.widgets.StatusIndicator
import com.nebulatech.halo.ui.screens.alarm_trigger.widgets.TargetLocationCard
import com.nebulatech.halo.ui.viewmodel.AlarmTriggerViewModel

@Composable
fun AlarmTriggerScreen(
    alarmId: String,
    onNavigateBack: () -> Unit,
    viewModel: AlarmTriggerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val alarm by viewModel.alarm.collectAsState()
    val snoozeDuration by viewModel.snoozeDuration.collectAsState()

    var isSoundOn by remember { mutableStateOf(true) }
    var isVibrationOn by remember { mutableStateOf(true) }

    LaunchedEffect(alarmId) {
        viewModel.loadAlarm(alarmId)
    }

    val badgeText = when (alarm?.triggerType) {
        "EXIT" -> stringResource(R.string.trigger_badge_exit)
        "DWELL" -> stringResource(R.string.trigger_badge_dwell)
        else -> stringResource(R.string.trigger_badge_enter)
    }

    val titleText = when (alarm?.triggerType) {
        "EXIT" -> stringResource(R.string.trigger_title_exit)
        "DWELL" -> stringResource(R.string.trigger_title_dwell)
        else -> stringResource(R.string.trigger_title_enter)
    }

    val subtitleText = when (alarm?.triggerType) {
        "EXIT" -> stringResource(R.string.trigger_subtitle_exit)
        "DWELL" -> stringResource(R.string.trigger_subtitle_dwell, alarm?.dwellTimeMinutes ?: 5)
        else -> stringResource(R.string.trigger_subtitle_enter)
    }

    val triggerIcon = when (alarm?.triggerType) {
        "EXIT" -> Icons.AutoMirrored.Filled.Logout
        "DWELL" -> Icons.Default.Timer
        else -> Icons.AutoMirrored.Filled.Login
    }

    val displayLocationName = alarm?.name?.ifBlank { stringResource(R.string.default_alarm_name) }
        ?: stringResource(R.string.default_alarm_name)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArrivalAlertBadge(text = badgeText)

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = titleText,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            TargetLocationCard(locationName = displayLocationName)

            Spacer(modifier = Modifier.weight(1f))

            PulsatingRadarEmblem(icon = triggerIcon)

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    StatusIndicator(
                        icon = if (isSoundOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        label = stringResource(
                            if (isSoundOn) R.string.trigger_sound_on else R.string.trigger_sound_off
                        ),
                        isActive = isSoundOn,
                        onClick = {
                            isSoundOn = !isSoundOn
                            val intent = Intent(context, LocationForegroundService::class.java).apply {
                                action = LocationForegroundService.ACTION_TOGGLE_SOUND
                            }
                            context.startService(intent)
                        }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    StatusIndicator(
                        icon = Icons.Default.Vibration,
                        label = stringResource(
                            if (isVibrationOn) R.string.trigger_vibration_on else R.string.trigger_vibration_off
                        ),
                        isActive = isVibrationOn,
                        onClick = {
                            isVibrationOn = !isVibrationOn
                            val intent = Intent(context, LocationForegroundService::class.java).apply {
                                action = LocationForegroundService.ACTION_TOGGLE_VIBRATION
                            }
                            context.startService(intent)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            SlideToStopControl(
                onStop = {
                    val stopIntent = Intent(context, LocationForegroundService::class.java).apply {
                        action = LocationForegroundService.ACTION_STOP_ALARM
                    }
                    context.startService(stopIntent)
                    onNavigateBack()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val intent = Intent(context, LocationForegroundService::class.java).apply {
                        action = LocationForegroundService.ACTION_SNOOZE
                        putExtra(LocationForegroundService.EXTRA_ALARM_ID, alarmId)
                    }
                    context.startService(intent)
                    onNavigateBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    text = stringResource(R.string.snooze_with_duration, snoozeDuration),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
