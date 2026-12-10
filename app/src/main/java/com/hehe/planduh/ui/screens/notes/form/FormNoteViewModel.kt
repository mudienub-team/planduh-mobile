package com.hehe.planduh.ui.screens.notes.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.note.model.Note
import com.hehe.planduh.domain.note.repository.NoteRepository
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.ui.screens.schedule.form.SubjectOption
import com.hehe.planduh.util.deviceNow
import java.time.LocalDateTime
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Edit mode only: has the note been read from the database yet? Add mode starts as [Ready]. */
private enum class LoadStatus { Loading, Ready, Missing }

private const val MAX_TITLE = 100
private const val AUTOSAVE_DELAY_MS = 1_000L

class FormNoteViewModel(
    private val noteRepository: NoteRepository,
    subjectRepository: SubjectRepository,
    /** Id of the note to edit. Null = the editor creates a new note. */
    noteId: Int? = null,
    private val userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
    private val nowProvider: () -> LocalDateTime = ::deviceNow,
) : ViewModel() {

    /** Only what the user typed or picked. Derived fields (canSave, subjects, ...) are added in [buildState]. */
    private val form = MutableStateFlow(FormNoteUiState())
    private val loadStatus = MutableStateFlow(if (noteId == null) LoadStatus.Ready else LoadStatus.Loading)
    private val saveStatus = MutableStateFlow(if (noteId == null) NoteSaveStatus.Unsaved else NoteSaveStatus.Saved)

    /** Id of the row in the database. Null until a new note is stored for the first time. */
    private val storedId = MutableStateFlow(noteId)

    /** The note as last stored (keeps its date when edited again). */
    private var stored: Note? = null

    private var autosaveJob: Job? = null
    private val writeLock = Mutex()

    val uiState: StateFlow<FormNoteUiState> = combine(
        form,
        loadStatus,
        saveStatus,
        storedId,
        subjectRepository.observeInActivePeriod(userId),
    ) { input, load, save, id, subjects ->
        buildState(input, load, save, id, subjects)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FormNoteUiState(isLoading = noteId != null, isEditing = noteId != null),
    )

    init {
        if (noteId != null) loadExisting(noteId)
    }

    /** Fills the editor with the note being edited (read once; later edits live in [form]). */
    private fun loadExisting(id: Int) {
        viewModelScope.launch {
            val note = noteRepository.getById(id)
            if (note == null) {
                loadStatus.value = LoadStatus.Missing
                return@launch
            }
            stored = note
            form.value = FormNoteUiState(
                title = note.title,
                subjectId = note.subjectId,
                isGeneral = note.subjectId == null,
                content = note.content.orEmpty(),
            )
            saveStatus.value = NoteSaveStatus.Saved
            loadStatus.value = LoadStatus.Ready
        }
    }

    fun setTitle(value: String) = edit { it.copy(title = value.take(MAX_TITLE)) }

    fun selectSubject(id: Int) = edit { it.copy(subjectId = id, isGeneral = false) }

    /** A general note has no subject, so the selected subject is dropped when this turns on. */
    fun setGeneral(on: Boolean) = edit { it.copy(isGeneral = on, subjectId = if (on) null else it.subjectId) }

    fun setContent(value: String) = edit { it.copy(content = value) }

    private fun edit(transform: (FormNoteUiState) -> FormNoteUiState) {
        if (loadStatus.value != LoadStatus.Ready) return // do not let an edit overwrite a note that is still loading
        val before = form.value
        val after = transform(before)
        if (after == before) return
        form.value = after
        saveStatus.value = NoteSaveStatus.Unsaved
        scheduleAutosave()
    }

    private fun scheduleAutosave() {
        autosaveJob?.cancel()
        autosaveJob = viewModelScope.launch {
            delay(AUTOSAVE_DELAY_MS)
            persist(force = false)
        }
    }

    /**
     * Writes the current form to the database when it is valid and has unsaved changes.
     * A new note is only stored once it has some content, unless [force] (the user pressed save).
     * Returns true when the note is stored and up to date.
     */
    private suspend fun persist(force: Boolean): Boolean = writeLock.withLock {
        val input = form.value
        if (loadStatus.value != LoadStatus.Ready || !isValid(input)) return@withLock false
        if (storedId.value == null && input.content.isBlank() && !force) return@withLock false
        if (saveStatus.value == NoteSaveStatus.Saved && storedId.value != null) return@withLock true

        saveStatus.value = NoteSaveStatus.Saving
        val id = storedId.value ?: 0 // 0 = insert, an existing id = update (the DAO upserts)
        val note = Note(
            id = id,
            userId = userId,
            subjectId = if (input.isGeneral) null else input.subjectId,
            title = input.title.trim(),
            content = input.content.ifBlank { null },
            noteDate = stored?.noteDate ?: nowProvider().toLocalDate(),
        )
        val rowId = noteRepository.save(note)
        val savedId = if (id == 0) rowId else id // upsert does not return the id on update
        stored = note.copy(id = savedId)
        storedId.value = savedId
        // If the user kept typing while saving, the next autosave (already scheduled) stores the rest.
        saveStatus.value = if (form.value == input) NoteSaveStatus.Saved else NoteSaveStatus.Unsaved
        true
    }

    /** The check button: saves right away (even without content), then calls [onSaved]. */
    fun save(onSaved: () -> Unit) {
        if (!uiState.value.canSave) return
        autosaveJob?.cancel()
        viewModelScope.launch {
            if (persist(force = true)) onSaved()
        }
    }

    /** Back: stores pending changes first so nothing typed in the last second is lost, then calls [onDone]. */
    fun exit(onDone: () -> Unit) {
        autosaveJob?.cancel()
        viewModelScope.launch {
            persist(force = false)
            onDone()
        }
    }

    /** Edit mode: deletes the note, then calls [onDeleted]. */
    fun delete(onDeleted: () -> Unit) {
        autosaveJob?.cancel()
        viewModelScope.launch {
            writeLock.withLock {
                stored?.let { noteRepository.delete(it) }
            }
            onDeleted()
        }
    }

    private fun isValid(input: FormNoteUiState) =
        input.title.isNotBlank() && (input.isGeneral || input.subjectId != null)

    private fun buildState(
        input: FormNoteUiState,
        load: LoadStatus,
        save: NoteSaveStatus,
        id: Int?,
        subjects: List<Subject>,
    ) = input.copy(
        subjects = subjects.map { SubjectOption(it.id, it.name) },
        saveStatus = save,
        canSave = load == LoadStatus.Ready && isValid(input),
        isEditing = id != null,
        isLoading = load == LoadStatus.Loading,
        notFound = load == LoadStatus.Missing,
    )
}
