package com.hehe.planduh.ui.screens.profile

import com.hehe.planduh.domain.model.AppSettings
import com.hehe.planduh.domain.model.Period
import com.hehe.planduh.domain.model.Schedule
import com.hehe.planduh.domain.model.Subject
import com.hehe.planduh.domain.model.Task

/**
 * Maps domain models to the Profil state.
 *
 * [subjects], [schedules] and [tasks] may contain rows of other periods; only the active period's
 * counts are shown (archived periods show a fixed label instead).
 */
fun buildProfileUiState(
    userName: String,
    periods: List<Period>,
    subjects: List<Subject>,
    schedules: List<Schedule>,
    tasks: List<Task>,
    settings: AppSettings = AppSettings(),
): ProfileUiState {
    val activeIds = periods.filter { it.isActive }.map { it.id }.toSet()
    val activeSubjectIds = subjects.filter { it.periodId in activeIds }.map { it.id }.toSet()
    val scheduleCount = schedules.count { it.subjectId in activeSubjectIds }
    val taskCount = tasks.count { it.subjectId in activeSubjectIds }

    val periodItems = periods
        // Active period first, then the archived ones (stable sort keeps the repository order).
        .sortedByDescending { it.isActive }
        .map { period ->
            PeriodUi(
                id = period.id,
                name = period.name,
                summary = if (period.isActive) {
                    "${activeSubjectIds.size} mapel · $scheduleCount jadwal · $taskCount tugas"
                } else {
                    // TODO(feature): show "pengingat nonaktif" only when reminders of this period are really off.
                    "Arsip · pengingat nonaktif"
                },
                isActive = period.isActive,
            )
        }

    return ProfileUiState(
        // TODO(auth): "email · Login aktif" once there is an account. UserEntity only has a name for now.
        user = ProfileUserUi(name = userName, subtitle = "Data tersimpan di perangkat"),
        periods = periodItems,
        settings = settingItems(settings),
        defaultDeadlineReminder = settings.defaultDeadlineReminder,
        defaultPlanReminder = settings.defaultPlanReminder,
    )
}

/** The "Pengaturan" rows with their current subtitles. */
fun settingItems(settings: AppSettings = AppSettings()): List<SettingUi> = listOf(
    SettingUi(ProfileSetting.Reminder, "Pengingat & Alarm", "Atur default pengingat"),
    SettingUi(
        ProfileSetting.ConflictDetection,
        "Deteksi Bentrok Jadwal",
        if (settings.conflictDetectionEnabled) "Aktif" else "Nonaktif",
    ),
    SettingUi(ProfileSetting.Backup, "Backup & Pemulihan", "Cadangkan data lokal"),
    SettingUi(ProfileSetting.Calendar, "Kalender Aktivitas", "Jadwal, tugas & pengingat"),
)
