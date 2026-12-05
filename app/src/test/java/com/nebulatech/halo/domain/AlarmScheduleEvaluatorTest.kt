package com.nebulatech.halo.domain

import com.nebulatech.halo.domain.model.Alarm
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class AlarmScheduleEvaluatorTest {

    private fun sampleAlarm(
        daysOfWeek: List<Int> = emptyList(),
        isRecurring: Boolean = false,
        startHour: Int? = null,
        startMinute: Int? = null,
        endHour: Int? = null,
        endMinute: Int? = null,
    ) = Alarm(
        id = 1L,
        latitude = 6.9271,
        longitude = 79.8612,
        radius = 500.0,
        name = "Test Alarm",
        daysOfWeek = daysOfWeek,
        isRecurring = isRecurring,
        startTimeHour = startHour,
        startTimeMinute = startMinute,
        endTimeHour = endHour,
        endTimeMinute = endMinute,
    )

    private fun calendarAt(dayOfWeek: Int, hour: Int, minute: Int): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, dayOfWeek)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    @Test
    fun `alarm with no schedule always matches`() {
        val alarm = sampleAlarm()
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.MONDAY, 3, 15)))
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.SUNDAY, 23, 59)))
    }

    @Test
    fun `day of week filter matches configured days only`() {
        val alarm = sampleAlarm(daysOfWeek = listOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.FRIDAY))
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.MONDAY, 10, 0)))
        assertFalse(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.TUESDAY, 10, 0)))
    }

    @Test
    fun `daytime window includes boundaries and excludes outside times`() {
        val alarm = sampleAlarm(startHour = 8, startMinute = 30, endHour = 17, endMinute = 0)
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.MONDAY, 8, 30)))
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.MONDAY, 12, 0)))
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.MONDAY, 17, 0)))
        assertFalse(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.MONDAY, 8, 29)))
        assertFalse(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.MONDAY, 17, 1)))
    }

    @Test
    fun `overnight window handles late night early morning and daytime`() {
        val alarm = sampleAlarm(startHour = 22, startMinute = 0, endHour = 6, endMinute = 30)
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.MONDAY, 22, 0)))
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.MONDAY, 23, 45)))
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.TUESDAY, 2, 15)))
        assertTrue(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.TUESDAY, 6, 30)))
        assertFalse(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.TUESDAY, 6, 31)))
        assertFalse(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.TUESDAY, 15, 0)))
        assertFalse(AlarmScheduleEvaluator.isWithinSchedule(alarm, calendarAt(Calendar.TUESDAY, 21, 59)))
    }

    @Test
    fun `shouldDisableAfterTrigger returns true for one-time alarms and false for recurring alarms`() {
        assertTrue(AlarmScheduleEvaluator.shouldDisableAfterTrigger(sampleAlarm(daysOfWeek = emptyList(), isRecurring = false)))
        assertFalse(AlarmScheduleEvaluator.shouldDisableAfterTrigger(sampleAlarm(daysOfWeek = listOf(Calendar.MONDAY))))
        assertFalse(AlarmScheduleEvaluator.shouldDisableAfterTrigger(sampleAlarm(daysOfWeek = emptyList(), isRecurring = true)))
    }
}
