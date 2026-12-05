package com.nebulatech.halo.ui.screens.home.widgets

import android.content.Intent
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.nebulatech.halo.R
import com.nebulatech.halo.data.repository.TravelMode
import com.nebulatech.halo.domain.EtaCalculator
import com.nebulatech.halo.domain.model.Alarm
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

enum class DragValue {
    Start,
    Center,
    End,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AlarmItem(
    alarm: Alarm,
    currentLocation: com.google.android.gms.maps.model.LatLng?,
    travelMode: TravelMode = TravelMode.WALK,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit = {},
    onDelete: () -> Unit,
) {
    var showShareDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // Swipe distance threshold
    val actionSize = 80.dp
    val actionSizePx = with(density) { actionSize.toPx() }

    val anchors =
        remember(actionSizePx) {
            DraggableAnchors {
                DragValue.Start at -actionSizePx
                DragValue.Center at 0f
                DragValue.End at actionSizePx
            }
        }

    val state =
        remember {
            AnchoredDraggableState<DragValue>(
                initialValue = DragValue.Center,
                anchors = anchors,
                positionalThreshold = { distance: Float -> distance * 0.5f },
                velocityThreshold = { with(density) { 100.dp.toPx() } },
                snapAnimationSpec = tween(),
                decayAnimationSpec =
                    androidx.compose.animation.core
                        .exponentialDecay(),
            )
        }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .anchoredDraggable(state, Orientation.Horizontal),
    ) {
        // Background - revealed on swipe
        Row(
            modifier = Modifier.matchParentSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left Background (Share)
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(24.dp))
                        .padding(start = 20.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showShareDialog = true
                        scope.launch { state.animateTo(DragValue.Center) }
                    },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.cd_share_alarm),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Right Background (Delete)
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(24.dp))
                        .padding(end = 20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDelete()
                    },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.cd_delete_alarm),
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }

        // Foreground - the actual content
        val icon =
            when (alarm.category) {
                "Home" -> Icons.Default.Home
                "Work" -> Icons.Default.Work
                "Travel" -> Icons.Default.Explore
                "Store" -> Icons.Default.ShoppingCart
                else -> Icons.Default.MyLocation
            }

        val iconColor =
            when (alarm.category) {
                "Home" -> Color(0xFFE8F5E9)
                "Work" -> Color(0xFFE3F2FD)
                "Travel" -> Color(0xFFF3E5F5)
                "Store" -> Color(0xFFE0F2F1)
                else -> Color(0xFFFFF3E0)
            }

        val iconTint =
            when (alarm.category) {
                "Home" -> Color(0xFF4CAF50)
                "Work" -> Color(0xFF2196F3)
                "Travel" -> Color(0xFF9C27B0)
                "Store" -> Color(0xFF009688)
                else -> Color(0xFFFF9800)
            }

        val formattedRadius =
            if (alarm.radius >= 1000.0) {
                stringResource(R.string.radius_format_km, alarm.radius / 1000.0)
            } else {
                stringResource(R.string.radius_format_m, alarm.radius.toInt())
            }

        val statusText =
            if (!alarm.isEnabled) {
                stringResource(R.string.status_disabled)
            } else {
                when (alarm.triggerType) {
                    "EXIT" -> stringResource(R.string.status_exit_format, formattedRadius)
                    "DWELL" -> stringResource(R.string.status_dwell_format, alarm.dwellTimeMinutes ?: 5, formattedRadius)
                    else -> stringResource(R.string.status_arrive_format, formattedRadius)
                }
            }

        val scheduleSummary = remember(alarm) { formatScheduleSummary(alarm) }

        Card(
            onClick = onEdit,
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .offset {
                        val offsetX = if (state.offset.isNaN()) 0f else state.offset
                        IntOffset(
                            x = offsetX.roundToInt(),
                            y = 0,
                        )
                    },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Icon
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .background(iconColor, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = null, tint = iconTint)
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = alarm.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Surface(
                                color = iconColor.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.padding(end = 8.dp),
                            ) {
                                Text(
                                    text = alarm.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = iconTint,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                )
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (scheduleSummary != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = scheduleSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Box {
                        IconButton(onClick = { showOverflowMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.cd_alarm_options),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_edit)) },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                onClick = {
                                    showOverflowMenu = false
                                    onEdit()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_duplicate)) },
                                leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                                onClick = {
                                    showOverflowMenu = false
                                    onDuplicate()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_share)) },
                                leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                onClick = {
                                    showOverflowMenu = false
                                    showShareDialog = true
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(R.string.menu_delete),
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    onDelete()
                                },
                            )
                        }
                    }

                    Switch(
                        checked = alarm.isEnabled,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggle(it)
                        },
                        colors =
                            SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                uncheckedBorderColor = Color.Transparent,
                            ),
                    )
                }

                // ETA Row below the main row
                if (currentLocation != null) {
                    val results = FloatArray(1)
                    android.location.Location.distanceBetween(
                        currentLocation.latitude,
                        currentLocation.longitude,
                        alarm.latitude,
                        alarm.longitude,
                        results,
                    )
                    val distanceMeters = results[0]
                    val distanceStr = EtaCalculator.formatDistance(distanceMeters)

                    val etaMinutes = EtaCalculator.estimateMinutes(distanceMeters, travelMode)
                    val etaStr =
                        if (etaMinutes > 60) {
                            stringResource(R.string.eta_hours_mins, etaMinutes / 60, etaMinutes % 60)
                        } else if (etaMinutes > 0) {
                            stringResource(R.string.eta_mins, etaMinutes)
                        } else {
                            stringResource(R.string.eta_less_than_min)
                        }

                    val etaLabel = when (travelMode) {
                        TravelMode.WALK -> stringResource(R.string.eta_walk_format, distanceStr, etaStr)
                        TravelMode.TRANSIT -> stringResource(R.string.eta_transit_format, distanceStr, etaStr)
                        TravelMode.DRIVE -> stringResource(R.string.eta_drive_format, distanceStr, etaStr)
                    }

                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    ) {
                        Text(
                            text = etaLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        if (showShareDialog) {
            val shareLink = "https://aselahemantha.github.io/Halo/alarm/?name=${android.net.Uri.encode(
                alarm.name,
            )}&lat=${alarm.latitude}&lng=${alarm.longitude}&radius=${alarm.radius}&category=${android.net.Uri.encode(alarm.category)}"
            val qrBitmap =
                remember(shareLink) {
                    com.nebulatech.halo.utils.QRCodeGenerator
                        .generate(shareLink, 800)
                }

            AlertDialog(
                onDismissRequest = { showShareDialog = false },
                title = {
                    Text(
                        text = stringResource(R.string.share_alarm_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            stringResource(R.string.share_alarm_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 16.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap,
                                contentDescription = stringResource(R.string.cd_qr_code),
                                modifier =
                                    Modifier
                                        .size(200.dp)
                                        .background(Color.White, RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                            )
                        }
                    }
                },
                confirmButton = {
                    Row {
                        TextButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        context.getString(R.string.share_alarm_message, alarm.name, shareLink)
                                    )
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, context.getString(R.string.share_alarm_title))
                                )
                            },
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.menu_share), fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(shareLink))
                                android.widget.Toast
                                    .makeText(
                                        context,
                                        context.getString(R.string.toast_link_copied),
                                        android.widget.Toast.LENGTH_SHORT,
                                    ).show()
                            },
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.copy_link_btn), fontWeight = FontWeight.Bold)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showShareDialog = false }) {
                        Text(stringResource(R.string.close_btn), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatScheduleSummary(alarm: Alarm): String? {
    val parts = mutableListOf<String>()
    if (alarm.daysOfWeek.isNotEmpty()) {
        val dayLabels = mapOf(
            Calendar.SUNDAY to "Sun",
            Calendar.MONDAY to "Mon",
            Calendar.TUESDAY to "Tue",
            Calendar.WEDNESDAY to "Wed",
            Calendar.THURSDAY to "Thu",
            Calendar.FRIDAY to "Fri",
            Calendar.SATURDAY to "Sat",
        )
        val joinedDays = alarm.daysOfWeek.mapNotNull { dayLabels[it] }.joinToString(", ")
        if (joinedDays.isNotEmpty()) parts.add(joinedDays)
    }

    val sh = alarm.startTimeHour
    val sm = alarm.startTimeMinute
    val eh = alarm.endTimeHour
    val em = alarm.endTimeMinute
    if (sh != null && sm != null && eh != null && em != null) {
        parts.add("${formatShortTime(sh, sm)}–${formatShortTime(eh, em)}")
    }
    return if (parts.isEmpty()) null else parts.joinToString(" • ")
}

private fun formatShortTime(hour: Int, minute: Int): String {
    val period = if (hour >= 12) "PM" else "AM"
    val displayHour = if (hour == 0 || hour == 12) 12 else hour % 12
    return String.format(Locale.US, "%d:%02d %s", displayHour, minute, period)
}
