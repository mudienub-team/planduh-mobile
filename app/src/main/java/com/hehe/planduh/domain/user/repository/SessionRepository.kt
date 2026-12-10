package com.hehe.planduh.domain.user.repository

import kotlinx.coroutines.flow.StateFlow

/**
 * Which account is signed in on this device. Null = nobody, so the account selector is shown.
 * Kept apart from [UserRepository] so real authentication (tokens, passwords) can replace it later.
 */
interface SessionRepository {
    val currentUserId: StateFlow<Int?>
    fun signIn(userId: Int)
    fun signOut()
}
