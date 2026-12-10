package com.hehe.planduh.domain.repository

import com.hehe.planduh.domain.model.AlarmSound
import com.hehe.planduh.domain.model.AppSettings
import com.hehe.planduh.domain.model.ReminderOffset
import com.hehe.planduh.domain.model.ReminderSource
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

    /** Values outside [com.hehe.planduh.domain.model.SNOOZE_OPTIONS_MINUTES] are ignored. */
    suspend fun setSnoozeMinutes(minutes: Int)

    /** Values outside [com.hehe.planduh.domain.model.RING_OPTIONS_MINUTES] are ignored. */
    suspend fun setAlarmRingMinutes(minutes: Int)
}
