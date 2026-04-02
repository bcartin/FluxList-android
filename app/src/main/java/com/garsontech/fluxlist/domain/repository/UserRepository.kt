package com.garsontech.fluxlist.domain.repository

import com.garsontech.fluxlist.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getCurrentUser(): Flow<User?>
    suspend fun createUser(user: User)
    suspend fun updateUser(user: User)
    suspend fun getUserById(id: String): User?
    suspend fun getUserByFirebaseUID(uid: String): User?
    suspend fun deleteUser(id: String)
    fun getAllUsers(): Flow<List<User>>
    suspend fun searchUsersByEmail(email: String): List<User>
}
