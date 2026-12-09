package com.hehe.planduh.data.repository

import android.content.Context
import com.hehe.planduh.domain.model.AppSettings
import com.hehe.planduh.domain.model.ReminderOffset
import com.hehe.planduh.domain.model.ReminderUnit
import com.hehe.planduh.domain.repository.SettingsRepository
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

    override suspend fun setConflictDetectionEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        prefs.edit().putBoolean(KEY_CONFLICT_DETECTION, enabled).apply()
        state.value = read()
    }

    override suspend fun setDefaultReminders(deadline: ReminderOffset, plan: ReminderOffset) =
        withContext(Dispatchers.IO) {
            prefs.edit()
                .putInt(KEY_DEADLINE_AMOUNT, deadline.amount.coerceIn(MIN_AMOUNT, MAX_AMOUNT))
                .putString(KEY_DEADLINE_UNIT, deadline.unit.name)
                .putInt(KEY_PLAN_AMOUNT, plan.amount.coerceIn(MIN_AMOUNT, MAX_AMOUNT))
                .putString(KEY_PLAN_UNIT, plan.unit.name)
                .apply()
            state.value = read()
        }

    private fun read(): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            conflictDetectionEnabled = prefs.getBoolean(KEY_CONFLICT_DETECTION, defaults.conflictDetectionEnabled),
            defaultDeadlineReminder = readOffset(KEY_DEADLINE_AMOUNT, KEY_DEADLINE_UNIT, defaults.defaultDeadlineReminder),
            defaultPlanReminder = readOffset(KEY_PLAN_AMOUNT, KEY_PLAN_UNIT, defaults.defaultPlanReminder),
        )
    }

    private fun readOffset(amountKey: String, unitKey: String, fallback: ReminderOffset): ReminderOffset {
        val amount = prefs.getInt(amountKey, fallback.amount).coerceIn(MIN_AMOUNT, MAX_AMOUNT)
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
        const val MIN_AMOUNT = 1
        const val MAX_AMOUNT = 999
    }
}
