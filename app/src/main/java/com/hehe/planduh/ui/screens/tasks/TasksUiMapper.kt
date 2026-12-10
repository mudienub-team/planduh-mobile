package com.hehe.planduh.ui.screens.tasks

import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.model.TaskStatus
import com.hehe.planduh.ui.format.taskDeadlineText
import com.hehe.planduh.ui.format.taskPlanText
import com.hehe.planduh.ui.theme.SubjectPalette
import java.time.LocalDateTime

/**
 * Maps domain tasks to the Tugas state. [now] is passed in from outside to keep it testable.
 * Only tasks of the given [subjects] (the active period) are shown. Open tasks come first, by deadline
 * (no deadline last); finished tasks go to the bottom. [query] (title search) and [subjectId] (null = all subjects)
 * are applied by [TasksUiState.visibleTasks].
 */
fun buildTasksUiState(
    now: LocalDateTime,
    tasks: List<Task>,
    subjects: List<Subject>,
    filter: TaskFilter,
    query: String = "",
    subjectId: Int? = null,
): TasksUiState {
    val subjectById = subjects.associateBy { it.id }
    val today = now.toLocalDate()

    val rows = tasks
        .filter { it.subjectId in subjectById }
        .sortedWith(compareBy<Task>({ it.status == TaskStatus.DONE }, { it.deadline == null }, { it.deadline }))
        .map { t ->
            val done = t.status == TaskStatus.DONE
            TaskUi(
                id = t.id,
                title = t.title,
                subjectId = t.subjectId,
                subjectName = subjectById.getValue(t.subjectId).name,
                color = SubjectPalette.forId(t.subjectId),
                deadlineText = taskDeadlineText(now, t.deadline),
                planText = "Rencana pengerjaan: " + (t.planAt?.let { taskPlanText(now, it) } ?: "—"),
                isDone = done,
                isDueToday = !done && t.deadline?.toLocalDate() == today,
                hasReminder = t.deadlineReminder != null || t.planReminder != null,
            )
        }
    val subjectFilters = listOf(SubjectFilterUi(null, "Semua pelajaran")) +
        subjects.map { SubjectFilterUi(it.id, it.name) }

    return TasksUiState(
        tasks = rows,
        filter = filter,
        query = query,
        // A subject that left the active period must not keep filtering the list.
        subjectId = subjectId?.takeIf { it in subjectById },
        subjectFilters = subjectFilters,
    )
}
