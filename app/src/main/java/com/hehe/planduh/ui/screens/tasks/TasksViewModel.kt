package com.hehe.planduh.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.model.Task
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
    private val query = MutableStateFlow("")
    private val subjectId = MutableStateFlow<Int?>(null)

    // Rebuilt when tasks, subjects, a filter or the search text change, and at the start of every minute
    // ("Besok" -> "Hari ini").
    val uiState: StateFlow<TasksUiState> = combine(
        taskRepository.observeAll(),
        subjectRepository.observeInActivePeriod(userId),
        filter,
        query,
        subjectId,
        deviceMinuteTicker(nowProvider),
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        buildTasksUiState(
            now = values[5] as LocalDateTime,
            tasks = values[0] as List<Task>,
            subjects = values[1] as List<Subject>,
            filter = values[2] as TaskFilter,
            query = values[3] as String,
            subjectId = values[4] as Int?,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState(tasks = emptyList()),
    )

    fun selectFilter(value: TaskFilter) {
        filter.value = value
    }

    fun setQuery(value: String) {
        query.value = value
    }

    /** Filters by one subject; null shows every subject. */
    fun selectSubject(value: Int?) {
        subjectId.value = value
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
