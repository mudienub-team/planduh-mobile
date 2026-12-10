package com.hehe.planduh.ui.screens.tasks.form

import com.hehe.planduh.domain.reminder.model.ReminderUnit
import com.hehe.planduh.ui.screens.schedule.form.SubjectOption
import java.time.LocalDate
import java.time.LocalTime

/**
 * State of the Tambah / Edit Tugas form: what the user typed, plus fields the ViewModel fills in
 * (the subject list, validation results, edit/loading flags).
 */
data class FormTaskUiState(
    val title: String = "",
    val subjectId: Int? = null,
    val description: String = "",
    val deadlineDate: LocalDate? = null,
    val deadlineTime: LocalTime? = null,
    val deadlineReminderEnabled: Boolean = false,
    val deadlineReminderAmount: String = "30",
    val deadlineReminderUnit: ReminderUnit = ReminderUnit.MINUTE,
    /** Optional "rencana pengerjaan" (when the student plans to work on it). */
    val planDate: LocalDate? = null,
    val planTime: LocalTime? = null,
    val planReminderEnabled: Boolean = false,
    val planReminderAmount: String = "1",
    val planReminderUnit: ReminderUnit = ReminderUnit.HOUR,

    // Filled in by the ViewModel:
    val subjects: List<SubjectOption> = emptyList(),
    /** Message under the plan fields, or null when the plan is fine. */
    val planError: String? = null,
    val deadlineReminderInvalid: Boolean = false,
    val planReminderInvalid: Boolean = false,
    val canSave: Boolean = false,
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    /** Edit mode only: the task no longer exists (e.g. its subject was deleted), so the screen closes. */
    val notFound: Boolean = false,
)
