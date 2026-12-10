package com.hehe.planduh.domain.reminder.notification

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationStatusTest {
    @Test
    fun everythingOnMeansAlarmsAvailable() {
        assertTrue(NotificationStatus.Enabled.alarmsAvailable)
        assertTrue(NotificationStatus.Enabled.isFullyEnabled)
    }

    @Test
    fun appLevelOffMeansNoAlarms() {
        assertFalse(NotificationStatus.Enabled.copy(appEnabled = false).alarmsAvailable)
    }

    @Test
    fun alarmChannelOffMeansNoAlarms() {
        assertFalse(NotificationStatus.Enabled.copy(alarmChannelEnabled = false).alarmsAvailable)
    }

    @Test
    fun reminderChannelOffKeepsAlarmsButIsNotFullyEnabled() {
        val status = NotificationStatus.Enabled.copy(reminderChannelEnabled = false)
        assertTrue(status.alarmsAvailable)
        assertFalse(status.isFullyEnabled)
    }
}
