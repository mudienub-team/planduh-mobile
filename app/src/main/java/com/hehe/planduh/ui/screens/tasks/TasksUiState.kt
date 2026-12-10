package com.hehe.planduh.ui.screens.tasks

import androidx.compose.runtime.Immutable
import com.hehe.planduh.ui.theme.SubjectColor

/** Filter chips above the list. */
enum class TaskFilter(val label: String) {
    All("Semua"),
    NotDone("Belum selesai"),
    Done("Selesai"),
}

/** Display-ready task row. All text is already formatted. */
@Immutable
data class TaskUi(
    val id: Int,
    val title: String,
    val subjectId: Int,
    val subjectName: String,
    val color: SubjectColor,
    /** "Deadline: Besok, 20 Nov · 19:00" */
    val deadlineText: String,
    /** "Rencana pengerjaan: Kam 16:00", or "Rencana pengerjaan: —" when there is no plan. */
    val planText: String,
    val isDone: Boolean,
    val isDueToday: Boolean,
    val hasReminder: Boolean,
)

/** One chip of the per-subject filter row. A null [subjectId] is the "Semua pelajaran" chip. */
@Immutable
data class SubjectFilterUi(val subjectId: Int?, val label: String)

/**
 * State of the Tugas screen. The three counters always cover every task; [visibleTasks] applies the status filter,
 * the subject filter and the search text on top of [tasks].
 */
data class TasksUiState(
    val tasks: List<TaskUi>,
    val filter: TaskFilter = TaskFilter.All,
    val query: String = "",
    /** Selected subject, or null for all subjects. */
    val subjectId: Int? = null,
    val subjectFilters: List<SubjectFilterUi> = listOf(SubjectFilterUi(null, "Semua pelajaran")),
) {
    val activeCount: Int get() = tasks.count { !it.isDone }
    val todayCount: Int get() = tasks.count { !it.isDone && it.isDueToday }
    val doneCount: Int get() = tasks.count { it.isDone }

    /** True when the search text, the subject filter or the status filter narrows the list. */
    val isFiltering: Boolean
        get() = query.isNotBlank() || subjectId != null || filter != TaskFilter.All

    val visibleTasks: List<TaskUi>
        get() {
            val needle = query.trim()
            return tasks.filter { task ->
                val matchesStatus = when (filter) {
                    TaskFilter.All -> true
                    TaskFilter.NotDone -> !task.isDone
                    TaskFilter.Done -> task.isDone
                }
                val matchesSubject = subjectId == null || task.subjectId == subjectId
                val matchesQuery = needle.isEmpty() || task.title.contains(needle, ignoreCase = true)
                matchesStatus && matchesSubject && matchesQuery
            }
        }
}
