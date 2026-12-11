package com.hehe.planduh.domain.reminder.model

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderLogTest {
    private fun request(key: String) = ReminderRequest(key, LocalDateTime.of(2026, 11, 19, 10, 0), "t", "x", isAlarm = false)

    @Test
    fun `refId of a task key is the task id`() {
        assertEquals(12, request("task:12:deadline:notif").refId)
    }

    @Test
    fun `refId of a schedule key is the schedule id`() {
        assertEquals(3, request("schedule:3:2026-11-19:start:alarm").refId)
    }

    @Test
    fun `refId is null when the key carries no id`() {
        assertNull(request("weird").refId)
        assertNull(request("task:abc:deadline:notif").refId)
    }
}
