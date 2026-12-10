package com.hehe.planduh.domain.user.repository

import com.hehe.planduh.domain.user.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeName(userId: Int): Flow<String?>
    suspend fun saveName(userId: Int, name: String)

    /** Every account on this device, sorted by name (the account selector). */
    fun observeAll(): Flow<List<User>>

    /** The account with this username, ignoring upper/lower case, or null. */
    suspend fun findByName(name: String): User?

    /** Creates an account and returns its id. The caller checks [findByName] first. */
    suspend fun create(name: String): Int
}
