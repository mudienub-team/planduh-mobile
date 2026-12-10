package com.hehe.planduh.ui.screens.notes

import com.hehe.planduh.domain.note.model.Note
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.ui.format.markdownToPlainPreview
import com.hehe.planduh.ui.format.toShortDateText
import com.hehe.planduh.ui.theme.SubjectPalette

private const val GENERAL_NAME = "Umum"

/**
 * Maps domain notes to the Catatan state.
 * Only notes of the given [subjects] (the active period) and general notes are shown, newest first.
 */
fun buildNotesUiState(
    notes: List<Note>,
    subjects: List<Subject>,
    filter: NoteFilter,
    query: String,
): NotesUiState {
    val subjectById = subjects.associateBy { it.id }

    // The chosen subject can disappear (e.g. the active period changed): fall back to "Semua".
    val activeFilter = if (filter is NoteFilter.Subject && filter.subjectId !in subjectById) NoteFilter.All else filter
    val needle = query.trim()

    val rows = notes
        .filter { it.subjectId == null || it.subjectId in subjectById }
        .filter {
            when (activeFilter) {
                NoteFilter.All -> true
                NoteFilter.General -> it.subjectId == null
                is NoteFilter.Subject -> it.subjectId == activeFilter.subjectId
            }
        }
        .filter {
            needle.isEmpty() ||
                it.title.contains(needle, ignoreCase = true) ||
                it.content.orEmpty().contains(needle, ignoreCase = true)
        }
        .sortedWith(compareByDescending<Note> { it.noteDate }.thenByDescending { it.id })
        .map { n ->
            val subject = n.subjectId?.let(subjectById::get)
            NoteUi(
                id = n.id,
                title = n.title,
                preview = markdownToPlainPreview(n.content.orEmpty()),
                subjectName = subject?.name ?: GENERAL_NAME,
                color = if (subject != null) SubjectPalette.forId(subject.id) else SubjectPalette.Orange,
                // TODO: the Note model has no meeting number yet ("Pertemuan N"), so only the date is shown.
                footerText = if (subject != null) n.noteDate.toShortDateText() else "Tanpa mata pelajaran",
            )
        }

    val chips = buildList {
        add(NoteFilterUi(NoteFilter.All, "Semua"))
        subjects.forEach { add(NoteFilterUi(NoteFilter.Subject(it.id), it.name)) }
        add(NoteFilterUi(NoteFilter.General, GENERAL_NAME))
    }
    return NotesUiState(notes = rows, filters = chips, selectedFilter = activeFilter, query = query)
}
