package com.hehe.planduh.ui.screens.schedule.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.logic.findConflicts
import com.hehe.planduh.domain.model.Schedule
import com.hehe.planduh.domain.model.Subject
import com.hehe.planduh.domain.repository.ScheduleRepository
import com.hehe.planduh.domain.repository.SubjectRepository
import com.hehe.planduh.ui.format.abbreviation
import com.hehe.planduh.ui.screens.schedule.toBannerUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime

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
)

private const val DRAFT_ID = -1

class AddScheduleViewModel(
    subjectRepository: SubjectRepository,
    private val scheduleRepository: ScheduleRepository,
    userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
) : ViewModel() {

    private val form = MutableStateFlow(FormInput())
    private var saving = false

    val uiState: StateFlow<AddScheduleUiState> = combine(
        form,
        subjectRepository.observeInActivePeriod(userId),
        scheduleRepository.observeAll(),
    ) { input, subjects, schedules ->
        buildState(input, subjects, schedules)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(FormInput(), emptyList(), emptyList()),
    )

    fun selectSubject(id: Int) = form.update { it.copy(subjectId = id) }
    fun selectDay(day: DayOfWeek) = form.update { it.copy(day = day) }
    fun setStart(time: LocalTime?) = form.update { it.copy(start = time) }
    fun setEnd(time: LocalTime?) = form.update { it.copy(end = time) }
    fun setRoom(room: String) = form.update { it.copy(room = room) }
    fun setReminderBeforeStart(on: Boolean) = form.update { it.copy(reminderBeforeStart = on) }
    fun setReminderAtEnd(on: Boolean) = form.update { it.copy(reminderAtEnd = on) }
    fun selectFrequency(frequency: ReminderFrequency) = form.update { it.copy(frequency = frequency) }

    /**
     * Saves the schedule, then calls [onSaved]. A clash does not block saving, it is only warned about.
     * TODO: the reminder fields are not stored yet, there is no reminder table.
     */
    fun save(onSaved: () -> Unit) {
        val input = form.value
        val subjectId = input.subjectId ?: return
        val start = input.start ?: return
        val end = input.end
        if (end != null && !end.isAfter(start)) return
        if (saving) return
        saving = true
        viewModelScope.launch {
            scheduleRepository.save(
                Schedule(
                    id = 0, // 0 = insert
                    subjectId = subjectId,
                    dayOfWeek = input.day,
                    startTime = start,
                    endTime = end,
                    room = input.room.trim().ifBlank { null },
                ),
            )
            saving = false
            onSaved()
        }
    }

    private fun buildState(input: FormInput, subjects: List<Subject>, schedules: List<Schedule>): AddScheduleUiState {
        val subjectById = subjects.associateBy { it.id }
        val endBeforeStart = input.start != null && input.end != null && !input.end.isAfter(input.start)

        // Check the schedule being typed against what already exists that day.
        val draft = if (input.subjectId != null && input.start != null && !endBeforeStart) {
            Schedule(DRAFT_ID, input.subjectId, input.day, input.start, input.end)
        } else {
            null
        }
        val existing = schedules.filter { it.subjectId in subjectById && it.dayOfWeek == input.day }
        val conflicts = draft
            ?.let { findConflicts(existing + it).filter { c -> c.first.id == DRAFT_ID || c.second.id == DRAFT_ID } }
            .orEmpty()

        return AddScheduleUiState(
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
            canSave = input.subjectId != null && input.start != null && !endBeforeStart,
        )
    }
}
