package com.hehe.planduh.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@Entity(
    tableName = "schedules",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subject_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("subject_id"), Index("day_of_week")],
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "subject_id") val subjectId: Int,
    /** Stored as 1-7 (1 = Monday). */
    @ColumnInfo(name = "day_of_week") val dayOfWeek: DayOfWeek,
    @ColumnInfo(name = "start_time") val startTime: LocalTime,
    @ColumnInfo(name = "end_time") val endTime: LocalTime? = null,
    val room: String? = null,
    @ColumnInfo(name = "teacher_name") val teacherName: String? = null,
    /** Added in DB v2. Both null = repeats every week with no end date. */
    @ColumnInfo(name = "start_date") val startDate: LocalDate? = null,
    @ColumnInfo(name = "end_date") val endDate: LocalDate? = null,
    /** Added in DB v4: alarm before the class starts. */
    @ColumnInfo(name = "reminder_before_start", defaultValue = "0") val reminderBeforeStart: Boolean = false,
    /** Added in DB v4: alarm when the class ends. */
    @ColumnInfo(name = "reminder_at_end", defaultValue = "0") val reminderAtEnd: Boolean = false,
)
