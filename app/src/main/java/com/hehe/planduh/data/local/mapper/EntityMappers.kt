package com.hehe.planduh.data.local.mapper

import com.hehe.planduh.data.local.entity.NoteEntity
import com.hehe.planduh.data.local.entity.PeriodEntity
import com.hehe.planduh.data.local.entity.ReminderLogEntity
import com.hehe.planduh.data.local.entity.ScheduleEntity
import com.hehe.planduh.data.local.entity.SubjectEntity
import com.hehe.planduh.data.local.entity.TaskEntity
import com.hehe.planduh.domain.note.model.Note
import com.hehe.planduh.domain.period.model.Period
import com.hehe.planduh.domain.reminder.model.ReminderLog
import com.hehe.planduh.domain.reminder.model.ReminderOffset
import com.hehe.planduh.domain.reminder.model.ReminderUnit
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.model.Task
fun PeriodEntity.toDomain() = Period(id, userId, name, academicYear, semester, isActive)
fun Period.toEntity() = PeriodEntity(id, userId, name, academicYear, semester, isActive)

fun SubjectEntity.toDomain() = Subject(id, periodId, name)
fun Subject.toEntity() = SubjectEntity(id, periodId, name)

fun ScheduleEntity.toDomain() = Schedule(
    id, subjectId, dayOfWeek, startTime, endTime, room, teacherName, startDate, endDate,
    reminderBeforeStart, reminderAtEnd,
)

fun Schedule.toEntity() = ScheduleEntity(
    id, subjectId, dayOfWeek, startTime, endTime, room, teacherName, startDate, endDate,
    reminderBeforeStart, reminderAtEnd,
)

fun TaskEntity.toDomain() = Task(
    id = id,
    subjectId = subjectId,
    title = title,
    description = description,
    givenDate = givenDate,
    deadline = deadline,
    status = status,
    planAt = planAt,
    deadlineReminder = reminderOf(deadlineReminderAmount, deadlineReminderUnit),
    planReminder = reminderOf(planReminderAmount, planReminderUnit),
)

fun Task.toEntity() = TaskEntity(
    id = id,
    subjectId = subjectId,
    title = title,
    description = description,
    givenDate = givenDate,
    deadline = deadline,
    status = status,
    planAt = planAt,
    deadlineReminderAmount = deadlineReminder?.amount,
    deadlineReminderUnit = deadlineReminder?.unit,
    planReminderAmount = planReminder?.amount,
    planReminderUnit = planReminder?.unit,
)

fun ReminderLogEntity.toDomain() = ReminderLog(
    id = id,
    userId = userId,
    reminderKey = reminderKey,
    source = source,
    refId = refId,
    title = title,
    body = body,
    isAlarm = isAlarm,
    firedAt = firedAt,
    isRead = isRead,
)

private fun reminderOf(amount: Int?, unit: ReminderUnit?) =
    if (amount != null && unit != null) ReminderOffset(amount, unit) else null

fun NoteEntity.toDomain() = Note(id, userId, subjectId, title, content, noteDate)
fun Note.toEntity() = NoteEntity(id, userId, subjectId, title, content, noteDate)
