package com.hehe.planduh

import android.app.Application
import android.content.pm.ApplicationInfo
import com.hehe.planduh.data.backup.BackupService
import com.hehe.planduh.data.dummy.DummySeeder
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.data.repository.NoteRepositoryImpl
import com.hehe.planduh.data.repository.PeriodRepositoryImpl
import com.hehe.planduh.data.repository.ScheduleRepositoryImpl
import com.hehe.planduh.data.repository.SessionRepositoryImpl
import com.hehe.planduh.data.repository.SettingsRepositoryImpl
import com.hehe.planduh.data.repository.SubjectRepositoryImpl
import com.hehe.planduh.data.repository.TaskRepositoryImpl
import com.hehe.planduh.data.repository.UserRepositoryImpl
import com.hehe.planduh.domain.note.repository.NoteRepository
import com.hehe.planduh.domain.period.repository.PeriodRepository
import com.hehe.planduh.domain.reminder.notification.ReminderNotifications
import com.hehe.planduh.domain.reminder.scheduler.ReminderScheduler
import com.hehe.planduh.domain.reminder.service.ReminderService
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.settings.repository.SettingsRepository
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.repository.TaskRepository
import com.hehe.planduh.domain.user.repository.SessionRepository
import com.hehe.planduh.domain.user.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlanduhApplication : Application() {
    // Manual DI (lazy singletons). Swap for Hilt/Koin later if needed.
    private val database: PlanduhDatabase by lazy { PlanduhDatabase.create(this) }

    val userRepository: UserRepository by lazy { UserRepositoryImpl(database.userDao()) }
    val periodRepository: PeriodRepository by lazy { PeriodRepositoryImpl(database.periodDao()) }
    val subjectRepository: SubjectRepository by lazy { SubjectRepositoryImpl(database.subjectDao()) }
    val scheduleRepository: ScheduleRepository by lazy { ScheduleRepositoryImpl(database.scheduleDao()) }
    val taskRepository: TaskRepository by lazy { TaskRepositoryImpl(database.taskDao()) }
    val noteRepository: NoteRepository by lazy { NoteRepositoryImpl(database.noteDao()) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepositoryImpl(this) }

    /** Which account is signed in. Null = the account selector is shown. */
    val sessionRepository: SessionRepository by lazy { SessionRepositoryImpl(this) }

    /** Id of the signed-in account, for ViewModels created after sign-in. [NO_USER_ID] matches no rows at all. */
    fun currentUserId(): Int = sessionRepository.currentUserId.value ?: NO_USER_ID
    val backupService: BackupService by lazy { BackupService(this, database) }

    /** Keeps notifications and alarms in step with tasks and schedules (see [ReminderService]). */
    val reminderService: ReminderService by lazy {
        ReminderService(
            context = this,
            taskRepository = taskRepository,
            subjectRepository = subjectRepository,
            scheduleRepository = scheduleRepository,
            scheduler = ReminderScheduler(this),
            currentUserId = sessionRepository.currentUserId,
        )
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        ReminderNotifications.createChannels(this)
        reminderService.start(appScope)
        // TEMPORARY: copy the dummy data into Room in debug builds only (see DummySeeder).
        // A fresh install has no account yet, so wait until the first one (id 1) is created from the account selector.
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            appScope.launch {
                userRepository.observeAll().first { users -> users.any { it.id == PlanduhDatabase.DEFAULT_USER_ID } }
                DummySeeder.seedIfEmpty(
                    userId = PlanduhDatabase.DEFAULT_USER_ID,
                    periods = periodRepository,
                    subjects = subjectRepository,
                    schedules = scheduleRepository,
                    tasks = taskRepository,
                )
            }
        }
    }

    companion object {
        const val NO_USER_ID = -1
    }
}
