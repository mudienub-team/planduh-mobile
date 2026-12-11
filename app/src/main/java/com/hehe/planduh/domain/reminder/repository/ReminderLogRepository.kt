package com.hehe.planduh.domain.reminder.repository

import com.hehe.planduh.domain.reminder.model.ReminderLog
import com.hehe.planduh.domain.reminder.model.ReminderRequest
import java.time.LocalDateTime
import kotlinx.coroutines.flow.Flow

/** History of reminders that already fired, per account. Only the most recent [KEEP_LATEST] are kept. */
interface ReminderLogRepository {
    /** Newest first. */
    fun observeAll(userId: Int): Flow<List<ReminderLog>>
    fun observeUnreadCount(userId: Int): Flow<Int>

    /** Stores [request] as fired at [firedAt] (unread) and drops the oldest entries beyond [KEEP_LATEST]. */
    suspend fun record(userId: Int, request: ReminderRequest, firedAt: LocalDateTime)
    suspend fun markRead(id: Int)
    suspend fun markAllRead(userId: Int)

    companion object {
        const val KEEP_LATEST = 100
    }
}
