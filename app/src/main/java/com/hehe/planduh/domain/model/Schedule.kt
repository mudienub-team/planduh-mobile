package com.hehe.planduh.domain.model

import java.time.DayOfWeek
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
)

/** Assumed class length when [Schedule.endTime] is left empty (it is optional). */
const val DEFAULT_CLASS_MINUTES = 60L

/** End time used for calendar blocks and clash checks: [Schedule.endTime], or start + 1 hour. */
val Schedule.effectiveEnd: LocalTime
    get() {
        if (endTime != null) return endTime
        val fallback = startTime.plusMinutes(DEFAULT_CLASS_MINUTES)
        return if (fallback.isAfter(startTime)) fallback else LocalTime.MAX // did not wrap past midnight
    }
