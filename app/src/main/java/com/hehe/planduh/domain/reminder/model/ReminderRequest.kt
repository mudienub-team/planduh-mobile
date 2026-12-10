package com.hehe.planduh.domain.reminder.model

import java.time.LocalDateTime

/** What a reminder is about. Decides which alarm sound setting is used. */
enum class ReminderSource { TASK, SCHEDULE }

/**
 * One notification or alarm that must fire at [triggerAt] (device local time).
 *
 * [key] is stable for the same thing ("task:12:deadline:notif"), so planning again gives the same keys and the
 * scheduler can replace or cancel exactly the right alarm.
 */
data class ReminderRequest(
    val key: String,
    val triggerAt: LocalDateTime,
    val title: String,
    val text: String,
    /** false = a normal notification, true = a ringing alarm (sound, vibration, full screen). */
    val isAlarm: Boolean,
    /** Whether a task or a class schedule caused this reminder. */
    val source: ReminderSource = ReminderSource.TASK,
)
