package com.hehe.planduh.data.repository

import android.content.Context
import com.hehe.planduh.domain.reminder.model.ReminderOffset
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.domain.reminder.model.ReminderUnit
import com.hehe.planduh.domain.settings.model.AlarmSound
import com.hehe.planduh.domain.settings.model.AppSettings
import com.hehe.planduh.domain.settings.model.MAX_REMINDER_AMOUNT
import com.hehe.planduh.domain.settings.model.MIN_REMINDER_AMOUNT
import com.hehe.planduh.domain.settings.model.RING_OPTIONS_MINUTES
import com.hehe.planduh.domain.settings.model.SNOOZE_OPTIONS_MINUTES
import com.hehe.planduh.domain.settings.model.alarmSoundFromStored
import com.hehe.planduh.domain.settings.model.toStoredValue
import com.hehe.planduh.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/** Stores the settings in SharedPreferences (a handful of small values, so no DataStore dependency). */
class SettingsRepositoryImpl(context: Context) : SettingsRepository {
    private val prefs = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())

    override val settings: Flow<AppSettings> = state.asStateFlow()

    override val current: AppSettings get() = state.value

    override suspend fun setConflictDetectionEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        prefs.edit().putBoolean(KEY_CONFLICT_DETECTION, enabled).apply()
        state.value = read()
    }

    override suspend fun setDefaultReminders(deadline: ReminderOffset, plan: ReminderOffset) =
        withContext(Dispatchers.IO) {
            prefs.edit()
                .putInt(KEY_DEADLINE_AMOUNT, deadline.amount.coerceIn(MIN_REMINDER_AMOUNT, MAX_REMINDER_AMOUNT))
                .putString(KEY_DEADLINE_UNIT, deadline.unit.name)
                .putInt(KEY_PLAN_AMOUNT, plan.amount.coerceIn(MIN_REMINDER_AMOUNT, MAX_REMINDER_AMOUNT))
                .putString(KEY_PLAN_UNIT, plan.unit.name)
                .apply()
            state.value = read()
        }

    override suspend fun setAlarmSound(source: ReminderSource, sound: AlarmSound) = withContext(Dispatchers.IO) {
        val key = when (source) {
            ReminderSource.TASK -> KEY_TASK_SOUND
            ReminderSource.SCHEDULE -> KEY_SCHEDULE_SOUND
        }
        prefs.edit().putString(key, sound.toStoredValue()).apply()
        state.value = read()
    }

    override suspend fun setAlarmVibrationEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        prefs.edit().putBoolean(KEY_ALARM_VIBRATION, enabled).apply()
        state.value = read()
    }

    override suspend fun setSnoozeMinutes(minutes: Int) {
        if (minutes !in SNOOZE_OPTIONS_MINUTES) return
        withContext(Dispatchers.IO) {
            prefs.edit().putInt(KEY_SNOOZE_MINUTES, minutes).apply()
            state.value = read()
        }
    }

    override suspend fun setAlarmRingMinutes(minutes: Int) {
        if (minutes !in RING_OPTIONS_MINUTES) return
        withContext(Dispatchers.IO) {
            prefs.edit().putInt(KEY_RING_MINUTES, minutes).apply()
            state.value = read()
        }
    }

    private fun read(): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            conflictDetectionEnabled = prefs.getBoolean(KEY_CONFLICT_DETECTION, defaults.conflictDetectionEnabled),
            defaultDeadlineReminder = readOffset(KEY_DEADLINE_AMOUNT, KEY_DEADLINE_UNIT, defaults.defaultDeadlineReminder),
            defaultPlanReminder = readOffset(KEY_PLAN_AMOUNT, KEY_PLAN_UNIT, defaults.defaultPlanReminder),
            taskAlarmSound = alarmSoundFromStored(prefs.getString(KEY_TASK_SOUND, null)),
            scheduleAlarmSound = alarmSoundFromStored(prefs.getString(KEY_SCHEDULE_SOUND, null)),
            alarmVibrationEnabled = prefs.getBoolean(KEY_ALARM_VIBRATION, defaults.alarmVibrationEnabled),
            snoozeMinutes = prefs.getInt(KEY_SNOOZE_MINUTES, defaults.snoozeMinutes)
                .takeIf { it in SNOOZE_OPTIONS_MINUTES } ?: defaults.snoozeMinutes,
            alarmRingMinutes = prefs.getInt(KEY_RING_MINUTES, defaults.alarmRingMinutes)
                .takeIf { it in RING_OPTIONS_MINUTES } ?: defaults.alarmRingMinutes,
        )
    }

    private fun readOffset(amountKey: String, unitKey: String, fallback: ReminderOffset): ReminderOffset {
        val amount = prefs.getInt(amountKey, fallback.amount).coerceIn(MIN_REMINDER_AMOUNT, MAX_REMINDER_AMOUNT)
        val unit = prefs.getString(unitKey, null)
            ?.let { name -> runCatching { ReminderUnit.valueOf(name) }.getOrNull() }
            ?: fallback.unit
        return ReminderOffset(amount, unit)
    }

    private companion object {
        const val FILE_NAME = "planduh_settings"
        const val KEY_CONFLICT_DETECTION = "conflict_detection"
        const val KEY_DEADLINE_AMOUNT = "deadline_reminder_amount"
        const val KEY_DEADLINE_UNIT = "deadline_reminder_unit"
        const val KEY_PLAN_AMOUNT = "plan_reminder_amount"
        const val KEY_PLAN_UNIT = "plan_reminder_unit"
        const val KEY_TASK_SOUND = "task_alarm_sound"
        const val KEY_SCHEDULE_SOUND = "schedule_alarm_sound"
        const val KEY_ALARM_VIBRATION = "alarm_vibration"
        const val KEY_SNOOZE_MINUTES = "alarm_snooze_minutes"
        const val KEY_RING_MINUTES = "alarm_ring_minutes"
    }
}
