package com.hehe.planduh.ui.screens.notifications

import com.hehe.planduh.domain.reminder.model.ReminderLog
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.model.TaskStatus
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationsUiMapperTest {

    private val now = LocalDateTime.of(2026, 11, 19, 10, 0)
    private val subjects = listOf(Subject(1, 1, "Matematika"), Subject(2, 1, "IPA"))
    private val tasks = listOf(Task(1, 1, "Latihan Soal", deadline = now.minusDays(2).minusHours(1), status = TaskStatus.NOT_DONE))
    private val schedules = listOf(
        Schedule(1, 1, DayOfWeek.WEDNESDAY, LocalTime.of(9, 30), LocalTime.of(11, 0)),
        Schedule(2, 2, DayOfWeek.WEDNESDAY, LocalTime.of(10, 0), LocalTime.of(11, 30)),
    )

    private fun log(id: Int, source: ReminderSource, refId: Int?, isRead: Boolean = false) = ReminderLog(
        id = id, userId = 1, reminderKey = "k$id", source = source, refId = refId,
        title = "Judul $id", body = "Isi $id", isAlarm = id % 2 == 0,
        firedAt = now.minusHours(1), isRead = isRead,
    )

    private fun build(logs: List<ReminderLog> = emptyList()) =
        buildNotificationsUiState(now, tasks, schedules, subjects, logs)

    @Test
    fun `attention entries carry readable text and a target`() {
        val attention = build().attention
        val overdue = attention.first { it.kind == AttentionKind.Overdue }
        assertEquals("Latihan Soal", overdue.title)
        assertEquals("Lewat 2 hari · Matematika", overdue.detail)
        assertEquals(NotificationTarget.Task(1), overdue.target)

        val clash = attention.first { it.kind == AttentionKind.Clash }
        assertEquals("Matematika bentrok dengan IPA", clash.title)
        assertEquals("Rabu, 10:00–11:00", clash.detail)
        assertEquals(NotificationTarget.Schedule(1), clash.target)
    }

    @Test
    fun `history keeps its order and counts unread entries`() {
        val state = build(
            listOf(
                log(1, ReminderSource.TASK, 1, isRead = true),
                log(2, ReminderSource.TASK, 1),
                log(3, ReminderSource.SCHEDULE, 2),
            ),
        )
        assertEquals(listOf(1, 2, 3), state.history.map { it.id })
        assertEquals(2, state.unreadCount)
    }

    @Test
    fun `history of a deleted task or schedule has no target`() {
        val state = build(
            listOf(
                log(1, ReminderSource.TASK, 1),
                log(2, ReminderSource.TASK, 99),
                log(3, ReminderSource.SCHEDULE, 2),
                log(4, ReminderSource.SCHEDULE, 99),
                log(5, ReminderSource.TASK, null),
            ),
        )
        assertEquals(NotificationTarget.Task(1), state.history[0].target)
        assertNull(state.history[1].target)
        assertEquals(NotificationTarget.Schedule(2), state.history[2].target)
        assertNull(state.history[3].target)
        assertNull(state.history[4].target)
    }

    @Test
    fun `history shows when it fired`() {
        assertEquals("Hari ini 09:00", build(listOf(log(1, ReminderSource.TASK, 1))).history.single().timeText)
    }
}
