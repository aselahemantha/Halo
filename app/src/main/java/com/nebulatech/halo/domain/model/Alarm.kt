package com.nebulatech.halo.domain.model

data class Alarm(
    val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val radius: Double,
    val name: String,
    val isEnabled: Boolean = true,
    val createdDate: Long = System.currentTimeMillis(),
    val soundUri: String? = null,
    val soundTitle: String? = null,
    val category: String = "General",
    val daysOfWeek: List<Int> = emptyList(), // 1=Sun, 2=Mon, ..., 7=Sat (Calendar constants)
    val startTimeHour: Int? = null,
    val startTimeMinute: Int? = null,
    val endTimeHour: Int? = null,
    val endTimeMinute: Int? = null,
    val triggerType: String = "ENTER", // ENTER, EXIT, or DWELL
    val dwellTimeMinutes: Int? = null,
    val notes: String = "",
    val isRecurring: Boolean = false,
    val headphonesOnly: Boolean = false,
    val gradualVolume: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val vibrationPattern: String = "DEFAULT",
    val volumeLevel: Int = 100
)
