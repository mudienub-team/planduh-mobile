package com.hehe.planduh.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.repository.TaskRepository
import com.hehe.planduh.util.deviceNow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class CalendarViewModel(
    subjectRepository: SubjectRepository,
    scheduleRepository: ScheduleRepository,
    taskRepository: TaskRepository,
    userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
    private val nowProvider: () -> LocalDateTime = ::deviceNow,
) : ViewModel() {

    private val month = MutableStateFlow(YearMonth.from(nowProvider()))
    private val selected = MutableStateFlow(nowProvider().toLocalDate())

    val uiState: StateFlow<CalendarUiState> = combine(
        month,
        selected,
        subjectRepository.observeInActivePeriod(userId),
        scheduleRepository.observeAll(),
        taskRepository.observeAll(),
    ) { month, selected, subjects, schedules, tasks ->
        buildCalendarUiState(month, selected, nowProvider().toLocalDate(), subjects, schedules, tasks)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildCalendarUiState(
            month.value, selected.value, nowProvider().toLocalDate(), emptyList(), emptyList(), emptyList(),
        ),
    )

    fun previousMonth() = moveMonth(-1)
    fun nextMonth() = moveMonth(1)

    fun selectDate(date: LocalDate) {
        selected.value = date
    }

    fun goToToday() {
        val today = nowProvider().toLocalDate()
        month.value = YearMonth.from(today)
        selected.value = today
    }

    /** Shows another month and selects its first day (or today, when that is the current month). */
    private fun moveMonth(delta: Long) {
        val target = month.value.plusMonths(delta)
        month.update { target }
        val today = nowProvider().toLocalDate()
        selected.value = if (target == YearMonth.from(today)) today else target.atDay(1)
    }
}
