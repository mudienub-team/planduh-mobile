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

/** State of the Tugas screen. The three counters and the visible list are derived from [tasks]. */
data class TasksUiState(
    val tasks: List<TaskUi>,
    val filter: TaskFilter = TaskFilter.All,
) {
    val activeCount: Int get() = tasks.count { !it.isDone }
    val todayCount: Int get() = tasks.count { !it.isDone && it.isDueToday }
    val doneCount: Int get() = tasks.count { it.isDone }

    val visibleTasks: List<TaskUi>
        get() = when (filter) {
            TaskFilter.All -> tasks
            TaskFilter.NotDone -> tasks.filter { !it.isDone }
            TaskFilter.Done -> tasks.filter { it.isDone }
        }
}
