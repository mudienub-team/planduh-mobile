package com.hehe.planduh.ui.screens.notes

import androidx.compose.runtime.Immutable
import com.hehe.planduh.ui.theme.SubjectColor

/** What the chips above the grid filter on. */
sealed interface NoteFilter {
    /** "Semua". */
    data object All : NoteFilter

    /** "Umum": notes that are not tied to a subject (Note.subjectId == null). */
    data object General : NoteFilter

    /** One chip per subject of the active period. */
    data class Subject(val subjectId: Int) : NoteFilter
}

@Immutable
data class NoteFilterUi(val filter: NoteFilter, val label: String)

/** Display-ready note card. All text is already formatted. */
@Immutable
data class NoteUi(
    val id: Int,
    val title: String,
    /** First lines of the content; empty when the note has no content. */
    val preview: String,
    /** Subject name, or "Umum" for a general note. */
    val subjectName: String,
    val color: SubjectColor,
    /** "Pertemuan 8 · 17 Nov" for a subject note, "Tanpa mata pelajaran" for a general one. */
    val footerText: String,
)

/** State of the Catatan screen. [notes] is already filtered and searched. */
data class NotesUiState(
    val notes: List<NoteUi> = emptyList(),
    val filters: List<NoteFilterUi> = listOf(NoteFilterUi(NoteFilter.All, "Semua")),
    val selectedFilter: NoteFilter = NoteFilter.All,
    val query: String = "",
)
