package com.hehe.planduh.ui.screens.notifications

import com.hehe.planduh.domain.reminder.logic.AttentionItem
import com.hehe.planduh.domain.reminder.logic.findAttentionItems
import com.hehe.planduh.domain.reminder.model.ReminderLog
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.ui.format.displayName
import com.hehe.planduh.ui.format.firedAtText
import com.hehe.planduh.ui.format.overdueText
import com.hehe.planduh.ui.format.taskPlanText
import com.hehe.planduh.ui.format.timeSpanText
import java.time.LocalDateTime

/**
 * Maps tasks, schedules and the reminder history to the notification screen. [now] is passed in to keep it testable.
 * [subjects] are the subjects of the active period: only those produce "Perlu Perhatian" entries.
 */
fun buildNotificationsUiState(
    now: LocalDateTime,
    tasks: List<Task>,
    schedules: List<Schedule>,
    subjects: List<Subject>,
    logs: List<ReminderLog>,
): NotificationsUiState {
    val attention = findAttentionItems(now, tasks, schedules, subjects).map { item ->
        when (item) {
            is AttentionItem.OverdueTask -> AttentionUi(
                key = "overdue:${item.task.id}",
                kind = AttentionKind.Overdue,
                title = item.task.title,
                detail = "${overdueText(now, item.task.deadline!!)} · ${item.subject.name}",
                target = NotificationTarget.Task(item.task.id),
            )
            is AttentionItem.MissedPlan -> AttentionUi(
                key = "plan:${item.task.id}",
                kind = AttentionKind.MissedPlan,
                title = item.task.title,
                detail = "Rencana pengerjaan ${taskPlanText(now, item.task.planAt!!)} terlewat · ${item.subject.name}",
                target = NotificationTarget.Task(item.task.id),
            )
            is AttentionItem.ScheduleClash -> AttentionUi(
                key = "clash:${item.conflict.first.id}:${item.conflict.second.id}",
                kind = AttentionKind.Clash,
                title = "${item.firstSubject.name} bentrok dengan ${item.secondSubject.name}",
                detail = "${item.conflict.day.displayName()}, " +
                    timeSpanText(item.conflict.overlapStart, item.conflict.overlapEnd),
                target = NotificationTarget.Schedule(item.conflict.first.id),
            )
        }
    }

    val taskIds = tasks.map { it.id }.toSet()
    val scheduleIds = schedules.map { it.id }.toSet()
    val history = logs.map { log ->
        ReminderHistoryUi(
            id = log.id,
            title = log.title,
            detail = log.body,
            timeText = firedAtText(now, log.firedAt),
            source = log.source,
            isAlarm = log.isAlarm,
            isRead = log.isRead,
            // A deleted task or schedule has no edit form to open.
            target = log.refId?.let { id ->
                when (log.source) {
                    ReminderSource.TASK -> if (id in taskIds) NotificationTarget.Task(id) else null
                    ReminderSource.SCHEDULE -> if (id in scheduleIds) NotificationTarget.Schedule(id) else null
                }
            },
        )
    }

    return NotificationsUiState(attention = attention, history = history)
}
