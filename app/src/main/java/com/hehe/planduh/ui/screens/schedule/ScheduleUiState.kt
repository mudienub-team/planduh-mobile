package com.hehe.planduh.ui.screens.schedule

import com.hehe.planduh.ui.components.organisms.CalendarBlock
import com.hehe.planduh.ui.components.organisms.CalendarDay

/** Display-ready state for the weekly schedule screen. */
data class ScheduleUiState(
    val weekRangeText: String,
    val days: List<CalendarDay>,
    val blocks: List<CalendarBlock>,
    val startHour: Int,
    val endHour: Int,
    val conflict: ConflictBannerUi?,
)
