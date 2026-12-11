package com.hehe.planduh.domain.reminder.logic

import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.model.TaskStatus
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AttentionItemsTest {

    private val now = LocalDateTime.of(2026, 11, 19, 10, 0)
    private val mtk = Subject(1, 1, "Matematika")
    private val ipa = Subject(2, 1, "IPA")
    private val subjects = listOf(mtk, ipa)

    private fun task(
        id: Int,
        subjectId: Int = 1,
        deadline: LocalDateTime? = null,
        planAt: LocalDateTime? = null,
        status: TaskStatus = TaskStatus.NOT_DONE,
    ) = Task(id, subjectId, "Tugas $id", deadline = deadline, planAt = planAt, status = status)

    private fun schedule(id: Int, subjectId: Int, start: Int, end: Int, endDate: LocalDate? = null) = Schedule(
        id = id,
        subjectId = subjectId,
        dayOfWeek = DayOfWeek.WEDNESDAY,
        startTime = LocalTime.of(start, 0),
        endTime = LocalTime.of(end, 0),
        endDate = endDate,
    )

    private fun find(tasks: List<Task> = emptyList(), schedules: List<Schedule> = emptyList()) =
        findAttentionItems(now, tasks, schedules, subjects)

    @Test
    fun `an open task past its deadline is overdue`() {
        val items = find(tasks = listOf(task(1, deadline = now.minusHours(3))))
        assertEquals(1, items.size)
        assertTrue(items.single() is AttentionItem.OverdueTask)
    }

    @Test
    fun `a finished task is never listed`() {
        val items = find(tasks = listOf(task(1, deadline = now.minusDays(1), status = TaskStatus.DONE)))
        assertTrue(items.isEmpty())
    }

    @Test
    fun `a task without a deadline or with a deadline ahead is not overdue`() {
        val items = find(tasks = listOf(task(1), task(2, deadline = now.plusHours(1))))
        assertTrue(items.isEmpty())
    }

    @Test
    fun `the most overdue task comes first`() {
        val items = find(
            tasks = listOf(task(1, deadline = now.minusHours(1)), task(2, deadline = now.minusDays(2))),
        )
        assertEquals(listOf(2, 1), items.map { (it as AttentionItem.OverdueTask).task.id })
    }

    @Test
    fun `a passed work plan with a deadline still ahead is a missed plan`() {
        val items = find(tasks = listOf(task(1, deadline = now.plusDays(1), planAt = now.minusHours(2))))
        assertTrue(items.single() is AttentionItem.MissedPlan)
    }

    @Test
    fun `an overdue task is not listed again for its missed plan`() {
        val items = find(tasks = listOf(task(1, deadline = now.minusHours(1), planAt = now.minusDays(1))))
        assertEquals(1, items.size)
        assertTrue(items.single() is AttentionItem.OverdueTask)
    }

    @Test
    fun `tasks of a subject outside the active period are ignored`() {
        val items = find(tasks = listOf(task(1, subjectId = 99, deadline = now.minusDays(1))))
        assertTrue(items.isEmpty())
    }

    @Test
    fun `overlapping classes are a clash`() {
        val items = find(schedules = listOf(schedule(1, 1, 9, 11), schedule(2, 2, 10, 12)))
        val clash = items.single() as AttentionItem.ScheduleClash
        assertEquals("Matematika", clash.firstSubject.name)
        assertEquals("IPA", clash.secondSubject.name)
    }

    @Test
    fun `back-to-back classes are not a clash`() {
        assertTrue(find(schedules = listOf(schedule(1, 1, 9, 10), schedule(2, 2, 10, 11))).isEmpty())
    }

    @Test
    fun `a class that already ended its date range cannot clash`() {
        val items = find(
            schedules = listOf(schedule(1, 1, 9, 11, endDate = now.toLocalDate().minusDays(1)), schedule(2, 2, 10, 12)),
        )
        assertTrue(items.isEmpty())
    }

    @Test
    fun `order is overdue, then missed plans, then clashes`() {
        val items = find(
            tasks = listOf(
                task(2, deadline = now.plusDays(1), planAt = now.minusHours(1)),
                task(1, deadline = now.minusHours(1)),
            ),
            schedules = listOf(schedule(1, 1, 9, 11), schedule(2, 2, 10, 12)),
        )
        assertEquals(
            listOf(
                AttentionItem.OverdueTask::class,
                AttentionItem.MissedPlan::class,
                AttentionItem.ScheduleClash::class,
            ),
            items.map { it::class },
        )
    }
}
