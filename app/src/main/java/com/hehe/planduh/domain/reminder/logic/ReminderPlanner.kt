package com.hehe.planduh.domain.reminder.logic

import com.hehe.planduh.domain.reminder.model.ReminderOffset
import com.hehe.planduh.domain.reminder.model.ReminderRequest
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.domain.reminder.model.ReminderUnit
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.schedule.model.effectiveEnd
import com.hehe.planduh.domain.schedule.model.isActiveOn
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.logic.deadlineReminderAt
import com.hehe.planduh.domain.task.logic.planReminderAt
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.model.TaskStatus
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Default notification: this many minutes before a task plan, a task deadline and a class. Always on. */
const val DEFAULT_NOTIFY_MINUTES = 5L

/** Alarm of the schedule switch "Sebelum pelajaran mulai" (the form says "10 menit sebelumnya"). */
const val SCHEDULE_ALARM_LEAD_MINUTES = 10L

/** Weekly schedules are planned for today and the coming 7 days, so the next occurrence is always known. */
private const val SCHEDULE_LOOKAHEAD_DAYS = 7L

private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")

/**
 * Everything that should still fire after [now], for the given subjects (the active period).
 *
 * Notifications (always, no switch needed):
 *  - task: [DEFAULT_NOTIFY_MINUTES] before the work plan (only when a plan is filled in) and before the deadline;
 *  - schedule: [DEFAULT_NOTIFY_MINUTES] before the class starts.
 *
 * Alarms (the existing switches):
 *  - task "Pengingat deadline" / "Pengingat rencana", at the chosen offset;
 *  - schedule "Sebelum pelajaran mulai" ([SCHEDULE_ALARM_LEAD_MINUTES] before) and "Saat pelajaran berakhir".
 *
 * An alarm replaces the notification that would fire at the very same minute. Finished tasks give nothing.
 */
fun planReminders(
    tasks: List<Task>,
    schedules: List<Schedule>,
    subjects: List<Subject>,
    now: LocalDateTime,
): List<ReminderRequest> {
    val subjectName = subjects.associate { it.id to it.name }
    return buildList {
        for (task in tasks) {
            if (task.status != TaskStatus.NOT_DONE) continue
            val subject = subjectName[task.subjectId] ?: continue
            addAll(taskReminders(task, subject, now))
        }
        for (schedule in schedules) {
            val subject = subjectName[schedule.subjectId] ?: continue
            addAll(scheduleReminders(schedule, subject, now))
        }
    }
}

private fun taskReminders(task: Task, subject: String, now: LocalDateTime): List<ReminderRequest> {
    val detail = "${task.title} · $subject"
    val out = mutableListOf<ReminderRequest>()

    fun add(part: String, at: LocalDateTime?, alarm: Boolean, title: String) {
        if (at == null || !at.isAfter(now)) return
        out += ReminderRequest(
            key = "task:${task.id}:$part:${if (alarm) "alarm" else "notif"}",
            triggerAt = at,
            title = title,
            text = detail,
            isAlarm = alarm,
            source = ReminderSource.TASK,
        )
    }

    val defaultLabel = "$DEFAULT_NOTIFY_MINUTES menit"

    // Rencana pengerjaan: only when it is filled in.
    val planNotifyAt = task.planAt?.minusMinutes(DEFAULT_NOTIFY_MINUTES)
    val planAlarmAt = task.planReminderAt
    if (planNotifyAt != planAlarmAt) add("plan", planNotifyAt, false, "Rencana pengerjaan $defaultLabel lagi")
    task.planReminder?.let { add("plan", planAlarmAt, true, "Rencana pengerjaan ${it.label()} lagi") }

    // Deadline.
    val deadlineNotifyAt = task.deadline?.minusMinutes(DEFAULT_NOTIFY_MINUTES)
    val deadlineAlarmAt = task.deadlineReminderAt
    if (deadlineNotifyAt != deadlineAlarmAt) add("deadline", deadlineNotifyAt, false, "Deadline $defaultLabel lagi")
    task.deadlineReminder?.let { add("deadline", deadlineAlarmAt, true, "Deadline ${it.label()} lagi") }

    return out
}

private fun scheduleReminders(schedule: Schedule, subject: String, now: LocalDateTime): List<ReminderRequest> {
    val out = mutableListOf<ReminderRequest>()
    val today = now.toLocalDate()
    val first = schedule.startDate?.let { maxOf(today, it) } ?: today
    val place = schedule.room?.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()

    for (offset in 0..SCHEDULE_LOOKAHEAD_DAYS) {
        val date = first.plusDays(offset)
        if (date.dayOfWeek != schedule.dayOfWeek || !schedule.isActiveOn(date)) continue
        val start = LocalDateTime.of(date, schedule.startTime)
        val end = LocalDateTime.of(date, schedule.effectiveEnd)

        fun add(part: String, at: LocalDateTime, alarm: Boolean, title: String, text: String) {
            if (!at.isAfter(now)) return
            out += ReminderRequest(
                key = "schedule:${schedule.id}:$date:$part:${if (alarm) "alarm" else "notif"}",
                triggerAt = at,
                title = title,
                text = text,
                isAlarm = alarm,
                source = ReminderSource.SCHEDULE,
            )
        }

        val startText = "${schedule.startTime.format(TIME_FORMAT)}$place"
        val notifyAt = start.minusMinutes(DEFAULT_NOTIFY_MINUTES)
        val alarmAt = start.minusMinutes(SCHEDULE_ALARM_LEAD_MINUTES)
        if (!(schedule.reminderBeforeStart && alarmAt == notifyAt)) {
            add("start", notifyAt, false, "$subject mulai $DEFAULT_NOTIFY_MINUTES menit lagi", startText)
        }
        if (schedule.reminderBeforeStart) {
            add("start", alarmAt, true, "$subject mulai $SCHEDULE_ALARM_LEAD_MINUTES menit lagi", startText)
        }
        if (schedule.reminderAtEnd) {
            add("end", end, true, "Pelajaran $subject selesai", "Selesai ${end.toLocalTime().format(TIME_FORMAT)}$place")
        }
    }
    return out
}

private fun ReminderOffset.label(): String = "$amount " + when (unit) {
    ReminderUnit.MINUTE -> "menit"
    ReminderUnit.HOUR -> "jam"
    ReminderUnit.DAY -> "hari"
}
