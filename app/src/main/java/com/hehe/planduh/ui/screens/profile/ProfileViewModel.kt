package com.hehe.planduh.ui.screens.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.data.backup.BackupService
import com.hehe.planduh.data.local.PlanduhDatabase
import com.hehe.planduh.domain.period.logic.academicYearOf
import com.hehe.planduh.domain.period.logic.isValidStartYear
import com.hehe.planduh.domain.period.logic.periodName
import com.hehe.planduh.domain.period.model.Period
import com.hehe.planduh.domain.period.repository.PeriodRepository
import com.hehe.planduh.domain.schedule.model.Schedule
import com.hehe.planduh.domain.schedule.repository.ScheduleRepository
import com.hehe.planduh.domain.settings.model.AppSettings
import com.hehe.planduh.domain.settings.repository.SettingsRepository
import com.hehe.planduh.domain.subject.model.Subject
import com.hehe.planduh.domain.subject.repository.SubjectRepository
import com.hehe.planduh.domain.task.model.Task
import com.hehe.planduh.domain.task.repository.TaskRepository
import com.hehe.planduh.domain.user.repository.SessionRepository
import com.hehe.planduh.domain.user.repository.UserRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One-shot things the screen has to do once (a toast, restarting the app). */
sealed interface ProfileEvent {
    data class Message(val text: String) : ProfileEvent

    /** The database file was replaced; the app must restart to open the restored one. */
    data object RestartRequired : ProfileEvent
}

/** Everything the screen reads from Room, before it is mapped to display text. */
private data class ProfileData(
    val userName: String,
    val periods: List<Period>,
    val subjects: List<Subject>,
    val schedules: List<Schedule>,
    val tasks: List<Task>,
)

class ProfileViewModel(
    userRepository: UserRepository,
    private val periodRepository: PeriodRepository,
    subjectRepository: SubjectRepository,
    scheduleRepository: ScheduleRepository,
    taskRepository: TaskRepository,
    private val settingsRepository: SettingsRepository,
    private val backupService: BackupService,
    private val sessionRepository: SessionRepository,
    private val userId: Int = PlanduhDatabase.DEFAULT_USER_ID,
) : ViewModel() {

    private val data = combine(
        userRepository.observeName(userId),
        periodRepository.observeAll(userId),
        subjectRepository.observeInActivePeriod(userId),
        scheduleRepository.observeAll(),
        taskRepository.observeAll(),
    ) { name, periods, subjects, schedules, tasks ->
        ProfileData(name.orEmpty(), periods, subjects, schedules, tasks)
    }

    val uiState: StateFlow<ProfileUiState> = combine(data, settingsRepository.settings) { d, settings ->
        buildProfileUiState(d.userName, d.periods, d.subjects, d.schedules, d.tasks, settings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(
            user = ProfileUserUi(name = "", subtitle = ""),
            settings = settingItems(AppSettings()),
        ),
    )

    private val eventChannel = Channel<ProfileEvent>(Channel.BUFFERED)
    val events: Flow<ProfileEvent> = eventChannel.receiveAsFlow()

    // ---- Periods ----

    /** Creates "Semester [semester] [startYear]/[startYear + 1]". Optionally makes it the active period. */
    fun createPeriod(startYear: Int?, semester: String, makeActive: Boolean) {
        viewModelScope.launch {
            if (!isValidStartYear(startYear)) {
                message("Tahun mulai tidak valid")
                return@launch
            }
            val academicYear = academicYearOf(startYear!!)
            val existing = periodRepository.observeAll(userId).first()
            if (existing.any { it.semester == semester && it.academicYear == academicYear }) {
                message("Periode ini sudah ada")
                return@launch
            }
            val id = periodRepository.save(
                Period(
                    id = 0,
                    userId = userId,
                    name = periodName(semester, academicYear),
                    academicYear = academicYear,
                    semester = semester,
                    isActive = false,
                ),
            )
            // The very first period always becomes active, otherwise every screen would be empty.
            if (makeActive || existing.none { it.isActive }) periodRepository.setActive(userId, id)
            message("Periode dibuat")
        }
    }

    /** Makes [periodId] the active period. Beranda, Jadwal, Tugas and Catatan follow it automatically. */
    fun setActivePeriod(periodId: Int) {
        viewModelScope.launch {
            val period = periodRepository.observeAll(userId).first().firstOrNull { it.id == periodId } ?: return@launch
            periodRepository.setActive(userId, periodId)
            message("${period.name} sekarang aktif")
        }
    }

    /** Deletes a period with its subjects, schedules and tasks (cascade). The active period is protected. */
    fun deletePeriod(periodId: Int) {
        viewModelScope.launch {
            val period = periodRepository.observeAll(userId).first().firstOrNull { it.id == periodId } ?: return@launch
            if (period.isActive) {
                message("Periode aktif tidak bisa dihapus. Aktifkan periode lain dulu.")
                return@launch
            }
            periodRepository.delete(period)
            message("Periode dihapus")
        }
    }

    // ---- Settings ----

    fun toggleConflictDetection() {
        viewModelScope.launch {
            val current = settingsRepository.settings.first().conflictDetectionEnabled
            settingsRepository.setConflictDetectionEnabled(!current)
        }
    }

    // ---- Account ----

    /** Signs out. The app root sees the empty session and shows the account selector; data stays on the device. */
    fun signOut() = sessionRepository.signOut()

    // ---- Backup ----

    fun exportBackup(target: Uri) {
        viewModelScope.launch {
            backupService.export(target)
                .onSuccess { message("Backup tersimpan") }
                .onFailure { message("Backup gagal: ${it.message}") }
        }
    }

    fun restoreBackup(source: Uri) {
        viewModelScope.launch {
            backupService.restore(source)
                .onSuccess {
                    // The restored database may not have this account, so the next start opens the account selector.
                    sessionRepository.signOut()
                    eventChannel.send(ProfileEvent.RestartRequired)
                }
                .onFailure { message("Pemulihan gagal: ${it.message}") }
        }
    }

    private suspend fun message(text: String) = eventChannel.send(ProfileEvent.Message(text))
}
