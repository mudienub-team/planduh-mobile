package com.hehe.planduh.ui.screens.notifications

import androidx.compose.runtime.Immutable
import com.hehe.planduh.domain.reminder.model.ReminderSource

/** Where tapping an entry leads: the edit form of a task or of a schedule. */
sealed interface NotificationTarget {
    data class Task(val id: Int) : NotificationTarget
    data class Schedule(val id: Int) : NotificationTarget
}

enum class AttentionKind { Overdue, MissedPlan, Clash }

/** One "Perlu Perhatian" entry. */
@Immutable
data class AttentionUi(
    val key: String,
    val kind: AttentionKind,
    val title: String,
    val detail: String,
    val target: NotificationTarget,
)

/** One "Riwayat Pengingat" entry. [target] is null when the task or schedule no longer exists. */
@Immutable
data class ReminderHistoryUi(
    val id: Int,
    val title: String,
    val detail: String,
    val timeText: String,
    val source: ReminderSource,
    val isAlarm: Boolean,
    val isRead: Boolean,
    val target: NotificationTarget?,
)

data class NotificationsUiState(
    val attention: List<AttentionUi> = emptyList(),
    val history: List<ReminderHistoryUi> = emptyList(),
) {
    val unreadCount: Int get() = history.count { !it.isRead }
}
