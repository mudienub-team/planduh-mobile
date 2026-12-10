package com.hehe.planduh.domain.task.model

import com.hehe.planduh.domain.reminder.model.ReminderOffset
import java.time.LocalDate
import java.time.LocalDateTime

enum class TaskStatus { NOT_DONE, DONE }

data class Task(
    val id: Int,
    val subjectId: Int,
    val title: String,
    val description: String? = null,
    val givenDate: LocalDate? = null,
    val deadline: LocalDateTime? = null,
    val status: TaskStatus,
    /** When the student plans to work on the task ("rencana pengerjaan"). Optional. */
    val planAt: LocalDateTime? = null,
    val deadlineReminder: ReminderOffset? = null,
    val planReminder: ReminderOffset? = null,
)
