package com.nebulatech.halo.domain

import com.nebulatech.halo.domain.model.Alarm
import java.util.Calendar

/**
 * Pure policy helpers for evaluating whether an alarm is eligible to fire at a given time
 * and whether it should disable itself after triggering.
 */
object AlarmScheduleEvaluator {

    fun isWithinSchedule(
        alarm: Alarm,
        calendar: Calendar = Calendar.getInstance(),
    ): Boolean {
        val currentDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        if (alarm.daysOfWeek.isNotEmpty() && !alarm.daysOfWeek.contains(currentDayOfWeek)) {
            return false
        }

        val startHour = alarm.startTimeHour
        val startMinute = alarm.startTimeMinute
        val endHour = alarm.endTimeHour
        val endMinute = alarm.endTimeMinute
        if (startHour != null && startMinute != null && endHour != null && endMinute != null) {
            val currentMinutesSinceMidnight =
                calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
            val startMinutesSinceMidnight = startHour * 60 + startMinute
            val endMinutesSinceMidnight = endHour * 60 + endMinute

            val isWithinWindow =
                if (startMinutesSinceMidnight <= endMinutesSinceMidnight) {
                    currentMinutesSinceMidnight in startMinutesSinceMidnight..endMinutesSinceMidnight
                } else {
                    // Overnight window (e.g., 10:00 PM to 6:00 AM)
                    currentMinutesSinceMidnight >= startMinutesSinceMidnight ||
                        currentMinutesSinceMidnight <= endMinutesSinceMidnight
                }

            if (!isWithinWindow) {
                return false
            }
        }

        return true
    }

    /**
     * Recurring alarms (explicitly flagged recurring or with scheduled days of week) stay enabled
     * with their geofence registered; one-time alarms disable themselves after firing.
     */
    fun shouldDisableAfterTrigger(alarm: Alarm): Boolean =
        !(alarm.isRecurring || alarm.daysOfWeek.isNotEmpty())
}
