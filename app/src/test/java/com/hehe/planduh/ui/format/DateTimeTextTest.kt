package com.hehe.planduh.ui.format

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class DateTimeTextTest {
    private val now = LocalDateTime.of(2026, 11, 19, 10, 0)

    @Test
    fun `overdue text uses minutes, hours or days`() {
        assertEquals("Lewat 5 menit", overdueText(now, now.minusMinutes(5)))
        assertEquals("Lewat 3 jam", overdueText(now, now.minusHours(3)))
        assertEquals("Lewat 2 hari", overdueText(now, now.minusDays(2).minusHours(5)))
    }

    @Test
    fun `fired at text says today, yesterday or the date`() {
        assertEquals("Hari ini 09:55", firedAtText(now, LocalDateTime.of(2026, 11, 19, 9, 55)))
        assertEquals("Kemarin 19:00", firedAtText(now, LocalDateTime.of(2026, 11, 18, 19, 0)))
        assertEquals("12 Nov 07:30", firedAtText(now, LocalDateTime.of(2026, 11, 12, 7, 30)))
    }
}
