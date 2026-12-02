package com.hehe.planduh.ui.screens.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.repository.ScheduleRepository
import com.hehe.planduh.domain.repository.SubjectRepository
import com.hehe.planduh.data.dummy.DummyData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDateTime

class ScheduleViewModel(
    subjectRepository: SubjectRepository,
    scheduleRepository: ScheduleRepository,
    userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
    // TODO: switch to LocalDateTime.now() once the Home design is done (DummyData.now matches the Figma week).
    private val nowProvider: () -> LocalDateTime = { DummyData.now },
) : ViewModel() {

    private val weekOffset = MutableStateFlow(0)

    val uiState: StateFlow<ScheduleUiState> = combine(
        weekOffset,
        subjectRepository.observeInActivePeriod(userId),
        scheduleRepository.observeAll(),
    ) { offset, subjects, schedules ->
        buildScheduleUiState(nowProvider(), offset, subjects, schedules)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildScheduleUiState(nowProvider(), 0, emptyList(), emptyList()),
    )

    fun previousWeek() = weekOffset.update { it - 1 }
    fun nextWeek() = weekOffset.update { it + 1 }
}
