package com.garsontech.fluxlist.data.repository

import com.garsontech.fluxlist.data.local.dao.UserDao
import com.garsontech.fluxlist.data.local.entity.UserEntity
import com.garsontech.fluxlist.data.sync.SyncManager
import com.garsontech.fluxlist.domain.model.User
import com.garsontech.fluxlist.domain.repository.UserRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val gson: Gson,
    private val syncManager: dagger.Lazy<SyncManager>
) : UserRepository {

    override fun getCurrentUser(): Flow<User?> {
        return userDao.getCurrentUser().map { it?.toDomain() }
    }

    override suspend fun createUser(user: User) {
        userDao.insertUser(user.toEntity())
    }

    override suspend fun updateUser(user: User) {
        userDao.updateUser(user.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().pushUserToFirestore() } catch (_: Exception) {}
        }
    }

    override suspend fun getUserById(id: String): User? {
        return userDao.getUserById(id)?.toDomain()
    }

    override suspend fun getUserByFirebaseUID(uid: String): User? {
        return userDao.getUserByFirebaseUID(uid)?.toDomain()
    }

    override suspend fun deleteUser(id: String) {
        userDao.deleteUser(id)
    }

    override fun getAllUsers(): Flow<List<User>> {
        return userDao.getAllUsers().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun searchUsersByEmail(email: String): List<User> {
        return userDao.searchByEmail(email).map { it.toDomain() }
    }

    private fun UserEntity.toDomain(): User {
        val listType = object : TypeToken<List<String>>() {}.type
        val mapType = object : TypeToken<Map<String, Int>>() {}.type
        return User(
            id = id,
            firebaseUID = firebaseUID,
            name = name,
            email = email,
            token = token,
            favoriteListIDs = gson.fromJson(favoriteListIDs, listType) ?: emptyList(),
            favoriteSuggestions = gson.fromJson(favoriteSuggestions, listType) ?: emptyList(),
            itemFrequencies = gson.fromJson(itemFrequenciesData, mapType) ?: emptyMap(),
            friends = gson.fromJson(friends, listType) ?: emptyList(),
            isCurrentUser = isCurrentUser
        )
    }

    private fun User.toEntity(): UserEntity {
        return UserEntity(
            id = id,
            firebaseUID = firebaseUID,
            name = name,
            email = email,
            token = token,
            favoriteListIDs = gson.toJson(favoriteListIDs),
            favoriteSuggestions = gson.toJson(favoriteSuggestions),
            itemFrequenciesData = gson.toJson(itemFrequencies),
            friends = gson.toJson(friends),
            isCurrentUser = isCurrentUser
        )
    }
}
