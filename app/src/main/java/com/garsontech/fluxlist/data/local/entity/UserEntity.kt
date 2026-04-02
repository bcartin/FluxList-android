package com.garsontech.fluxlist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val firebaseUID: String? = null,
    val name: String,
    val email: String? = null,
    val token: String? = null,
    val favoriteListIDs: String = "[]",
    val favoriteSuggestions: String = "[]",
    val itemFrequenciesData: String = "{}",
    val friends: String = "[]",
    val isCurrentUser: Boolean = false
)
