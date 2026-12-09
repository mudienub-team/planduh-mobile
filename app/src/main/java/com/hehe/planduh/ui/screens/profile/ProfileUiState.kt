package com.hehe.planduh.ui.screens.profile

import androidx.compose.runtime.Immutable
import com.hehe.planduh.domain.model.AppSettings
import com.hehe.planduh.domain.model.ReminderOffset

/** Account card at the top of the screen. All text is already formatted. */
@Immutable
data class ProfileUserUi(
    val name: String,
    /** "rina@email.com · Login aktif" */
    val subtitle: String,
)

/** Display-ready study period card. */
@Immutable
data class PeriodUi(
    val id: Int,
    /** "Semester Ganjil 2026/2027" */
    val name: String,
    /** Active: "6 mapel · 24 jadwal · 5 tugas". Archived: "Arsip · pengingat nonaktif". */
    val summary: String,
    val isActive: Boolean,
)

/** Rows of the "Pengaturan" list, in display order. */
enum class ProfileSetting { Reminder, ConflictDetection, Backup, Calendar }

@Immutable
data class SettingUi(
    val setting: ProfileSetting,
    val title: String,
    /** "Atur default pengingat", "Aktif", ... */
    val subtitle: String,
)

/** State of the Profil & Periode screen. */
@Immutable
data class ProfileUiState(
    val user: ProfileUserUi,
    val periods: List<PeriodUi> = emptyList(),
    val settings: List<SettingUi> = emptyList(),
    /** Current defaults, used as the starting values of the "Pengingat & Alarm" dialog. */
    val defaultDeadlineReminder: ReminderOffset = AppSettings().defaultDeadlineReminder,
    val defaultPlanReminder: ReminderOffset = AppSettings().defaultPlanReminder,
)
