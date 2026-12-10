package com.hehe.planduh.ui.screens.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.settings.repository.SettingsRepository
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.util.deviceMinuteTicker
import com.hehe.planduh.util.deviceNow
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class ScheduleViewModel(
    subjectRepository: SubjectRepository,
    scheduleRepository: ScheduleRepository,
    settingsRepository: SettingsRepository,
    userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
    private val nowProvider: () -> LocalDateTime = ::deviceNow,
) : ViewModel() {

    private val weekOffset = MutableStateFlow(0)

    val uiState: StateFlow<ScheduleUiState> = combine(
        weekOffset,
        subjectRepository.observeInActivePeriod(userId),
        scheduleRepository.observeAll(),
        deviceMinuteTicker(nowProvider),
        settingsRepository.settings,
    ) { offset, subjects, schedules, now, settings ->
        buildScheduleUiState(now, offset, subjects, schedules, settings.conflictDetectionEnabled)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildScheduleUiState(nowProvider(), 0, emptyList(), emptyList()),
    )

    fun previousWeek() = weekOffset.update { it - 1 }
    fun nextWeek() = weekOffset.update { it + 1 }
}
