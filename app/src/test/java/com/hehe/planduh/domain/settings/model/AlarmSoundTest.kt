package com.hehe.planduh.domain.settings.model

import com.hehe.planduh.domain.reminder.model.ReminderSource
import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmSoundTest {
    @Test
    fun storedValueRoundTrips() {
        val sounds = listOf(
            AlarmSound.SystemDefault,
            AlarmSound.Silent,
            AlarmSound.Custom("content://media/internal/audio/media/42"),
        )
        sounds.forEach { assertEquals(it, alarmSoundFromStored(it.toStoredValue())) }
    }

    @Test
    fun missingOrBrokenValueFallsBackToDefault() {
        assertEquals(AlarmSound.SystemDefault, alarmSoundFromStored(null))
        assertEquals(AlarmSound.SystemDefault, alarmSoundFromStored("uri:"))
        assertEquals(AlarmSound.SystemDefault, alarmSoundFromStored("something else"))
    }

    @Test
    fun taskAndScheduleUseTheirOwnSound() {
        val settings = AppSettings(
            taskAlarmSound = AlarmSound.Silent,
            scheduleAlarmSound = AlarmSound.Custom("content://x"),
        )
        assertEquals(AlarmSound.Silent, settings.alarmSoundFor(ReminderSource.TASK))
        assertEquals(AlarmSound.Custom("content://x"), settings.alarmSoundFor(ReminderSource.SCHEDULE))
    }
}
