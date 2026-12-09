package com.hehe.planduh.domain.repository

import com.hehe.planduh.domain.model.AppSettings
import com.hehe.planduh.domain.model.ReminderOffset
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setConflictDetectionEnabled(enabled: Boolean)
    suspend fun setDefaultReminders(deadline: ReminderOffset, plan: ReminderOffset)
}
