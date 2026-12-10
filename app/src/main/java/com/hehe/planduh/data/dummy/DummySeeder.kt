package com.hehe.planduh.data.dummy

import com.hehe.planduh.domain.period.repository.PeriodRepository
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.repository.TaskRepository
import com.hehe.planduh.util.deviceNow
import java.time.LocalDateTime
import kotlinx.coroutines.flow.first

/**
 * TEMPORARY, debug builds only: copies [DummyData] into Room once, so every screen reads real rows
 * from the database. Nothing here is read by the UI directly.
 * Delete this once the screens that create periods / subjects / tasks exist.
 */
object DummySeeder {
    suspend fun seedIfEmpty(
        userId: Int,
        periods: PeriodRepository,
        subjects: SubjectRepository,
        schedules: ScheduleRepository,
        tasks: TaskRepository,
        now: LocalDateTime = deviceNow(),
    ) {
        // Order matters: foreign keys (period -> subject -> schedule / task).
        if (periods.observeAll(userId).first().isEmpty()) {
            DummyData.periods.forEach { periods.save(it) }
            DummyData.subjects.forEach { subjects.save(it) }
            DummyData.schedules.forEach { schedules.save(it) }
        }

        // Also covers databases created before tasks were seeded (there is no UI to add tasks yet).
        if (tasks.observeAll().first().isEmpty()) {
            val inActivePeriod = subjects.observeInActivePeriod(userId).first()
            DummyData.tasksFor(now, inActivePeriod).forEach { tasks.save(it) }
        }
    }
}
