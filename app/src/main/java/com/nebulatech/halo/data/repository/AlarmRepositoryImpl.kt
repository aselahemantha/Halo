package com.nebulatech.halo.data.repository

import com.nebulatech.halo.data.local.AlarmDao
import com.nebulatech.halo.data.local.AlarmEntity
import com.nebulatech.halo.data.local.AlarmHistoryDao
import com.nebulatech.halo.data.local.AlarmHistoryEntity
import com.nebulatech.halo.data.local.SavedPlaceDao
import com.nebulatech.halo.data.local.SavedPlaceEntity
import com.nebulatech.halo.domain.model.Alarm
import com.nebulatech.halo.domain.model.AlarmHistory
import com.nebulatech.halo.domain.model.SavedPlace
import com.nebulatech.halo.domain.repository.AlarmRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AlarmRepositoryImpl(
    private val dao: AlarmDao,
    private val historyDao: AlarmHistoryDao,
    private val savedPlaceDao: SavedPlaceDao
) : AlarmRepository {

    override fun getAllAlarms(): Flow<List<Alarm>> {
        return dao.getAllAlarms().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getActiveAlarms(): Flow<List<Alarm>> {
        return dao.getActiveAlarms().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAlarmById(id: Long): Alarm? {
        return dao.getAlarmById(id)?.toDomain()
    }

    override suspend fun insertAlarm(alarm: Alarm): Long {
        return dao.insertAlarm(alarm.toEntity())
    }

    override suspend fun updateAlarm(alarm: Alarm) {
        dao.updateAlarm(alarm.toEntity())
    }

    override suspend fun deleteAlarm(alarm: Alarm) {
        dao.deleteAlarm(alarm.toEntity())
    }

    override fun getAlarmHistory(): Flow<List<AlarmHistory>> {
        return historyDao.getAllHistory().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertAlarmHistory(history: AlarmHistory) {
        historyDao.insertHistory(history.toEntity())
    }

    override suspend fun clearAlarmHistory() {
        historyDao.clearHistory()
    }

    override fun getSavedPlaces(): Flow<List<SavedPlace>> {
        return savedPlaceDao.getAllPlaces().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertSavedPlace(place: SavedPlace): Long {
        return savedPlaceDao.insertPlace(place.toEntity())
    }

    override suspend fun deleteSavedPlace(place: SavedPlace) {
        savedPlaceDao.deletePlace(place.toEntity())
    }

    private fun AlarmEntity.toDomain(): Alarm {
        return Alarm(
            id = id,
            latitude = latitude,
            longitude = longitude,
            radius = radius,
            name = name,
            isEnabled = isEnabled,
            createdDate = createdDate,
            soundUri = soundUri,
            soundTitle = soundTitle,
            category = category,
            daysOfWeek = if (daysOfWeek.isBlank()) emptyList() else daysOfWeek.split(",").mapNotNull { it.toIntOrNull() },
            startTimeHour = startTimeHour,
            startTimeMinute = startTimeMinute,
            endTimeHour = endTimeHour,
            endTimeMinute = endTimeMinute,
            triggerType = triggerType,
            dwellTimeMinutes = dwellTimeMinutes,
            notes = notes,
            isRecurring = isRecurring,
            headphonesOnly = headphonesOnly,
            gradualVolume = gradualVolume,
            vibrationEnabled = vibrationEnabled,
            vibrationPattern = vibrationPattern,
            volumeLevel = volumeLevel
        )
    }

    private fun Alarm.toEntity(): AlarmEntity {
        return AlarmEntity(
            id = id,
            latitude = latitude,
            longitude = longitude,
            radius = radius,
            name = name,
            isEnabled = isEnabled,
            createdDate = createdDate,
            soundUri = soundUri,
            soundTitle = soundTitle,
            category = category,
            daysOfWeek = daysOfWeek.joinToString(","),
            startTimeHour = startTimeHour,
            startTimeMinute = startTimeMinute,
            endTimeHour = endTimeHour,
            endTimeMinute = endTimeMinute,
            triggerType = triggerType,
            dwellTimeMinutes = dwellTimeMinutes,
            notes = notes,
            isRecurring = isRecurring,
            headphonesOnly = headphonesOnly,
            gradualVolume = gradualVolume,
            vibrationEnabled = vibrationEnabled,
            vibrationPattern = vibrationPattern,
            volumeLevel = volumeLevel
        )
    }

    private fun AlarmHistoryEntity.toDomain(): AlarmHistory {
        return AlarmHistory(
            id = id,
            alarmId = alarmId,
            alarmName = alarmName,
            triggerTime = triggerTime,
            latitude = latitude,
            longitude = longitude,
            triggerType = triggerType,
            radius = radius
        )
    }

    private fun AlarmHistory.toEntity(): AlarmHistoryEntity {
        return AlarmHistoryEntity(
            id = id,
            alarmId = alarmId,
            alarmName = alarmName,
            triggerTime = triggerTime,
            latitude = latitude,
            longitude = longitude,
            triggerType = triggerType,
            radius = radius
        )
    }

    private fun SavedPlaceEntity.toDomain(): SavedPlace {
        return SavedPlace(
            id = id,
            name = name,
            latitude = latitude,
            longitude = longitude,
            category = category,
            createdDate = createdDate
        )
    }

    private fun SavedPlace.toEntity(): SavedPlaceEntity {
        return SavedPlaceEntity(
            id = id,
            name = name,
            latitude = latitude,
            longitude = longitude,
            category = category,
            createdDate = createdDate
        )
    }
}
