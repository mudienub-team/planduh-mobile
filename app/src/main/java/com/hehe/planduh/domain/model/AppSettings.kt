package com.hehe.planduh.domain.model

/** User settings that are not part of the study data (kept outside Room, so a backup does not carry them). */
data class AppSettings(
    val conflictDetectionEnabled: Boolean = true,
    /** Default value of "Pengingat deadline" in the Tambah Tugas form. */
    val defaultDeadlineReminder: ReminderOffset = ReminderOffset(30, ReminderUnit.MINUTE),
    /** Default value of "Pengingat rencana" in the Tambah Tugas form. */
    val defaultPlanReminder: ReminderOffset = ReminderOffset(1, ReminderUnit.HOUR),
)
