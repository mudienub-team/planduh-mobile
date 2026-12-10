package com.hehe.planduh.data.repository

import com.hehe.planduh.data.local.dao.UserDao
import com.hehe.planduh.data.local.entity.UserEntity
import com.hehe.planduh.domain.user.model.User
import com.hehe.planduh.domain.user.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepositoryImpl(private val dao: UserDao) : UserRepository {
    override fun observeName(userId: Int): Flow<String?> = dao.observe(userId).map { it?.name }
    override suspend fun saveName(userId: Int, name: String) {
        dao.upsert(UserEntity(id = userId, name = name))
    }

    override fun observeAll(): Flow<List<User>> =
        dao.observeAll().map { list -> list.map { User(it.id, it.name) } }

    override suspend fun findByName(name: String): User? =
        dao.findByName(name)?.let { User(it.id, it.name) }

    override suspend fun create(name: String): Int = dao.upsert(UserEntity(name = name)).toInt()
}
