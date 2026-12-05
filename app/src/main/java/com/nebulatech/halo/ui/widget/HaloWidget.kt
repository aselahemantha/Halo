package com.nebulatech.halo.ui.widget

import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.google.android.gms.location.FusedLocationProviderClient
import com.nebulatech.halo.MainActivity
import com.nebulatech.halo.R
import com.nebulatech.halo.data.local.AlarmDao
import com.nebulatech.halo.data.local.AlarmEntity
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.tasks.await
import java.util.Locale

class HaloWidget : GlanceAppWidget() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun alarmDao(): AlarmDao
        fun fusedLocationClient(): FusedLocationProviderClient
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )

        val activeAlarms: List<AlarmEntity> = try {
            entryPoint.alarmDao().getActiveAlarms().firstOrNull() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        val lastLocation: Location? = try {
            entryPoint.fusedLocationClient().lastLocation.await()
        } catch (_: SecurityException) {
            null
        } catch (_: Exception) {
            null
        }

        val nearestSummary: String? = if (activeAlarms.isNotEmpty() && lastLocation != null) {
            val nearest = activeAlarms.minByOrNull { alarm ->
                val result = FloatArray(1)
                Location.distanceBetween(
                    lastLocation.latitude,
                    lastLocation.longitude,
                    alarm.latitude,
                    alarm.longitude,
                    result
                )
                result[0]
            }
            nearest?.let { alarm ->
                val result = FloatArray(1)
                Location.distanceBetween(
                    lastLocation.latitude,
                    lastLocation.longitude,
                    alarm.latitude,
                    alarm.longitude,
                    result
                )
                val meters = result[0]
                val distStr = if (meters >= 1000f) {
                    String.format(Locale.US, "%.1f km", meters / 1000f)
                } else {
                    context.getString(R.string.eta_m_format, meters.toInt())
                }
                context.getString(R.string.widget_nearest_format, alarm.name, distStr)
            }
        } else {
            null
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            action = Intent.ACTION_VIEW
            data = Uri.parse("halo://alarm_shortcut")
        }

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.surface)
                        .padding(16.dp)
                        .cornerRadius(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = context.getString(R.string.widget_title),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            color = GlanceTheme.colors.primary,
                            fontSize = 18.sp
                        )
                    )

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    Text(
                        text = context.getString(R.string.widget_active_alarms, activeAlarms.size),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    )

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    val subtitle = nearestSummary ?: if (activeAlarms.isEmpty()) {
                        context.getString(R.string.widget_no_active)
                    } else {
                        activeAlarms.first().name
                    }

                    Text(
                        text = subtitle,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )

                    Spacer(modifier = GlanceModifier.height(12.dp))

                    Button(
                        text = context.getString(R.string.widget_add_alarm),
                        onClick = actionStartActivity(launchIntent)
                    )
                }
            }
        }
    }
}
