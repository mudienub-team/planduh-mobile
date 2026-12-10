package com.hehe.planduh.ui.screens.profile

/**
 * Sample content (taken from the design). Used by @Preview and, until the data layer is connected,
 * by ProfileRoute (see the TODOs there).
 */
internal object ProfilePlaceholder {
    val state = ProfileUiState(
        user = ProfileUserUi(name = "Rina Anggraeni", subtitle = "rina@email.com · Login aktif"),
        periods = listOf(
            PeriodUi(
                id = 1, name = "Semester Ganjil 2026/2027",
                summary = "6 mapel · 24 jadwal · 5 tugas", isActive = true,
            ),
            PeriodUi(
                id = 2, name = "Semester Genap 2025/2026",
                summary = "Arsip · pengingat nonaktif", isActive = false,
            ),
        ),
        settings = listOf(
            SettingUi(ProfileSetting.Reminder, "Pengingat & Alarm", "Suara alarm, tunda & default pengingat"),
            SettingUi(ProfileSetting.ConflictDetection, "Deteksi Bentrok Jadwal", "Aktif"),
            SettingUi(ProfileSetting.Backup, "Backup & Pemulihan", "Cadangkan data lokal"),
            SettingUi(ProfileSetting.Calendar, "Kalender Aktivitas", "Jadwal, tugas & pengingat"),
        ),
    )
}
