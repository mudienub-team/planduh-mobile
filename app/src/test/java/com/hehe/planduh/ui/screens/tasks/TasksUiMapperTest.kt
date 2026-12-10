package com.hehe.planduh.ui.screens.tasks

import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.model.TaskStatus
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class TasksUiMapperTest {

    private val now = LocalDateTime.of(2026, 11, 19, 10, 0)
    private val subjects = listOf(Subject(1, 1, "Matematika"), Subject(2, 1, "IPA"))
    private val tasks = listOf(
        Task(1, 1, "Latihan Soal Bab 4", status = TaskStatus.NOT_DONE),
        Task(2, 2, "Laporan Praktikum", status = TaskStatus.NOT_DONE),
        Task(3, 2, "Latihan Soal Fisika", status = TaskStatus.DONE),
        Task(4, 99, "Tugas period lain", status = TaskStatus.NOT_DONE),
    )

    private fun build(
        filter: TaskFilter = TaskFilter.All,
        query: String = "",
        subjectId: Int? = null,
    ) = buildTasksUiState(now, tasks, subjects, filter, query, subjectId)

    private fun TasksUiState.visibleIds() = visibleTasks.map { it.id }.toSet()

    @Test
    fun `no query and no subject shows every task of the active period`() {
        assertEquals(setOf(1, 2, 3), build().visibleIds())
    }

    @Test
    fun `search matches the title, ignoring case and surrounding spaces`() {
        assertEquals(setOf(1, 3), build(query = "  latihan SOAL ").visibleIds())
    }

    @Test
    fun `search does not match the subject name`() {
        assertEquals(emptySet<Int>(), build(query = "Matematika").visibleIds())
    }

    @Test
    fun `subject filter keeps only that subject`() {
        assertEquals(setOf(2, 3), build(subjectId = 2).visibleIds())
    }

    @Test
    fun `search, subject and status filters combine`() {
        assertEquals(setOf(3), build(filter = TaskFilter.Done, query = "latihan", subjectId = 2).visibleIds())
    }

    @Test
    fun `counters ignore the search text and the subject filter`() {
        val state = build(query = "laporan", subjectId = 2)
        assertEquals(2, state.activeCount)
        assertEquals(1, state.doneCount)
    }

    @Test
    fun `a subject outside the active period is dropped from the filter`() {
        assertEquals(null, build(subjectId = 99).subjectId)
    }

    @Test
    fun `subject chips list all subjects after the all chip`() {
        assertEquals(
            listOf(null, 1, 2),
            build().subjectFilters.map { it.subjectId },
        )
    }
}
