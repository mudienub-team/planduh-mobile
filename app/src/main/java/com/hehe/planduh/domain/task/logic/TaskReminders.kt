package com.hehe.planduh.domain.task.logic

import com.hehe.planduh.domain.task.model.Task
import java.time.LocalDateTime

/** When the "Pengingat deadline" fires, or null if it is off or the task has no deadline. */
val Task.deadlineReminderAt: LocalDateTime?
    get() = deadline?.let { d -> deadlineReminder?.before(d) }

/** When the "Pengingat rencana" fires, or null if it is off or the task has no plan. */
val Task.planReminderAt: LocalDateTime?
    get() = planAt?.let { p -> planReminder?.before(p) }
