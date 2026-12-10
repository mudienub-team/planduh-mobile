package com.hehe.planduh.ui.screens.schedule.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.period.model.Period
import com.hehe.planduh.domain.period.repository.PeriodRepository
import com.hehe.planduh.domain.schedule.logic.findConflicts
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.settings.repository.SettingsRepository
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.ui.format.abbreviation
import com.hehe.planduh.ui.screens.schedule.toBannerUi
import com.hehe.planduh.util.deviceNow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the user has typed so far. */
private data class FormInput(
    val subjectId: Int? = null,
    val day: DayOfWeek = DayOfWeek.MONDAY,
    val start: LocalTime? = null,
    val end: LocalTime? = null,
    val room: String = "",
    val reminderBeforeStart: Boolean = false,
    val reminderAtEnd: Boolean = false,
    val frequency: ReminderFrequency = ReminderFrequency.Weekly,
    val rangeStart: LocalDate? = null,
    val rangeEnd: LocalDate? = null,
    val addingSubject: Boolean = false,
    val newSubjectName: String = "",
)

/** Edit mode only: has the schedule been read from the database yet? Add mode starts as [Ready]. */
private enum class LoadStatus { Loading, Ready, Missing }

private const val DRAFT_ID = -1
private const val MAX_SUBJECT_NAME = 40

private fun cleanSubjectName(raw: String) = raw.trim().replace(Regex("\\s+"), " ")

