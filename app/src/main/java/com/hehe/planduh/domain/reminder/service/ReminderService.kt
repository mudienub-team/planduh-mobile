package com.hehe.planduh.domain.reminder.service

import android.content.Context
import com.hehe.planduh.domain.reminder.logic.planReminders
import com.hehe.planduh.domain.reminder.scheduler.ReminderScheduler
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.repository.TaskRepository
import com.hehe.planduh.util.deviceNow
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Keeps AlarmManager in step with the database.
 *
 * It watches tasks, schedules and subjects in Room, plans every reminder that is still ahead
 * ([planReminders]), cancels the ones that no longer apply (task done or deleted, time changed, schedule removed)
 * and sets the rest. Screens never schedule anything themselves: saving, editing or deleting is enough.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReminderService(
    context: Context,
    taskRepository: TaskRepository,
    subjectRepository: SubjectRepository,
    scheduleRepository: ScheduleRepository,
    private val scheduler: ReminderScheduler,
    /** The signed-in account (null = nobody). Signing out cancels every reminder, a new account plans its own. */
    currentUserId: Flow<Int?>,
    private val now: () -> LocalDateTime = ::deviceNow,
) {
    private class Snapshot(val tasks: List<Task>, val schedules: List<Schedule>, val subjects: List<Subject>)

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val mutex = Mutex()

    // Only subjects of the signed-in account's active period count: tasks and schedules of other accounts or of an
    // archived period get no reminders.
    private val snapshots: Flow<Snapshot> = currentUserId.flatMapLatest { userId ->
        if (userId == null) {
            flowOf(Snapshot(emptyList(), emptyList(), emptyList()))
        } else {
            combine(
                taskRepository.observeAll(),
                scheduleRepository.observeAll(),
                subjectRepository.observeInActivePeriod(userId),
            ) { tasks, schedules, subjects -> Snapshot(tasks, schedules, subjects) }
        }
    }

    /** Starts following the database. Call once, from Application.onCreate. */
    @OptIn(FlowPreview::class)
    fun start(scope: CoroutineScope) {
        scope.launch { snapshots.debounce(DEBOUNCE_MS).collect { apply(it) } }
    }

    /** Plans again from the current database content (after a reminder fired, a reboot, a clock change). */
    suspend fun sync() = apply(snapshots.first())

    private suspend fun apply(snapshot: Snapshot) = mutex.withLock {
        val wanted = planReminders(snapshot.tasks, snapshot.schedules, snapshot.subjects, now())
            .associateBy { it.key }
        val previous = prefs.getStringSet(KEY_SCHEDULED, emptySet()).orEmpty()
        (previous - wanted.keys).forEach(scheduler::cancel)
        wanted.values.forEach(scheduler::schedule)
        prefs.edit().putStringSet(KEY_SCHEDULED, wanted.keys.toSet()).apply()
    }

    private companion object {
        const val PREFS = "planduh_reminders"
        const val KEY_SCHEDULED = "scheduled_keys"
        const val DEBOUNCE_MS = 300L
    }
}
