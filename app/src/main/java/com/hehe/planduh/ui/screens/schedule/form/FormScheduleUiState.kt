package com.hehe.planduh.ui.screens.schedule.form

import com.hehe.planduh.ui.screens.schedule.ConflictBannerUi
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** Frequency chips of the reminder card. */
enum class ReminderFrequency(val label: String) {
    Once("Sekali"),
    Weekly("Mingguan"),
    Monthly("Bulanan"),
    Range("Rentang"),
}

data class SubjectOption(val id: Int, val name: String)

/** Id of the last dropdown entry, "+ Tambah mata pelajaran baru". It is not a real subject. */
const val NEW_SUBJECT_OPTION_ID = -2

/** Display-ready state for the Tambah Jadwal form. */
data class FormScheduleUiState(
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
    /** "Rentang" frequency: the schedule only applies from [rangeStart] until [rangeEnd] (inclusive). */
    val rangeStart: LocalDate? = null,
    val rangeEnd: LocalDate? = null,
    val rangeInvalid: Boolean = false,
    /** True after "+ Tambah mata pelajaran baru" is picked in the dropdown: the name input is shown. */
    val addingSubject: Boolean = false,
    val newSubjectName: String = "",
    val canAddSubject: Boolean = false,
    /** True when an existing schedule is being edited ("Edit Jadwal") instead of a new one created. */
    val isEditing: Boolean = false,
    /** Edit mode, while the schedule is still being read from the database. */
    val isLoading: Boolean = false,
    /** Edit mode, but the schedule no longer exists (deleted meanwhile): the screen closes itself. */
    val notFound: Boolean = false,
    /** Name of the selected subject and how many schedules it has: shown in the "Hapus Mata Pelajaran" warning. */
    val selectedSubjectName: String? = null,
    val selectedSubjectScheduleCount: Int = 0,
)
