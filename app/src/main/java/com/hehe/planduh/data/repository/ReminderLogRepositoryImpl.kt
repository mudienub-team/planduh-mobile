package com.hehe.planduh.data.repository

import com.hehe.planduh.data.local.dao.ReminderLogDao
import com.hehe.planduh.data.local.entity.ReminderLogEntity
import com.hehe.planduh.data.local.mapper.toDomain
import com.hehe.planduh.domain.reminder.model.ReminderLog
import com.hehe.planduh.domain.reminder.model.ReminderRequest
import com.hehe.planduh.domain.reminder.model.refId
import com.hehe.planduh.domain.reminder.repository.ReminderLogRepository
import java.time.LocalDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReminderLogRepositoryImpl(private val dao: ReminderLogDao) : ReminderLogRepository {
    override fun observeAll(userId: Int): Flow<List<ReminderLog>> =
        dao.observeAll(userId).map { list -> list.map { it.toDomain() } }

    override fun observeUnreadCount(userId: Int): Flow<Int> = dao.observeUnreadCount(userId)

    override suspend fun record(userId: Int, request: ReminderRequest, firedAt: LocalDateTime) {
        dao.insert(
            ReminderLogEntity(
                userId = userId,
                reminderKey = request.key,
                source = request.source,
                refId = request.refId,
                title = request.title,
                body = request.text,
                isAlarm = request.isAlarm,
                firedAt = firedAt,
            ),
        )
        dao.prune(userId, ReminderLogRepository.KEEP_LATEST)
    }

    override suspend fun markRead(id: Int) = dao.markRead(id)
    override suspend fun markAllRead(userId: Int) = dao.markAllRead(userId)
}
