package com.hehe.planduh.domain.reminder.model

import java.time.LocalDateTime

enum class ReminderUnit { MINUTE, HOUR, DAY }

/** "Remind me [amount] [unit] before": 30 minutes, 1 hour, 2 days. */
data class ReminderOffset(val amount: Int, val unit: ReminderUnit) {
    /** The moment the reminder fires for something that happens at [at]. */
    fun before(at: LocalDateTime): LocalDateTime = when (unit) {
        ReminderUnit.MINUTE -> at.minusMinutes(amount.toLong())
        ReminderUnit.HOUR -> at.minusHours(amount.toLong())
        ReminderUnit.DAY -> at.minusDays(amount.toLong())
    }
}
