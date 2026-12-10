package com.hehe.planduh.data.seed

import com.hehe.planduh.domain.period.repository.PeriodRepository
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.repository.TaskRepository
import com.hehe.planduh.domain.user.repository.UserRepository

/**
 * prod flavor: the real app starts empty. Accounts and data come only from the user.
 * The dev flavor has its own DataSeeder (same package and signature) in src/dev.
 */
@Suppress("UNUSED_PARAMETER")
object DataSeeder {
    suspend fun seed(
        users: UserRepository,
        periods: PeriodRepository,
        subjects: SubjectRepository,
        schedules: ScheduleRepository,
        tasks: TaskRepository,
    ) = Unit
}
