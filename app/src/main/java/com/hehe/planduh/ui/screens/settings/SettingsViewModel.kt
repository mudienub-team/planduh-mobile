package com.hehe.planduh.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.domain.reminder.model.ReminderOffset
import com.hehe.planduh.domain.reminder.model.ReminderSource
import com.hehe.planduh.domain.settings.model.AlarmSound
import com.hehe.planduh.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = settingsRepository.settings
        .map { it.toSettingsUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = settingsRepository.current.toSettingsUiState(),
        )

    fun setAlarmSound(source: ReminderSource, sound: AlarmSound) {
        viewModelScope.launch { settingsRepository.setAlarmSound(source, sound) }
    }

    fun setAlarmVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAlarmVibrationEnabled(enabled) }
    }

    fun setSnoozeMinutes(minutes: Int) {
        viewModelScope.launch { settingsRepository.setSnoozeMinutes(minutes) }
    }

    fun setAlarmRingMinutes(minutes: Int) {
        viewModelScope.launch { settingsRepository.setAlarmRingMinutes(minutes) }
    }

    fun setDefaultReminders(deadline: ReminderOffset, plan: ReminderOffset) {
        viewModelScope.launch { settingsRepository.setDefaultReminders(deadline, plan) }
    }

    fun setConflictDetectionEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setConflictDetectionEnabled(enabled) }
    }
}
