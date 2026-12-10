package com.hehe.planduh.domain.settings.repository

import com.hehe.planduh.domain.reminder.model.ReminderOffset
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.domain.settings.model.AlarmSound
import com.hehe.planduh.domain.settings.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>

    /** The latest settings, readable without suspending (for the alarm service, which is not a coroutine). */
    val current: AppSettings

    suspend fun setConflictDetectionEnabled(enabled: Boolean)
    suspend fun setDefaultReminders(deadline: ReminderOffset, plan: ReminderOffset)

    /** Sets the sound of task alarms or schedule alarms, depending on [source]. */
    suspend fun setAlarmSound(source: ReminderSource, sound: AlarmSound)
    suspend fun setAlarmVibrationEnabled(enabled: Boolean)

    /** Values outside [com.hehe.planduh.domain.settings.model.SNOOZE_OPTIONS_MINUTES] are ignored. */
    suspend fun setSnoozeMinutes(minutes: Int)

    /** Values outside [com.hehe.planduh.domain.settings.model.RING_OPTIONS_MINUTES] are ignored. */
    suspend fun setAlarmRingMinutes(minutes: Int)
}
