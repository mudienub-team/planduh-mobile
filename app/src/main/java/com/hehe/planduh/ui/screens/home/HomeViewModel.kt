package com.hehe.planduh.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.model.Period
import com.hehe.planduh.domain.model.Schedule
import com.hehe.planduh.domain.model.Subject
import com.hehe.planduh.domain.model.Task
import com.hehe.planduh.domain.repository.PeriodRepository
import com.hehe.planduh.domain.repository.ScheduleRepository
import com.hehe.planduh.domain.repository.SubjectRepository
import com.hehe.planduh.domain.repository.TaskRepository
import com.hehe.planduh.domain.repository.UserRepository
import com.hehe.planduh.util.deviceMinuteTicker
import com.hehe.planduh.util.deviceNow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDateTime

/** Everything Home reads from Room, before it is mapped to display text. */
private data class HomeData(
    val userName: String,
    val periods: List<Period>,
    val subjects: List<Subject>,
    val schedules: List<Schedule>,
    val tasks: List<Task>,
)

class HomeViewModel(
    userRepository: UserRepository,
    periodRepository: PeriodRepository,
    subjectRepository: SubjectRepository,
    scheduleRepository: ScheduleRepository,
    taskRepository: TaskRepository,
    userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
    nowProvider: () -> LocalDateTime = ::deviceNow,
) : ViewModel() {

    private val data = combine(
        userRepository.observeName(userId),
        periodRepository.observeAll(userId),
        subjectRepository.observeInActivePeriod(userId),
        scheduleRepository.observeAll(),
        taskRepository.observeAll(),
    ) { name, periods, subjects, schedules, tasks ->
        HomeData(name.orEmpty(), periods, subjects, schedules, tasks)
    }

    // Rebuilt when the database changes and at the start of every minute (device clock).
    val uiState: StateFlow<HomeUiState> = combine(data, deviceMinuteTicker(nowProvider)) { d, now ->
        buildHomeUiState(now, d.userName, d.periods, d.subjects, d.schedules, d.tasks)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildHomeUiState(nowProvider(), "", emptyList(), emptyList(), emptyList(), emptyList()),
    )
}
