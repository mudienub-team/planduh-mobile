package com.hehe.planduh.ui.screens.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.note.repository.NoteRepository
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class NotesViewModel(
    noteRepository: NoteRepository,
    subjectRepository: SubjectRepository,
    userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
) : ViewModel() {

    private val filter = MutableStateFlow<NoteFilter>(NoteFilter.All)
    private val query = MutableStateFlow("")

    // Rebuilt when notes, subjects, the filter or the search text change.
    val uiState: StateFlow<NotesUiState> = combine(
        noteRepository.observeAll(userId),
        subjectRepository.observeInActivePeriod(userId),
        filter,
        query,
    ) { notes, subjects, filter, query ->
        buildNotesUiState(notes, subjects, filter, query)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState(),
    )

    fun selectFilter(value: NoteFilter) {
        filter.value = value
    }

    fun setQuery(value: String) {
        query.value = value
    }
}
