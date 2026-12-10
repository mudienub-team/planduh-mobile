package com.hehe.planduh.ui.screens.settings

import androidx.compose.runtime.Immutable
import com.hehe.planduh.domain.reminder.model.ReminderOffset
import com.hehe.planduh.domain.settings.model.AlarmSound
import com.hehe.planduh.domain.settings.model.AppSettings
/** State of the Pengaturan screen: the global settings, as the screen shows them. */
@Immutable
data class SettingsUiState(
    val taskAlarmSound: AlarmSound = AppSettings().taskAlarmSound,
    val scheduleAlarmSound: AlarmSound = AppSettings().scheduleAlarmSound,
    val alarmVibrationEnabled: Boolean = AppSettings().alarmVibrationEnabled,
    val snoozeMinutes: Int = AppSettings().snoozeMinutes,
    val alarmRingMinutes: Int = AppSettings().alarmRingMinutes,
    val defaultDeadlineReminder: ReminderOffset = AppSettings().defaultDeadlineReminder,
    val defaultPlanReminder: ReminderOffset = AppSettings().defaultPlanReminder,
    val conflictDetectionEnabled: Boolean = AppSettings().conflictDetectionEnabled,
)

fun AppSettings.toSettingsUiState() = SettingsUiState(
    taskAlarmSound = taskAlarmSound,
    scheduleAlarmSound = scheduleAlarmSound,
    alarmVibrationEnabled = alarmVibrationEnabled,
    snoozeMinutes = snoozeMinutes,
    alarmRingMinutes = alarmRingMinutes,
    defaultDeadlineReminder = defaultDeadlineReminder,
    defaultPlanReminder = defaultPlanReminder,
    conflictDetectionEnabled = conflictDetectionEnabled,
)
