package com.hehe.planduh.domain.schedule.repository

import com.hehe.planduh.domain.schedule.model.Schedule
import java.time.DayOfWeek
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    fun observeAll(): Flow<List<Schedule>>
    fun observeByDay(day: DayOfWeek): Flow<List<Schedule>>
    fun observeBySubject(subjectId: Int): Flow<List<Schedule>>
    suspend fun save(schedule: Schedule): Int
    suspend fun delete(schedule: Schedule)
}
