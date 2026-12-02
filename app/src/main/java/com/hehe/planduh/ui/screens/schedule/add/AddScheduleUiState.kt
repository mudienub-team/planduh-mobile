package com.hehe.planduh.ui.screens.schedule.add

import com.hehe.planduh.ui.screens.schedule.ConflictBannerUi
import java.time.DayOfWeek
import java.time.LocalTime

/** Frequency chips of the reminder card. */
enum class ReminderFrequency(val label: String) {
    Once("Sekali"),
    Weekly("Mingguan"),
    Monthly("Bulanan"),
    Range("Rentang"),
}

data class SubjectOption(val id: Int, val name: String)

/** Display-ready state for the Tambah Jadwal form. */
data class AddScheduleUiState(
    val subjects: List<SubjectOption>,
    val subjectId: Int?,
    val day: DayOfWeek,
    val start: LocalTime?,
    val end: LocalTime?,
    val room: String,
    val reminderBeforeStart: Boolean,
    val reminderAtEnd: Boolean,
    val frequency: ReminderFrequency,
    /** Clash between the schedule being typed and an existing one. A warning only; saving is still allowed. */
    val conflict: ConflictBannerUi?,
    val endBeforeStart: Boolean,
    val canSave: Boolean,
)
