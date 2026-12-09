package com.hehe.planduh.ui.screens.tasks.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.model.ReminderOffset
import com.hehe.planduh.domain.model.ReminderUnit
import com.hehe.planduh.domain.model.Subject
import com.hehe.planduh.domain.model.Task
import com.hehe.planduh.domain.model.TaskStatus
import com.hehe.planduh.domain.repository.SettingsRepository
import com.hehe.planduh.domain.repository.SubjectRepository
import com.hehe.planduh.domain.repository.TaskRepository
import com.hehe.planduh.ui.screens.schedule.form.SubjectOption
import com.hehe.planduh.util.deviceNow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Edit mode only: has the task been read from the database yet? Add mode starts as [Ready]. */
private enum class LoadStatus { Loading, Ready, Missing }

private const val MAX_TITLE = 100
private const val MAX_REMINDER_DIGITS = 3

class FormTaskViewModel(
    private val taskRepository: TaskRepository,
    subjectRepository: SubjectRepository,
    private val settingsRepository: SettingsRepository,
    /** Id of the task to edit. Null = the form creates a new task. */
    private val taskId: Int? = null,
    userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
    private val nowProvider: () -> LocalDateTime = ::deviceNow,
) : ViewModel() {

    private val form = MutableStateFlow(FormTaskUiState())
    private val loadStatus = MutableStateFlow(if (taskId == null) LoadStatus.Ready else LoadStatus.Loading)

    /** The task being edited, as read from the database (keeps its status and given date on save). */
    private var existing: Task? = null
    private var saving = false

    val uiState: StateFlow<FormTaskUiState> = combine(
        form,
        loadStatus,
        subjectRepository.observeInActivePeriod(userId),
    ) { input, status, subjects ->
        buildState(input, status, subjects)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(FormTaskUiState(), loadStatus.value, emptyList()),
    )

    init {
        if (taskId != null) loadExisting(taskId) else applyDefaultReminders()
    }

    /** A new task starts with the default reminder offsets from Profil > Pengingat & Alarm (switches stay off). */
    private fun applyDefaultReminders() {
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            form.update {
                it.copy(
                    deadlineReminderAmount = settings.defaultDeadlineReminder.amount.toString(),
                    deadlineReminderUnit = settings.defaultDeadlineReminder.unit,
                    planReminderAmount = settings.defaultPlanReminder.amount.toString(),
                    planReminderUnit = settings.defaultPlanReminder.unit,
                )
            }
        }
    }

    /** Fills the form with the task being edited (read once; later edits live in [form]). */
    private fun loadExisting(id: Int) {
        viewModelScope.launch {
            val task = taskRepository.getById(id)
            if (task == null) {
                loadStatus.value = LoadStatus.Missing
                return@launch
            }
            existing = task
            form.value = FormTaskUiState(
                title = task.title,
                subjectId = task.subjectId,
                description = task.description.orEmpty(),
                deadlineDate = task.deadline?.toLocalDate(),
                deadlineTime = task.deadline?.toLocalTime(),
                deadlineReminderEnabled = task.deadlineReminder != null,
                deadlineReminderAmount = task.deadlineReminder?.amount?.toString() ?: "30",
                deadlineReminderUnit = task.deadlineReminder?.unit ?: ReminderUnit.MINUTE,
                planDate = task.planAt?.toLocalDate(),
                planTime = task.planAt?.toLocalTime(),
                planReminderEnabled = task.planReminder != null,
                planReminderAmount = task.planReminder?.amount?.toString() ?: "1",
                planReminderUnit = task.planReminder?.unit ?: ReminderUnit.HOUR,
            )
            loadStatus.value = LoadStatus.Ready
        }
    }

    fun setTitle(value: String) = form.update { it.copy(title = value.take(MAX_TITLE)) }
    fun selectSubject(id: Int) = form.update { it.copy(subjectId = id) }
    fun setDescription(value: String) = form.update { it.copy(description = value) }
    fun setDeadlineDate(date: LocalDate) = form.update { it.copy(deadlineDate = date) }
    fun setDeadlineTime(time: LocalTime?) = form.update { it.copy(deadlineTime = time) }
    fun setDeadlineReminderEnabled(on: Boolean) = form.update { it.copy(deadlineReminderEnabled = on) }
    fun setDeadlineReminderAmount(value: String) =
        form.update { it.copy(deadlineReminderAmount = value.filter(Char::isDigit).take(MAX_REMINDER_DIGITS)) }
    fun setDeadlineReminderUnit(unit: ReminderUnit) = form.update { it.copy(deadlineReminderUnit = unit) }
    fun setPlanDate(date: LocalDate) = form.update { it.copy(planDate = date) }
    fun setPlanTime(time: LocalTime?) = form.update { it.copy(planTime = time) }
    fun setPlanReminderEnabled(on: Boolean) = form.update { it.copy(planReminderEnabled = on) }
    fun setPlanReminderAmount(value: String) =
        form.update { it.copy(planReminderAmount = value.filter(Char::isDigit).take(MAX_REMINDER_DIGITS)) }
    fun setPlanReminderUnit(unit: ReminderUnit) = form.update { it.copy(planReminderUnit = unit) }

    /** Saves the task (insert, or update in edit mode), then calls [onSaved]. */
    fun save(onSaved: () -> Unit) {
        val input = form.value
        if (!uiState.value.canSave || saving) return
        val subjectId = input.subjectId ?: return
        val deadline = dateTimeOf(input.deadlineDate, input.deadlineTime) ?: return
        val planAt = dateTimeOf(input.planDate, input.planTime)
        saving = true
        viewModelScope.launch {
            try {
                taskRepository.save(
                    Task(
                        id = taskId ?: 0, // 0 = insert, an existing id = update (the DAO upserts)
                        subjectId = subjectId,
                        title = input.title.trim(),
                        description = input.description.trim().ifBlank { null },
                        givenDate = existing?.givenDate ?: nowProvider().toLocalDate(),
                        deadline = deadline,
                        status = existing?.status ?: TaskStatus.NOT_DONE,
                        planAt = planAt,
                        deadlineReminder = if (input.deadlineReminderEnabled) {
                            reminderOf(input.deadlineReminderAmount, input.deadlineReminderUnit)
                        } else null,
                        // A plan reminder only makes sense when there is a plan.
                        planReminder = if (input.planReminderEnabled && planAt != null) {
                            reminderOf(input.planReminderAmount, input.planReminderUnit)
                        } else null,
                    ),
                )
                // TODO(reminder): schedule the notifications at task.deadlineReminderAt / task.planReminderAt
                //   (domain/logic/TaskReminders.kt) and replace the old ones when editing. Needs the notification
                //   permission on Android 13+ and an alarm (AlarmManager or WorkManager).
                onSaved()
            } finally {
                saving = false
            }
        }
    }

    /** Edit mode: deletes the task being edited, then calls [onDeleted]. */
    fun delete(onDeleted: () -> Unit) {
        val task = existing ?: return
        if (saving) return
        saving = true
        viewModelScope.launch {
            try {
                taskRepository.delete(task)
                // TODO(reminder): cancel this task's pending reminders.
                onDeleted()
            } finally {
                saving = false
            }
        }
    }

    private fun buildState(input: FormTaskUiState, status: LoadStatus, subjects: List<Subject>): FormTaskUiState {
        val planError = planErrorOf(input)
        val deadlineReminderInvalid = input.deadlineReminderEnabled && reminderOf(input.deadlineReminderAmount, input.deadlineReminderUnit) == null
        val planReminderInvalid = input.planReminderEnabled && dateTimeOf(input.planDate, input.planTime) != null &&
                reminderOf(input.planReminderAmount, input.planReminderUnit) == null
        return input.copy(
            subjects = subjects.map { SubjectOption(it.id, it.name) },
            planError = planError,
            deadlineReminderInvalid = deadlineReminderInvalid,
            planReminderInvalid = planReminderInvalid,
            canSave = status == LoadStatus.Ready &&
                    input.title.isNotBlank() &&
                    input.subjectId != null &&
                    input.deadlineDate != null && input.deadlineTime != null &&
                    planError == null && !deadlineReminderInvalid && !planReminderInvalid,
            isEditing = taskId != null,
            isLoading = status == LoadStatus.Loading,
            notFound = status == LoadStatus.Missing,
        )
    }

    /** The plan is optional, but date and time go together and it must be before the deadline. */
    private fun planErrorOf(input: FormTaskUiState): String? {
        if ((input.planDate != null) != (input.planTime != null)) {
            return "Isi tanggal dan jam rencana pengerjaan"
        }
        val plan = dateTimeOf(input.planDate, input.planTime)
        val deadline = dateTimeOf(input.deadlineDate, input.deadlineTime)
        if (plan != null && deadline != null && plan.isAfter(deadline)) {
            return "Rencana pengerjaan harus sebelum deadline"
        }
        return null
    }

    private fun dateTimeOf(date: LocalDate?, time: LocalTime?): LocalDateTime? =
        if (date != null && time != null) LocalDateTime.of(date, time) else null

    /** "30" + unit -> offset; blank or 0 -> null (invalid). */
    private fun reminderOf(amount: String, unit: ReminderUnit): ReminderOffset? =
        amount.toIntOrNull()?.takeIf { it > 0 }?.let { ReminderOffset(it, unit) }
}
