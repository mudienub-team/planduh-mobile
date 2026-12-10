package com.hehe.planduh.data.repository

import android.content.Context
import com.hehe.planduh.domain.user.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Remembers the signed-in account id in SharedPreferences, so the app opens straight into it after a restart.
 * Like the settings, it is not part of the Room database, so a backup does not carry it.
 */
class SessionRepositoryImpl(context: Context) : SessionRepository {
    private val prefs = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())

    override val currentUserId: StateFlow<Int?> = state.asStateFlow()

    override fun signIn(userId: Int) {
        prefs.edit().putInt(KEY_USER_ID, userId).commit()
        state.value = userId
    }

    override fun signOut() {
        prefs.edit().remove(KEY_USER_ID).commit()
        state.value = null
    }

    private fun read(): Int? = if (prefs.contains(KEY_USER_ID)) prefs.getInt(KEY_USER_ID, 0) else null

    private companion object {
        const val FILE_NAME = "planduh_session"
        const val KEY_USER_ID = "user_id"
    }
}
