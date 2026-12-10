package com.hehe.planduh.ui.screens.schedule

import com.hehe.planduh.domain.schedule.logic.findConflicts
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.schedule.model.effectiveEnd
import com.hehe.planduh.domain.schedule.model.isActiveOn
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.ui.components.organisms.CalendarBlock
import com.hehe.planduh.ui.components.organisms.CalendarDay
import com.hehe.planduh.ui.format.abbreviation
import com.hehe.planduh.ui.format.shortName
import com.hehe.planduh.ui.format.weekRangeText
import com.hehe.planduh.ui.theme.SubjectPalette
import com.hehe.planduh.util.startOfWeek
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

private const val DEFAULT_START_HOUR = 7
private const val DEFAULT_END_HOUR = 15

private fun LocalTime.minuteOfDay() = hour * 60 + minute

/**
 * Maps domain models to the weekly screen state.
 * [subjects] must already be limited to the active period; schedules of other subjects are ignored.
 * Schedules repeat every week unless they have a date range, so [weekOffset] moves the date label, "today"
 * and which dated schedules are visible.
 */
fun buildScheduleUiState(
    now: LocalDateTime,
    weekOffset: Int,
    subjects: List<Subject>,
    schedules: List<Schedule>,
    /** Turn off to hide the clash highlights and the banner (Profil > Deteksi Bentrok Jadwal). */
    detectConflicts: Boolean = true,
): ScheduleUiState {
    val today = now.toLocalDate()
    val weekStart = today.startOfWeek().plusWeeks(weekOffset.toLong())

    val subjectById = subjects.associateBy { it.id }
    // A schedule with a date range only shows in the weeks (and on the days) that fall inside that range.
    val items = schedules.filter {
        it.subjectId in subjectById && it.isActiveOn(weekStart.plusDays((it.dayOfWeek.value - 1).toLong()))
    }

    val conflicts = if (detectConflicts) findConflicts(items) else emptyList()
    val conflictIds = conflicts.flatMap { listOf(it.first.id, it.second.id) }.toSet()

    // Monday to Friday always; extend to Saturday / Sunday only when something is scheduled there.
    val lastDay = maxOf(DayOfWeek.FRIDAY.value, items.maxOfOrNull { it.dayOfWeek.value } ?: 0)
    val days = (0 until lastDay).map { i ->
        val date = weekStart.plusDays(i.toLong())
        CalendarDay(label = date.dayOfWeek.shortName(), isToday = date == today)
    }

    // Visible hours: 07:00-15:00 by default, widened when a schedule falls outside.
    val firstHour = items.minOfOrNull { it.startTime.hour } ?: DEFAULT_START_HOUR
    val lastMinute = items.maxOfOrNull { it.effectiveEnd.minuteOfDay() } ?: 0
    val startHour = minOf(DEFAULT_START_HOUR, firstHour)
    val endHour = minOf(24, maxOf(DEFAULT_END_HOUR, (lastMinute + 59) / 60))

    val blocks = items.map { s ->
        CalendarBlock(
            id = s.id,
            dayIndex = s.dayOfWeek.value - 1,
            startMinute = s.startTime.minuteOfDay(),
            endMinute = s.effectiveEnd.minuteOfDay(),
            label = subjectById.getValue(s.subjectId).abbreviation(),
            color = SubjectPalette.forId(s.subjectId),
            hasConflict = s.id in conflictIds,
        )
    }

    return ScheduleUiState(
        weekRangeText = weekRangeText(weekStart, weekStart.plusDays(6)),
        days = days,
        blocks = blocks,
        startHour = startHour,
        endHour = endHour,
        conflict = conflicts.toBannerUi { subjectById.getValue(it).abbreviation() },
    )
}
