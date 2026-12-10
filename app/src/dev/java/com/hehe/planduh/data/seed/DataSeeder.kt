package com.hehe.planduh.data.seed

import com.hehe.planduh.data.dummy.DummyData
import com.hehe.planduh.domain.period.repository.PeriodRepository
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.repository.TaskRepository
import com.hehe.planduh.domain.user.repository.UserRepository
import com.hehe.planduh.util.deviceNow
import java.time.LocalDateTime
import kotlinx.coroutines.flow.first

/**
 * dev flavor only: creates a dummy account ([DummyData.USER_NAME]) and copies [DummyData] into Room once,
 * so every screen reads real rows from the database. The prod flavor has a no-op DataSeeder in src/prod.
 *
 * The dummy account is only created, never signed in: pick it in the account selector like any other account.
 */
object DataSeeder {
    suspend fun seed(
        users: UserRepository,
        periods: PeriodRepository,
        subjects: SubjectRepository,
        schedules: ScheduleRepository,
        tasks: TaskRepository,
        now: LocalDateTime = deviceNow(),
    ) {
        val userId = users.findByName(DummyData.USER_NAME)?.id ?: users.create(DummyData.USER_NAME)

        // Order matters: foreign keys (period -> subject -> schedule / task).
        if (periods.observeAll(userId).first().isEmpty()) {
            DummyData.periods.forEach { periods.save(it.copy(userId = userId)) }
            DummyData.subjects.forEach { subjects.save(it) }
            DummyData.schedules.forEach { schedules.save(it) }
        }

        // Also covers databases created before tasks were seeded.
        if (tasks.observeAll().first().isEmpty()) {
            val inActivePeriod = subjects.observeInActivePeriod(userId).first()
            DummyData.tasksFor(now, inActivePeriod).forEach { tasks.save(it) }
        }
    }
}
