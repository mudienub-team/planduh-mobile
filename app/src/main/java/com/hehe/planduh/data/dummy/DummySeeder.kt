package com.hehe.planduh.data.dummy

import com.hehe.planduh.domain.repository.PeriodRepository
import com.hehe.planduh.domain.repository.ScheduleRepository
import com.hehe.planduh.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.first

/**
 * TEMPORARY, debug builds only: fills an empty Room database with [DummyData] so the screens that already
 * read from Room have something to show. There is no UI to add a period / subject yet.
 * Delete this once those screens exist.
 */
object DummySeeder {
    suspend fun seedIfEmpty(
        userId: Int,
        periods: PeriodRepository,
        subjects: SubjectRepository,
        schedules: ScheduleRepository,
    ) {
        if (periods.observeAll(userId).first().isNotEmpty()) return
        // Order matters: foreign keys (period -> subject -> schedule).
        DummyData.periods.forEach { periods.save(it) }
        DummyData.subjects.forEach { subjects.save(it) }
        DummyData.schedules.forEach { schedules.save(it) }
    }
}
