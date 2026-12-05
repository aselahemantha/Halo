package com.nebulatech.halo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarm_history")
data class AlarmHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val alarmId: Long,
    val alarmName: String,
    val triggerTime: Long,
    val latitude: Double,
    val longitude: Double,
    val triggerType: String = "ENTER",
    val radius: Double = 800.0
)
