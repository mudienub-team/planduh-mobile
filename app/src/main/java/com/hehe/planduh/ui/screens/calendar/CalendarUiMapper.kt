package com.hehe.planduh.ui.screens.calendar

import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.schedule.model.isActiveOn
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.task.logic.deadlineReminderAt
import com.hehe.planduh.domain.task.logic.planReminderAt
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.model.TaskStatus
import com.hehe.planduh.ui.format.displayName
import com.hehe.planduh.ui.format.timeRangeText
import com.hehe.planduh.ui.format.toClockText
import com.hehe.planduh.ui.format.toFullDateText
import com.hehe.planduh.ui.theme.SubjectPalette
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

/** An event plus the time it is sorted by. */
private data class TimedEvent(val sortTime: LocalTime, val event: CalendarEventUi)

/**
 * Maps domain models to the month calendar.
 * [subjects] must already be limited to the active period; schedules and tasks of other subjects are ignored.
 */
fun buildCalendarUiState(
    month: YearMonth,
    selected: LocalDate,
    today: LocalDate,
    subjects: List<Subject>,
    schedules: List<Schedule>,
    tasks: List<Task>,
): CalendarUiState {
    val subjectById = subjects.associateBy { it.id }
    val activeSchedules = schedules.filter { it.subjectId in subjectById }
    val activeTasks = tasks.filter { it.subjectId in subjectById }

    // Every date on which a task has something: deadline, plan, or one of the two reminders.
    val taskDates: Set<LocalDate> = activeTasks.flatMap { t ->
        listOfNotNull(
            t.deadline?.toLocalDate(),
            t.planAt?.toLocalDate(),
            t.deadlineReminderAt?.toLocalDate(),
            t.planReminderAt?.toLocalDate(),
        )
    }.toSet()

    fun schedulesOn(date: LocalDate) =
        activeSchedules.filter { it.dayOfWeek == date.dayOfWeek && it.isActiveOn(date) }

    val firstDay = month.atDay(1)
    val leadingBlanks = firstDay.dayOfWeek.value - 1 // the week starts on Monday
    val cells: List<CalendarDayUi?> =
        List(leadingBlanks) { null } + (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            CalendarDayUi(
                date = date,
                isToday = date == today,
                isSelected = date == selected,
                hasSchedule = schedulesOn(date).isNotEmpty(),
                hasTask = date in taskDates,
            )
        }
    val weeks = cells.chunked(7).map { week -> week + List(7 - week.size) { null } }

    return CalendarUiState(
        monthLabel = "${month.month.displayName()} ${month.year}",
        weeks = weeks,
        selectedDateText = selected.toFullDateText(),
        events = eventsOn(selected, subjectById, activeSchedules, activeTasks),
        isTodaySelected = selected == today,
    )
}

private fun eventsOn(
    date: LocalDate,
    subjectById: Map<Int, Subject>,
    schedules: List<Schedule>,
    tasks: List<Task>,
): List<CalendarEventUi> {
    val events = mutableListOf<TimedEvent>()

    schedules.filter { it.dayOfWeek == date.dayOfWeek && it.isActiveOn(date) }.forEach { s ->
        val subject = subjectById.getValue(s.subjectId)
        events += TimedEvent(
            s.startTime,
            CalendarEventUi(
                key = "schedule-${s.id}",
                kind = CalendarEventKind.Schedule,
                title = subject.name,
                detail = listOfNotNull("Kelas", s.room).joinToString(" · "),
                timeText = timeRangeText(s.startTime, s.endTime),
                color = SubjectPalette.forId(s.subjectId),
            ),
        )
    }

    tasks.forEach { t ->
        val subject = subjectById.getValue(t.subjectId)
        val color = SubjectPalette.forId(t.subjectId)
        val done = t.status == TaskStatus.DONE

        t.deadline?.takeIf { it.toLocalDate() == date }?.let {
            events += TimedEvent(
                it.toLocalTime(),
                CalendarEventUi("deadline-${t.id}", CalendarEventKind.Deadline, t.title, subject.name, it.toLocalTime().toClockText(), color, done),
            )
        }
        t.planAt?.takeIf { it.toLocalDate() == date }?.let {
            events += TimedEvent(
                it.toLocalTime(),
                CalendarEventUi("plan-${t.id}", CalendarEventKind.Plan, t.title, subject.name, it.toLocalTime().toClockText(), color, done),
            )
        }
        // A reminder of a finished task no longer matters.
        if (!done) {
            t.deadlineReminderAt?.takeIf { it.toLocalDate() == date }?.let {
                events += TimedEvent(
                    it.toLocalTime(),
                    CalendarEventUi("deadline-reminder-${t.id}", CalendarEventKind.Reminder, t.title, "Pengingat deadline · ${subject.name}", it.toLocalTime().toClockText(), color),
                )
            }
            t.planReminderAt?.takeIf { it.toLocalDate() == date }?.let {
                events += TimedEvent(
                    it.toLocalTime(),
                    CalendarEventUi("plan-reminder-${t.id}", CalendarEventKind.Reminder, t.title, "Pengingat rencana · ${subject.name}", it.toLocalTime().toClockText(), color),
                )
            }
        }
    }

    return events.sortedBy { it.sortTime }.map { it.event }
}
