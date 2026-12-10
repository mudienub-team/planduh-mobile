package com.hehe.planduh.domain.schedule.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class Schedule(
    val id: Int,
    val subjectId: Int,
    /** ERD: day_of_week 1-7. DayOfWeek using same ISO steps (1 = Monday ... 7 = Sunday). */
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime? = null,
    val room: String? = null,
    val teacherName: String? = null,
    /** First date this schedule applies. null = no lower bound. */
    val startDate: LocalDate? = null,
    /** Last date this schedule applies (inclusive). null = repeats every week with no end. */
    val endDate: LocalDate? = null,
    /** Alarm [com.hehe.planduh.domain.reminder.logic.SCHEDULE_ALARM_LEAD_MINUTES] minutes before the class starts. Off by default. */
    val reminderBeforeStart: Boolean = false,
    /** Alarm when the class ends. Off by default. */
    val reminderAtEnd: Boolean = false,
)

/** True when this schedule applies on [date] (ignores the weekday, that is checked separately). */
fun Schedule.isActiveOn(date: LocalDate): Boolean =
    (startDate == null || !date.isBefore(startDate)) && (endDate == null || !date.isAfter(endDate))

/** True when the date ranges of both schedules share at least one day. An open end counts as unbounded. */
fun Schedule.datesOverlap(other: Schedule): Boolean {
    val from = maxOf(startDate ?: LocalDate.MIN, other.startDate ?: LocalDate.MIN)
    val to = minOf(endDate ?: LocalDate.MAX, other.endDate ?: LocalDate.MAX)
    return !from.isAfter(to)
}

/** Assumed class length when [Schedule.endTime] is left empty (it is optional). */
const val DEFAULT_CLASS_MINUTES = 60L

/** End time used for calendar blocks and clash checks: [Schedule.endTime], or start + 1 hour. */
val Schedule.effectiveEnd: LocalTime
    get() {
        if (endTime != null) return endTime
        val fallback = startTime.plusMinutes(DEFAULT_CLASS_MINUTES)
        return if (fallback.isAfter(startTime)) fallback else LocalTime.MAX // did not wrap past midnight
    }
