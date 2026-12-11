package com.hehe.planduh.domain.reminder.model

import java.time.LocalDateTime

/** One reminder that already fired (a notification or a ringing alarm). Shown in the bell's "Riwayat Pengingat". */
data class ReminderLog(
    val id: Int,
    val userId: Int,
    /** Key of the [ReminderRequest] that fired ("task:12:deadline:notif"). */
    val reminderKey: String,
    val source: ReminderSource,
    /** Id of the task or the schedule that caused it; null when the key carries none. */
    val refId: Int?,
    val title: String,
    val body: String,
    val isAlarm: Boolean,
    val firedAt: LocalDateTime,
    val isRead: Boolean = false,
)

/** The task or schedule id inside a key like "task:12:deadline:notif" or "schedule:3:2026-11-19:start:alarm". */
val ReminderRequest.refId: Int?
    get() = key.split(':').getOrNull(1)?.toIntOrNull()