class FormScheduleViewModel(
    private val subjectRepository: SubjectRepository,
    private val scheduleRepository: ScheduleRepository,
    private val periodRepository: PeriodRepository,
    settingsRepository: SettingsRepository,
    /** Id of the schedule to edit. Null = the form creates a new schedule. */
    private val scheduleId: Int? = null,
    private val userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
    private val nowProvider: () -> LocalDateTime = ::deviceNow,
) : ViewModel() {

    private val form = MutableStateFlow(FormInput())
    private val loadStatus =
        MutableStateFlow(if (scheduleId == null) LoadStatus.Ready else LoadStatus.Loading)
    private var saving = false
    private var addingSubjectInProgress = false

    val uiState: StateFlow<FormScheduleUiState> = combine(
        form,
        loadStatus,
        subjectRepository.observeInActivePeriod(userId),
        scheduleRepository.observeAll(),
        settingsRepository.settings,
    ) { input, status, subjects, schedules, settings ->
        buildState(input, status, subjects, schedules, settings.conflictDetectionEnabled)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(FormInput(), loadStatus.value, emptyList(), emptyList(), detectConflicts = true),
    )

    init {
        if (scheduleId != null) loadExisting(scheduleId)
    }

    /** Fills the form with the schedule being edited (read once; later edits live in [form]). */
    private fun loadExisting(id: Int) {
        viewModelScope.launch {
            val existing = scheduleRepository.observeAll().first().firstOrNull { it.id == id }
            if (existing == null) {
                loadStatus.value = LoadStatus.Missing
                return@launch
            }
            // Only date-ranged schedules can be told apart; Sekali / Mingguan / Bulanan are not stored, so they open as Mingguan.
            val ranged = existing.startDate != null || existing.endDate != null
            form.value = FormInput(
                subjectId = existing.subjectId,
                day = existing.dayOfWeek,
                start = existing.startTime,
                end = existing.endTime,
                room = existing.room.orEmpty(),
                reminderBeforeStart = existing.reminderBeforeStart,
                reminderAtEnd = existing.reminderAtEnd,
                frequency = if (ranged) ReminderFrequency.Range else ReminderFrequency.Weekly,
                rangeStart = existing.startDate,
                rangeEnd = existing.endDate,
            )
            loadStatus.value = LoadStatus.Ready
        }
    }

    /** Picking a real subject also closes the "new subject" input. */
    fun selectSubject(id: Int) =
        form.update { it.copy(subjectId = id, addingSubject = false, newSubjectName = "") }

    /** Dropdown entry "+ Tambah mata pelajaran baru": show the name input, and clear the current choice. */
    fun startAddSubject() = form.update { it.copy(subjectId = null, addingSubject = true) }
    fun selectDay(day: DayOfWeek) = form.update { it.copy(day = day) }
    fun setStart(time: LocalTime?) = form.update { it.copy(start = time) }
    fun setEnd(time: LocalTime?) = form.update { it.copy(end = time) }
    fun setRoom(room: String) = form.update { it.copy(room = room) }
    fun setReminderBeforeStart(on: Boolean) = form.update { it.copy(reminderBeforeStart = on) }
    fun setReminderAtEnd(on: Boolean) = form.update { it.copy(reminderAtEnd = on) }

    fun selectFrequency(frequency: ReminderFrequency) = form.update {
        // First time "Rentang" is chosen, start from today's date on the device.
        val start = if (frequency == ReminderFrequency.Range && it.rangeStart == null) {
            nowProvider().toLocalDate()
        } else {
            it.rangeStart
        }
        it.copy(frequency = frequency, rangeStart = start)
    }

    fun setRangeStart(date: LocalDate) = form.update { it.copy(rangeStart = date) }
    fun setRangeEnd(date: LocalDate) = form.update { it.copy(rangeEnd = date) }

    fun setNewSubjectName(name: String) =
        form.update { it.copy(newSubjectName = name.take(MAX_SUBJECT_NAME)) }

    /**
     * Creates the typed subject in the active period (creating a period first if there is none) and selects it.
     * A name that already exists (ignoring case) is selected instead of being added twice.
     */
    fun addSubject() {
        val name = cleanSubjectName(form.value.newSubjectName)
        if (name.isEmpty() || addingSubjectInProgress) return
        addingSubjectInProgress = true
        viewModelScope.launch {
            try {
                val existing = subjectRepository.observeInActivePeriod(userId).first()
                    .firstOrNull { it.name.equals(name, ignoreCase = true) }
                val subjectId = existing?.id ?: run {
                    val period =
                        periodRepository.observeActive(userId).first() ?: createDefaultPeriod()
                    subjectRepository.save(Subject(id = 0, periodId = period.id, name = name))
                }
                form.update {
                    it.copy(
                        subjectId = subjectId,
                        addingSubject = false,
                        newSubjectName = ""
                    )
                }
            } finally {
                addingSubjectInProgress = false
            }
        }
    }

    /** Jul-Dec = Ganjil of this year/next year, Jan-Jun = Genap of last year/this year. */
    private suspend fun createDefaultPeriod(): Period {
        val today = nowProvider().toLocalDate()
        val firstHalf = today.monthValue < 7
        val startYear = if (firstHalf) today.year - 1 else today.year
        val academicYear = "$startYear/${startYear + 1}"
        val semester = if (firstHalf) "Genap" else "Ganjil"
        val draft = Period(
            id = 0,
            userId = userId,
            name = "Semester $semester $academicYear",
            academicYear = academicYear,
            semester = semester,
            isActive = true,
        )
        val id = periodRepository.save(draft)
        periodRepository.setActive(userId, id)
        return draft.copy(id = id)
    }

    /**
     * Saves the schedule, then calls [onSaved]. A clash does not block saving, it is only warned about.
     * The reminder switches are stored on the schedule and turned into alarms by ReminderService.
     */
    fun save(onSaved: () -> Unit) {
        val input = form.value
        val subjectId = input.subjectId ?: return
        val start = input.start ?: return
        val end = input.end
        if (end != null && !end.isAfter(start)) return
        val range = rangeOf(input)
        if (input.frequency == ReminderFrequency.Range && (range == null || range.second.isBefore(
                range.first
            ))
        ) return
        if (saving) return
        saving = true
        viewModelScope.launch {
            try {
                scheduleRepository.save(
                    Schedule(
                        id = scheduleId
                            ?: 0, // 0 = insert, an existing id = update (the DAO upserts)
                        subjectId = subjectId,
                        dayOfWeek = input.day,
                        startTime = start,
                        endTime = end,
                        room = input.room.trim().ifBlank { null },
                        startDate = range?.first,
                        endDate = range?.second,
                        reminderBeforeStart = input.reminderBeforeStart,
                        reminderAtEnd = input.reminderAtEnd,
                    ),
                )
                // Notifications and alarms are rescheduled automatically by ReminderService (it watches Room).
                onSaved()
            } finally {
                saving = false
            }
        }
    }

    /** Edit mode: deletes the schedule being edited, then calls [onDeleted]. */
    fun delete(onDeleted: () -> Unit) {
        val id = scheduleId ?: return
        if (saving) return
        saving = true
        viewModelScope.launch {
            try {
                scheduleRepository.observeAll().first().firstOrNull { it.id == id }
                    ?.let { scheduleRepository.delete(it) }
                onDeleted()
            } finally {
                saving = false
            }
        }
    }

    /**
     * Edit mode: deletes the selected subject. The database cascades, so all of its schedules and tasks go too
     * (its notes stay as general notes). Then calls [onDeleted].
     */
    fun deleteSubject(onDeleted: () -> Unit) {
        val id = form.value.subjectId ?: return
        if (saving) return
        saving = true
        viewModelScope.launch {
            try {
                subjectRepository.observeInActivePeriod(userId).first().firstOrNull { it.id == id }
                    ?.let { subjectRepository.delete(it) }
                onDeleted()
            } finally {
                saving = false
            }
        }
    }

    /** from/until dates, only when "Rentang" is chosen and both are filled in. */
    private fun rangeOf(input: FormInput): Pair<LocalDate, LocalDate>? {
        if (input.frequency != ReminderFrequency.Range) return null
        val from = input.rangeStart ?: return null
        val to = input.rangeEnd ?: return null
        return from to to
    }

    private fun buildState(
        input: FormInput,
        status: LoadStatus,
        subjects: List<Subject>,
        schedules: List<Schedule>,
        detectConflicts: Boolean,
    ): FormScheduleUiState {
        val subjectById = subjects.associateBy { it.id }
        val endBeforeStart =
            input.start != null && input.end != null && !input.end.isAfter(input.start)

        val isRange = input.frequency == ReminderFrequency.Range
        val range = rangeOf(input)
        val rangeInvalid = range != null && range.second.isBefore(range.first)
        val rangeMissing = isRange && range == null

        // Check the schedule being typed against what already exists that day (and in overlapping dates).
        val draft =
            if (input.subjectId != null && input.start != null && !endBeforeStart && !rangeInvalid) {
                Schedule(
                    id = DRAFT_ID,
                    subjectId = input.subjectId,
                    dayOfWeek = input.day,
                    startTime = input.start,
                    endTime = input.end,
                    startDate = if (isRange) input.rangeStart else null,
                    endDate = if (isRange) input.rangeEnd else null,
                )
            } else {
                null
            }
        // The schedule being edited must not clash with its own old version.
        val existing =
            schedules.filter { it.id != scheduleId && it.subjectId in subjectById && it.dayOfWeek == input.day }
        val conflicts = draft
            ?.takeIf { detectConflicts }
            ?.let { findConflicts(existing + it).filter { c -> c.first.id == DRAFT_ID || c.second.id == DRAFT_ID } }
            .orEmpty()

        return FormScheduleUiState(
            subjects = subjects.map { SubjectOption(it.id, it.name) },
            subjectId = input.subjectId,
            day = input.day,
            start = input.start,
            end = input.end,
            room = input.room,
            reminderBeforeStart = input.reminderBeforeStart,
            reminderAtEnd = input.reminderAtEnd,
            frequency = input.frequency,
            conflict = conflicts.toBannerUi { subjectById.getValue(it).abbreviation() },
            endBeforeStart = endBeforeStart,
            canSave = status == LoadStatus.Ready && input.subjectId != null && input.start != null &&
                    !endBeforeStart && !rangeInvalid && !rangeMissing,
            rangeStart = input.rangeStart,
            rangeEnd = input.rangeEnd,
            rangeInvalid = rangeInvalid,
            addingSubject = input.addingSubject,
            newSubjectName = input.newSubjectName,
            canAddSubject = cleanSubjectName(input.newSubjectName).isNotEmpty(),
            isEditing = scheduleId != null,
            isLoading = status == LoadStatus.Loading,
            notFound = status == LoadStatus.Missing,
            selectedSubjectName = input.subjectId?.let { subjectById[it]?.name },
            selectedSubjectScheduleCount = schedules.count { it.subjectId == input.subjectId },
        )
    }
}
