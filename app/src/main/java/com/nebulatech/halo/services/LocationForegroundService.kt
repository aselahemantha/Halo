package com.nebulatech.halo.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.nebulatech.halo.MainActivity
import com.nebulatech.halo.R
import com.nebulatech.halo.domain.AlarmScheduleEvaluator
import com.nebulatech.halo.domain.model.Alarm
import com.nebulatech.halo.domain.model.AlarmHistory
import com.nebulatech.halo.domain.repository.AlarmRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@AndroidEntryPoint
class LocationForegroundService : Service() {

    @Inject
    lateinit var alarmRepository: AlarmRepository

    @Inject
    lateinit var userPreferencesRepository: com.nebulatech.halo.data.repository.UserPreferencesRepository

    @Inject
    lateinit var geofenceManager: com.nebulatech.halo.domain.GeofenceManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var notificationManager: NotificationManager
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private val recentlyTriggeredAlarms: MutableSet<Long> = ConcurrentHashMap.newKeySet()
    private var autoTimeoutJob: Job? = null

    @Volatile
    private var isAlarmRinging: Boolean = false

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }

    private fun buildPlaceholderNotification(): android.app.Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notif_app_active))
            .setContentText(getString(R.string.notif_app_monitoring))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TRIGGER_ALARM -> {
                if (!isAlarmRinging) {
                    startForeground(NOTIFICATION_ID, buildPlaceholderNotification())
                }
                val alarmIds = intent.getStringArrayListExtra(EXTRA_ALARM_IDS)
                    ?.takeIf { it.isNotEmpty() }
                    ?: listOfNotNull(intent.getStringExtra(EXTRA_ALARM_ID))

                if (alarmIds.isEmpty()) {
                    if (!isAlarmRinging) {
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                    return START_NOT_STICKY
                }

                serviceScope.launch {
                    val eligibleAlarms = alarmIds
                        .mapNotNull { id -> id.toLongOrNull()?.let { alarmRepository.getAlarmById(it) } }
                        .filter { alarm ->
                            alarm.isEnabled &&
                                !recentlyTriggeredAlarms.contains(alarm.id) &&
                                AlarmScheduleEvaluator.isWithinSchedule(alarm)
                        }

                    if (eligibleAlarms.isEmpty()) {
                        Log.d("LocationService", "No eligible alarms for trigger (cooldown/schedule/disabled).")
                        if (!isAlarmRinging) {
                            stopForeground(STOP_FOREGROUND_REMOVE)
                            stopSelf()
                        }
                        return@launch
                    }

                    triggerAlarm(eligibleAlarms.first(), isSnooze = false)

                    for (extraAlarm in eligibleAlarms.drop(1)) {
                        recordCooldown(extraAlarm.id)
                        alarmRepository.insertAlarmHistory(
                            AlarmHistory(
                                alarmId = extraAlarm.id,
                                alarmName = extraAlarm.name,
                                triggerTime = System.currentTimeMillis(),
                                latitude = extraAlarm.latitude,
                                longitude = extraAlarm.longitude
                            )
                        )
                        if (AlarmScheduleEvaluator.shouldDisableAfterTrigger(extraAlarm)) {
                            alarmRepository.updateAlarm(extraAlarm.copy(isEnabled = false))
                            try {
                                geofenceManager.removeGeofence(extraAlarm.id)
                            } catch (e: Exception) {
                                Log.w("LocationService", "Failed to remove geofence for ${extraAlarm.id}", e)
                            }
                        }
                    }
                }
            }
            ACTION_SNOOZE_TRIGGER -> {
                if (!isAlarmRinging) {
                    startForeground(NOTIFICATION_ID, buildPlaceholderNotification())
                }
                val alarmId = intent.getStringExtra(EXTRA_ALARM_ID)
                serviceScope.launch {
                    val alarm = alarmId?.toLongOrNull()?.let { alarmRepository.getAlarmById(it) }
                    if (alarm != null) {
                        triggerAlarm(alarm, isSnooze = true)
                    } else if (!isAlarmRinging) {
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }
            }
            ACTION_STOP_ALARM -> {
                isAlarmRinging = false
                autoTimeoutJob?.cancel()
                stopAlarmFeedback()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_SNOOZE -> {
                val alarmId = intent.getStringExtra(EXTRA_ALARM_ID)
                isAlarmRinging = false
                autoTimeoutJob?.cancel()
                stopAlarmFeedback()
                serviceScope.launch {
                    try {
                        if (alarmId != null) {
                            scheduleSnoozeAlarm(alarmId)
                        }
                    } finally {
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }
            }
            ACTION_TOGGLE_SOUND -> {
                toggleSound()
            }
            ACTION_TOGGLE_VIBRATION -> {
                toggleVibration()
            }
        }
        return START_NOT_STICKY
    }

    private fun recordCooldown(alarmId: Long) {
        recentlyTriggeredAlarms.add(alarmId)
        serviceScope.launch {
            delay(ALARM_COOLDOWN_MILLIS)
            recentlyTriggeredAlarms.remove(alarmId)
        }
    }

    private suspend fun triggerAlarm(alarm: Alarm, isSnooze: Boolean) {
        isAlarmRinging = true

        if (!isSnooze) {
            recordCooldown(alarm.id)
        }

        Log.d("LocationService", "Triggering alarm: ${alarm.name} (snooze=$isSnooze)")
        val alarmName = alarm.name.ifBlank { getString(R.string.notif_location_reached) }

        // Full Screen Intent — use alarm ID as request code to avoid collisions
        val fullScreenIntent = Intent(this@LocationForegroundService, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "trigger_screen")
            putExtra("alarm_id", alarm.id.toString())
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this@LocationForegroundService,
            REQUEST_CODE_FULLSCREEN_BASE + alarm.id.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Stop intent — use a distinct fixed request code
        val stopIntent = Intent(this@LocationForegroundService, LocationForegroundService::class.java).apply {
            action = ACTION_STOP_ALARM
        }
        val stopPendingIntent = PendingIntent.getService(
            this@LocationForegroundService,
            REQUEST_CODE_STOP,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this@LocationForegroundService, CHANNEL_ID)
            .setContentTitle(alarmName)
            .setContentText(getString(R.string.notif_destination_reached))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(0, getString(R.string.notif_end_alarm), stopPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)

        val canUseFullScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            notificationManager.canUseFullScreenIntent()
        } else {
            true
        }

        if (canUseFullScreen) {
            notificationBuilder.setFullScreenIntent(fullScreenPendingIntent, true)
        }

        val notification = notificationBuilder.build()
        startForeground(NOTIFICATION_ID, notification)

        // Explicitly start the activity for popup
        try {
            startActivity(fullScreenIntent)
        } catch (e: Exception) {
            Log.w("LocationService", "Could not start trigger activity", e)
        }

        // Determine sound to play
        val soundUri = if (!alarm.soundUri.isNullOrEmpty()) {
            android.net.Uri.parse(alarm.soundUri)
        } else {
            val (globalUriString, _) = userPreferencesRepository.alarmSound.first()
            if (globalUriString.isNotEmpty()) android.net.Uri.parse(globalUriString)
            else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        }

        if (!isSnooze) {
            val history = AlarmHistory(
                alarmId = alarm.id,
                alarmName = alarm.name,
                triggerTime = System.currentTimeMillis(),
                latitude = alarm.latitude,
                longitude = alarm.longitude
            )
            alarmRepository.insertAlarmHistory(history)

            if (AlarmScheduleEvaluator.shouldDisableAfterTrigger(alarm)) {
                val updatedAlarm = alarm.copy(isEnabled = false)
                alarmRepository.updateAlarm(updatedAlarm)
                try {
                    geofenceManager.removeGeofence(alarm.id)
                } catch (e: Exception) {
                    Log.w("LocationService", "Failed to remove geofence for ${alarm.id}", e)
                }
            }
        }

        playAlarmSound(soundUri)
        vibrate()

        // Auto-timeout: stop sound and vibration after 5 minutes to prevent battery drain
        autoTimeoutJob?.cancel()
        autoTimeoutJob = serviceScope.launch {
            delay(ALARM_AUTO_TIMEOUT_MILLIS)
            Log.d("LocationService", "Auto-timeout reached, stopping alarm feedback")
            isAlarmRinging = false
            stopAlarmFeedback()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun playAlarmSound(alert: android.net.Uri) {
        try {
            mediaPlayer?.let { existing ->
                if (existing.isPlaying) {
                    existing.stop()
                }
                existing.release()
            }
            mediaPlayer = MediaPlayer().apply {
                setDataSource(applicationContext, alert)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun vibrate() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 500, 1000), 0)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(longArrayOf(0, 500, 1000), 0)
        }
    }

    private suspend fun scheduleSnoozeAlarm(alarmId: String) {
        val snoozeMinutes = userPreferencesRepository.snoozeDuration.first()
        val triggerTime = System.currentTimeMillis() + snoozeMinutes * 60_000L

        alarmId.toLongOrNull()?.let { recentlyTriggeredAlarms.remove(it) }

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val intent = Intent(this@LocationForegroundService, com.nebulatech.halo.receivers.SnoozeReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
        }
        val requestCode = REQUEST_CODE_SNOOZE_BASE + (alarmId.toLongOrNull()?.toInt() ?: alarmId.hashCode())
        val pendingIntent = PendingIntent.getBroadcast(
            this@LocationForegroundService,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    android.app.AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    android.app.AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                android.app.AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }
    }

    private fun toggleSound() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        } else {
            mediaPlayer?.start()
        }
    }

    private fun toggleVibration() {
        // Checking if vibrating is tricky without tracking state manually since vibrate() is fire-and-forget mostly
        // Simple toggle: if null, start. If exists, cancel.
        if (vibrator != null) {
             vibrator?.cancel()
             vibrator = null
        } else {
            vibrate()
        }
    }

    private fun stopAlarmFeedback() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaPlayer = null
        }
        vibrator?.cancel()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        stopAlarmFeedback()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.notif_channel_desc)
                // setSound, vibrationPattern etc
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    companion object {
        const val ALARM_COOLDOWN_MILLIS = 300_000L // 5 minutes
        const val ALARM_AUTO_TIMEOUT_MILLIS = 300_000L // 5 minutes — auto-stop sound/vibration
        const val ACTION_TRIGGER_ALARM = "ACTION_TRIGGER_ALARM"
        const val ACTION_SNOOZE_TRIGGER = "ACTION_SNOOZE_TRIGGER"
        const val ACTION_STOP_ALARM = "ACTION_STOP_ALARM"
        const val ACTION_SNOOZE = "ACTION_SNOOZE"
        const val ACTION_TOGGLE_SOUND = "ACTION_TOGGLE_SOUND"
        const val ACTION_TOGGLE_VIBRATION = "ACTION_TOGGLE_VIBRATION"
        const val EXTRA_ALARM_ID = "EXTRA_ALARM_ID"
        const val EXTRA_ALARM_IDS = "EXTRA_ALARM_IDS"
        const val CHANNEL_ID = "halo_alarm_channel"
        const val NOTIFICATION_ID = 1
        // Unique PendingIntent request codes to avoid collisions
        private const val REQUEST_CODE_FULLSCREEN_BASE = 1000
        private const val REQUEST_CODE_STOP = 2000
        private const val REQUEST_CODE_SNOOZE_BASE = 3000
    }
}
