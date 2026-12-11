package com.hehe.planduh.domain.reminder.logic

import com.hehe.planduh.domain.schedule.logic.ScheduleConflict
import com.hehe.planduh.domain.schedule.logic.findConflicts
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.model.TaskStatus
import java.time.LocalDateTime

/** Something the student should look at right now ("Perlu Perhatian" on the notification screen). */
sealed interface AttentionItem {
    /** The deadline passed and the task is not done. */
    data class OverdueTask(val task: Task, val subject: Subject) : AttentionItem

    /** The planned work time passed, the task is not done, and its deadline is still ahead (or absent). */
    data class MissedPlan(val task: Task, val subject: Subject) : AttentionItem

    /** Two classes overlap. */
    data class ScheduleClash(
        val conflict: ScheduleConflict,
        val firstSubject: Subject,
        val secondSubject: Subject,
    ) : AttentionItem
}

/**
 * Finds what needs attention at [now], for the given subjects (the active period).
 * Order: overdue tasks (most overdue first), missed plans (oldest first), then class clashes (by day and time).
 * A task that is already overdue is not listed again for its missed plan.
 */
fun findAttentionItems(
    now: LocalDateTime,
    tasks: List<Task>,
    schedules: List<Schedule>,
    subjects: List<Subject>,
): List<AttentionItem> {
    val subjectById = subjects.associateBy { it.id }
    val open = tasks.filter { it.status == TaskStatus.NOT_DONE && it.subjectId in subjectById }

    val overdue = open
        .filter { it.deadline != null && it.deadline.isBefore(now) }
        .sortedBy { it.deadline }
    val overdueIds = overdue.map { it.id }.toSet()

    val missedPlans = open
        .filter { it.id !in overdueIds && it.planAt != null && it.planAt.isBefore(now) }
        .sortedBy { it.planAt }

    // A class whose date range already ended can no longer clash with anything.
    val today = now.toLocalDate()
    val clashes = findConflicts(
        schedules.filter { it.subjectId in subjectById && (it.endDate == null || !it.endDate.isBefore(today)) },
    )

    return buildList {
        overdue.forEach { add(AttentionItem.OverdueTask(it, subjectById.getValue(it.subjectId))) }
        missedPlans.forEach { add(AttentionItem.MissedPlan(it, subjectById.getValue(it.subjectId))) }
        clashes.forEach {
            add(
                AttentionItem.ScheduleClash(
                    conflict = it,
                    firstSubject = subjectById.getValue(it.first.subjectId),
                    secondSubject = subjectById.getValue(it.second.subjectId),
                ),
            )
        }
    }
}
