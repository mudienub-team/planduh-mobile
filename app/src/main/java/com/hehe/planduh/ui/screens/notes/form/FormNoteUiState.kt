package com.hehe.planduh.ui.screens.notes.form

import com.hehe.planduh.ui.screens.schedule.form.SubjectOption

/** Autosave indicator next to the subject badge in the editor. */
enum class NoteSaveStatus(val label: String) {
    Unsaved("Belum disimpan"),
    Saving("Menyimpan..."),
    Saved("Tersimpan"),
}

/** State of the Tambah / Edit Catatan editor and its settings sheet. */
data class FormNoteUiState(
    val title: String = "",
    val subjectId: Int? = null,
    /** "Catatan umum": the note is not tied to a subject (Note.subjectId == null). */
    val isGeneral: Boolean = false,
    val content: String = "",

    // Filled in by the ViewModel:
    val subjects: List<SubjectOption> = emptyList(),
    val saveStatus: NoteSaveStatus = NoteSaveStatus.Unsaved,
    val canSave: Boolean = false,
    /** Edit mode only. The delete action is hidden while adding. */
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    /** Edit mode, but the note no longer exists (deleted meanwhile): the screen closes itself. */
    val notFound: Boolean = false,
)
