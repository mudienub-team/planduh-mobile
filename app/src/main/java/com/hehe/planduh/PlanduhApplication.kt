package com.hehe.planduh

import android.app.Application
import android.content.pm.ApplicationInfo
import com.hehe.planduh.data.backup.BackupService
import com.hehe.planduh.data.dummy.DummySeeder
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.data.repository.NoteRepositoryImpl
import com.hehe.planduh.data.repository.PeriodRepositoryImpl
import com.hehe.planduh.data.repository.ScheduleRepositoryImpl
import com.hehe.planduh.data.repository.SettingsRepositoryImpl
import com.hehe.planduh.data.repository.SubjectRepositoryImpl
import com.hehe.planduh.data.repository.TaskRepositoryImpl
import com.hehe.planduh.data.repository.UserRepositoryImpl
import com.hehe.planduh.domain.repository.NoteRepository
import com.hehe.planduh.domain.repository.PeriodRepository
import com.hehe.planduh.domain.repository.ScheduleRepository
import com.hehe.planduh.domain.repository.SettingsRepository
import com.hehe.planduh.domain.repository.SubjectRepository
import com.hehe.planduh.domain.repository.TaskRepository
import com.hehe.planduh.domain.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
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
    val backupService: BackupService by lazy { BackupService(this, database) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // TEMPORARY: copy the dummy data into Room in debug builds only (see DummySeeder).
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            appScope.launch {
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
}
