package com.hehe.planduh.domain.reminder.logic

import com.hehe.planduh.domain.reminder.model.ReminderOffset
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.domain.reminder.model.ReminderUnit
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.model.TaskStatus
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderPlannerTest {
    // Monday 2026-12-07 06:00
    private val now = LocalDateTime.of(2026, 12, 7, 6, 0)
    private val subjects = listOf(Subject(id = 1, periodId = 1, name = "MTK"))

    private fun task(
        deadline: LocalDateTime? = LocalDateTime.of(2026, 12, 8, 10, 0),
        planAt: LocalDateTime? = null,
        status: TaskStatus = TaskStatus.NOT_DONE,
        deadlineReminder: ReminderOffset? = null,
        planReminder: ReminderOffset? = null,
    ) = Task(
        id = 1, subjectId = 1, title = "PR Bab 3", status = status, deadline = deadline, planAt = planAt,
        deadlineReminder = deadlineReminder, planReminder = planReminder,
    )

    private fun schedule(
        beforeStart: Boolean = false,
        atEnd: Boolean = false,
        start: LocalTime = LocalTime.of(7, 0),
    ) = Schedule(
        id = 1, subjectId = 1, dayOfWeek = DayOfWeek.MONDAY, startTime = start, endTime = start.plusMinutes(90),
        room = "Ruang 08", reminderBeforeStart = beforeStart, reminderAtEnd = atEnd,
    )

    private fun plan(tasks: List<Task> = emptyList(), schedules: List<Schedule> = emptyList(), at: LocalDateTime = now) =
        planReminders(tasks, schedules, subjects, at)

    @Test
    fun taskGetsNotificationFiveMinutesBeforeDeadline() {
        val result = plan(tasks = listOf(task()))
        assertEquals(1, result.size)
        assertEquals(LocalDateTime.of(2026, 12, 8, 9, 55), result.single().triggerAt)
        assertEquals(false, result.single().isAlarm)
    }

    @Test
    fun planNotificationOnlyWhenPlanIsFilledIn() {
        assertEquals(1, plan(tasks = listOf(task(planAt = null))).size)
        val withPlan = plan(tasks = listOf(task(planAt = LocalDateTime.of(2026, 12, 7, 19, 0))))
        assertEquals(2, withPlan.size)
        assertTrue(withPlan.any { it.triggerAt == LocalDateTime.of(2026, 12, 7, 18, 55) })
    }

    @Test
    fun doneTasksAndUnknownSubjectsGiveNothing() {
        assertTrue(plan(tasks = listOf(task(status = TaskStatus.DONE))).isEmpty())
        assertTrue(planReminders(listOf(task()), emptyList(), emptyList(), now).isEmpty())
    }

    @Test
    fun reminderSwitchBecomesAnAlarmAtItsOffset() {
        val result = plan(tasks = listOf(task(deadlineReminder = ReminderOffset(2, ReminderUnit.HOUR))))
        val alarm = result.single { it.isAlarm }
        assertEquals(LocalDateTime.of(2026, 12, 8, 8, 0), alarm.triggerAt)
        assertEquals(2, result.size) // the 5-minute notification stays
    }

    @Test
    fun alarmReplacesNotificationAtTheSameMinute() {
        val result = plan(tasks = listOf(task(deadlineReminder = ReminderOffset(5, ReminderUnit.MINUTE))))
        assertEquals(1, result.size)
        assertTrue(result.single().isAlarm)
    }

    @Test
    fun pastReminderIsSkipped() {
        val late = LocalDateTime.of(2026, 12, 8, 9, 58)
        assertTrue(plan(tasks = listOf(task()), at = late).isEmpty())
    }

    @Test
    fun scheduleNotifiesFiveMinutesBeforeStartToday() {
        val result = plan(schedules = listOf(schedule()))
        // 06:00 now, class at 07:00 today and again next Monday.
        assertEquals(listOf(LocalDateTime.of(2026, 12, 7, 6, 55), LocalDateTime.of(2026, 12, 14, 6, 55)), result.map { it.triggerAt })
    }

    @Test
    fun scheduleThatAlreadyStartedMovesToNextWeek() {
        val result = plan(schedules = listOf(schedule()), at = LocalDateTime.of(2026, 12, 7, 6, 56))
        assertEquals(listOf(LocalDateTime.of(2026, 12, 14, 6, 55)), result.map { it.triggerAt })
    }

    @Test
    fun scheduleSwitchesGiveAlarms() {
        val result = plan(schedules = listOf(schedule(beforeStart = true, atEnd = true))).filter { it.triggerAt.dayOfMonth == 7 }
        assertEquals(3, result.size)
        assertEquals(2, result.count { it.isAlarm })
        assertTrue(result.any { it.isAlarm && it.triggerAt == LocalDateTime.of(2026, 12, 7, 6, 50) })
        assertTrue(result.any { it.isAlarm && it.triggerAt == LocalDateTime.of(2026, 12, 7, 8, 30) })
    }

    @Test
    fun dateRangeLimitsTheSchedule() {
        val ended = schedule().copy(endDate = java.time.LocalDate.of(2026, 12, 6))
        assertTrue(plan(schedules = listOf(ended)).isEmpty())
        val notYet = schedule().copy(startDate = java.time.LocalDate.of(2027, 1, 4))
        assertEquals(LocalDateTime.of(2027, 1, 4, 6, 55), plan(schedules = listOf(notYet)).first().triggerAt)
    }

    @Test
    fun keysAreStableAndUnique() {
        val first = plan(tasks = listOf(task(planAt = LocalDateTime.of(2026, 12, 7, 19, 0))), schedules = listOf(schedule()))
        val again = plan(tasks = listOf(task(planAt = LocalDateTime.of(2026, 12, 7, 19, 0))), schedules = listOf(schedule()))
        assertEquals(first.map { it.key }, again.map { it.key })
        assertEquals(first.size, first.map { it.key }.toSet().size)
        assertNull(first.firstOrNull { it.title.isBlank() })
    }

    @Test
    fun remindersCarryTheirSource() {
        assertEquals(ReminderSource.TASK, plan(tasks = listOf(task())).single().source)
        val schedule = plan(schedules = listOf(schedule(beforeStart = true)))
        assertTrue(schedule.isNotEmpty() && schedule.all { it.source == ReminderSource.SCHEDULE })
    }
}
