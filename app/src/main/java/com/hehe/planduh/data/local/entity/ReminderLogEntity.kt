package com.hehe.planduh.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hehe.planduh.domain.reminder.model.ReminderSource
import java.time.LocalDateTime

@Entity(
    tableName = "reminder_logs",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("user_id", "fired_at")],
)
data class ReminderLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "user_id") val userId: Int,
    @ColumnInfo(name = "reminder_key") val reminderKey: String,
    /** Stored as enum name: TASK / SCHEDULE. */
    val source: ReminderSource,
    @ColumnInfo(name = "ref_id") val refId: Int? = null,
    val title: String,
    val body: String,
    @ColumnInfo(name = "is_alarm") val isAlarm: Boolean,
    @ColumnInfo(name = "fired_at") val firedAt: LocalDateTime,
    @ColumnInfo(name = "is_read") val isRead: Boolean = false,
)
