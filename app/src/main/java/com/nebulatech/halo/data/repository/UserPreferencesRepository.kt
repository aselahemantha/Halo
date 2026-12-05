package com.nebulatech.halo.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val THEME_KEY = stringPreferencesKey("app_theme")
    private val ALARM_SOUND_URI_KEY = stringPreferencesKey("alarm_sound_uri")
    private val ALARM_SOUND_TITLE_KEY = stringPreferencesKey("alarm_sound_title")
    private val IS_FIRST_LAUNCH_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("is_first_launch")
    private val LAST_PROMPTED_VERSION_KEY = androidx.datastore.preferences.core.intPreferencesKey("last_prompted_version")
    private val DYNAMIC_COLOR_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("is_dynamic_color")
    private val SNOOZE_DURATION_KEY = androidx.datastore.preferences.core.intPreferencesKey("snooze_duration")
    private val ALL_PAUSED_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("all_alarms_paused")
    private val TRAVEL_MODE_KEY = stringPreferencesKey("travel_mode")

    val appTheme: Flow<AppTheme> = context.dataStore.data
        .map { preferences ->
            val themeName = preferences[THEME_KEY] ?: AppTheme.SYSTEM.name
            try {
                AppTheme.valueOf(themeName)
            } catch (e: IllegalArgumentException) {
                AppTheme.SYSTEM
            }
        }

    val dynamicColor: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[DYNAMIC_COLOR_KEY] ?: false
        }

    val snoozeDuration: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[SNOOZE_DURATION_KEY] ?: 5
        }

    val isAllPaused: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[ALL_PAUSED_KEY] ?: false
        }

    val travelMode: Flow<TravelMode> = context.dataStore.data
        .map { preferences ->
            val modeName = preferences[TRAVEL_MODE_KEY] ?: TravelMode.WALK.name
            try {
                TravelMode.valueOf(modeName)
            } catch (_: IllegalArgumentException) {
                TravelMode.WALK
            }
        }

    val alarmSound: Flow<Pair<String, String>> = context.dataStore.data
        .map { preferences ->
            val uri = preferences[ALARM_SOUND_URI_KEY] ?: ""
            val title = preferences[ALARM_SOUND_TITLE_KEY] ?: "Default"
            uri to title
        }

    val isFirstLaunch: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[IS_FIRST_LAUNCH_KEY] ?: true
        }

    val lastPromptedVersionCode: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[LAST_PROMPTED_VERSION_KEY] ?: 0
        }

    suspend fun setTheme(theme: AppTheme) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = theme.name
        }
    }

    suspend fun setAlarmSound(uri: String, title: String) {
        context.dataStore.edit { preferences ->
            preferences[ALARM_SOUND_URI_KEY] = uri
            preferences[ALARM_SOUND_TITLE_KEY] = title
        }
    }

    suspend fun completeOnboarding() {
        context.dataStore.edit { preferences ->
            preferences[IS_FIRST_LAUNCH_KEY] = false
        }
    }

    suspend fun setLastPromptedVersion(version: Int) {
        context.dataStore.edit { preferences ->
            preferences[LAST_PROMPTED_VERSION_KEY] = version
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DYNAMIC_COLOR_KEY] = enabled
        }
    }

    suspend fun setSnoozeDuration(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[SNOOZE_DURATION_KEY] = minutes
        }
    }

    suspend fun setAllPaused(paused: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ALL_PAUSED_KEY] = paused
        }
    }

    suspend fun setTravelMode(mode: TravelMode) {
        context.dataStore.edit { preferences ->
            preferences[TRAVEL_MODE_KEY] = mode.name
        }
    }
}

enum class AppTheme {
    LIGHT,
    DARK,
    SYSTEM
}

enum class TravelMode(val metersPerMinute: Float) {
    WALK(83.33f),
    TRANSIT(416.67f),
    DRIVE(666.67f)
}
