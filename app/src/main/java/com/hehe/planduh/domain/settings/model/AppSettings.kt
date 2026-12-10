package com.hehe.planduh.domain.settings.model

import com.hehe.planduh.domain.reminder.model.ReminderOffset
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.domain.reminder.model.ReminderUnit

/** Allowed values of the "Durasi tunda" setting, in minutes. The first one is the default. */
val SNOOZE_OPTIONS_MINUTES = listOf(5, 10, 15)

/** Allowed values of the "Lama berbunyi" setting, in minutes. The first one is the default. */
val RING_OPTIONS_MINUTES = listOf(1, 3, 5)

const val MIN_REMINDER_AMOUNT = 1
const val MAX_REMINDER_AMOUNT = 999

/** User settings that are not part of the study data (kept outside Room, so a backup does not carry them). */
data class AppSettings(
    val conflictDetectionEnabled: Boolean = true,
    /** Default value of "Pengingat deadline" in the Tambah Tugas form. */
    val defaultDeadlineReminder: ReminderOffset = ReminderOffset(30, ReminderUnit.MINUTE),
    /** Default value of "Pengingat rencana" in the Tambah Tugas form. */
    val defaultPlanReminder: ReminderOffset = ReminderOffset(1, ReminderUnit.HOUR),
    /** Sound of the alarms that belong to a task (deadline and plan reminders). */
    val taskAlarmSound: AlarmSound = AlarmSound.SystemDefault,
    /** Sound of the alarms that belong to a class schedule (before start, at the end). */
    val scheduleAlarmSound: AlarmSound = AlarmSound.SystemDefault,
    val alarmVibrationEnabled: Boolean = true,
    /** "Tunda" pushes a ringing alarm back by this many minutes. One of [SNOOZE_OPTIONS_MINUTES]. */
    val snoozeMinutes: Int = SNOOZE_OPTIONS_MINUTES.first(),
    /** A ringing alarm stops by itself (and becomes a notification) after this many minutes. One of [RING_OPTIONS_MINUTES]. */
    val alarmRingMinutes: Int = RING_OPTIONS_MINUTES.first(),
) {
    /** The sound setting for the kind of alarm that is ringing. */
    fun alarmSoundFor(source: ReminderSource): AlarmSound = when (source) {
        ReminderSource.TASK -> taskAlarmSound
        ReminderSource.SCHEDULE -> scheduleAlarmSound
    }
}
