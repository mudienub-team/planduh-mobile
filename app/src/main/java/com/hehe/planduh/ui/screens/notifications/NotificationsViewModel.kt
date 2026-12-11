package com.hehe.planduh.ui.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.reminder.repository.ReminderLogRepository
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.repository.TaskRepository
import com.hehe.planduh.util.deviceMinuteTicker
import com.hehe.planduh.util.deviceNow
import java.time.LocalDateTime
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationsViewModel(
    taskRepository: TaskRepository,
    subjectRepository: SubjectRepository,
    scheduleRepository: ScheduleRepository,
    private val reminderLogRepository: ReminderLogRepository,
    private val userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
    nowProvider: () -> LocalDateTime = ::deviceNow,
) : ViewModel() {

    // Rebuilt when the database changes and at the start of every minute ("Lewat 5 menit" -> "Lewat 6 menit").
    val uiState: StateFlow<NotificationsUiState> = combine(
        taskRepository.observeAll(),
        scheduleRepository.observeAll(),
        subjectRepository.observeInActivePeriod(userId),
        reminderLogRepository.observeAll(userId),
        deviceMinuteTicker(nowProvider),
    ) { tasks, schedules, subjects, logs, now ->
        buildNotificationsUiState(now, tasks, schedules, subjects, logs)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotificationsUiState(),
    )

    fun markRead(id: Int) {
        viewModelScope.launch { reminderLogRepository.markRead(id) }
    }

    /** "Tandai baca semua". */
    fun markAllRead() {
        viewModelScope.launch { reminderLogRepository.markAllRead(userId) }
    }
}
