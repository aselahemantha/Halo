package com.nebulatech.halo.domain.repository

import com.nebulatech.halo.domain.model.Alarm
import com.nebulatech.halo.domain.model.AlarmHistory
import com.nebulatech.halo.domain.model.SavedPlace
import kotlinx.coroutines.flow.Flow

interface AlarmRepository {
    fun getAllAlarms(): Flow<List<Alarm>>
    fun getActiveAlarms(): Flow<List<Alarm>>
    suspend fun getAlarmById(id: Long): Alarm?
    suspend fun insertAlarm(alarm: Alarm): Long
    suspend fun updateAlarm(alarm: Alarm)
    suspend fun deleteAlarm(alarm: Alarm)

    fun getAlarmHistory(): Flow<List<AlarmHistory>>
    suspend fun insertAlarmHistory(history: AlarmHistory)
    suspend fun clearAlarmHistory()

    fun getSavedPlaces(): Flow<List<SavedPlace>>
    suspend fun insertSavedPlace(place: SavedPlace): Long
    suspend fun deleteSavedPlace(place: SavedPlace)
}
