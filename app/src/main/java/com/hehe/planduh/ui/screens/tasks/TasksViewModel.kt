package com.hehe.planduh.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.model.TaskStatus
import com.hehe.planduh.domain.task.repository.TaskRepository
import com.hehe.planduh.util.deviceMinuteTicker
import com.hehe.planduh.util.deviceNow
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TasksViewModel(
    private val taskRepository: TaskRepository,
    subjectRepository: SubjectRepository,
    userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
    nowProvider: () -> LocalDateTime = ::deviceNow,
) : ViewModel() {

    private val filter = MutableStateFlow(TaskFilter.All)

    // Rebuilt when tasks, subjects or the filter change, and at the start of every minute ("Besok" -> "Hari ini").
    val uiState: StateFlow<TasksUiState> = combine(
        taskRepository.observeAll(),
        subjectRepository.observeInActivePeriod(userId),
        filter,
        deviceMinuteTicker(nowProvider),
    ) { tasks, subjects, filter, now ->
        buildTasksUiState(now, tasks, subjects, filter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState(tasks = emptyList()),
    )

    fun selectFilter(value: TaskFilter) {
        filter.value = value
    }

    /** Checks or unchecks a task. The list updates by itself because it observes the database. */
    fun toggleDone(taskId: Int) {
        val task = uiState.value.tasks.firstOrNull { it.id == taskId } ?: return
        viewModelScope.launch {
            taskRepository.setStatus(taskId, if (task.isDone) TaskStatus.NOT_DONE else TaskStatus.DONE)
            // TODO(reminder): cancel this task's pending reminders when it becomes DONE (and re-schedule on undo).
        }
    }
}
