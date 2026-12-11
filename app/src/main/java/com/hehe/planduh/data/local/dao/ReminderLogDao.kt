package com.hehe.planduh.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.hehe.planduh.data.local.entity.ReminderLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderLogDao {
    @Query("SELECT * FROM reminder_logs WHERE user_id = :userId ORDER BY fired_at DESC, id DESC")
    fun observeAll(userId: Int): Flow<List<ReminderLogEntity>>

    @Query("SELECT COUNT(*) FROM reminder_logs WHERE user_id = :userId AND is_read = 0")
    fun observeUnreadCount(userId: Int): Flow<Int>

    @Insert
    suspend fun insert(log: ReminderLogEntity): Long

    @Query("UPDATE reminder_logs SET is_read = 1 WHERE id = :id")
    suspend fun markRead(id: Int)

    @Query("UPDATE reminder_logs SET is_read = 1 WHERE user_id = :userId AND is_read = 0")
    suspend fun markAllRead(userId: Int)

    /** Keeps only the [keep] newest rows of the account. */
    @Query(
        """
        DELETE FROM reminder_logs
        WHERE user_id = :userId AND id NOT IN (
            SELECT id FROM reminder_logs WHERE user_id = :userId ORDER BY fired_at DESC, id DESC LIMIT :keep
        )
        """,
    )
    suspend fun prune(userId: Int, keep: Int)
}
