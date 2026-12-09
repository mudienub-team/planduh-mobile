package com.hehe.planduh.ui.screens.calendar

import androidx.compose.runtime.Immutable
import com.hehe.planduh.ui.theme.SubjectColor
import java.time.LocalDate

/** One day cell of the month grid. The dots tell what is on that day. */
@Immutable
data class CalendarDayUi(
    val date: LocalDate,
    val isToday: Boolean,
    val isSelected: Boolean,
    val hasSchedule: Boolean,
    val hasTask: Boolean,
)

enum class CalendarEventKind { Schedule, Deadline, Plan, Reminder }

/** One line of the list under the grid (everything that happens on the selected day). */
@Immutable
data class CalendarEventUi(
    val key: String,
    val kind: CalendarEventKind,
    val title: String,
    /** Subject name and, for classes, the room. */
    val detail: String,
    /** "08:00–09:30" for a class, "23:59" for a task. */
    val timeText: String,
    val color: SubjectColor,
    val isDone: Boolean = false,
)

@Immutable
data class CalendarUiState(
    /** "November 2026" */
    val monthLabel: String,
    /** Weeks starting on Monday; days outside the month are null. */
    val weeks: List<List<CalendarDayUi?>>,
    /** "Kamis, 19 November 2026" */
    val selectedDateText: String,
    val events: List<CalendarEventUi>,
    val isTodaySelected: Boolean,
)
