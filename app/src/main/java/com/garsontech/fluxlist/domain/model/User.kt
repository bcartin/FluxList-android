package com.garsontech.fluxlist.domain.model

data class User(
    val id: String,
    val firebaseUID: String? = null,
    val name: String,
    val email: String? = null,
    val token: String? = null,
    val favoriteListIDs: List<String> = emptyList(),
    val favoriteSuggestions: List<String> = emptyList(),
    val itemFrequencies: Map<String, Int> = emptyMap(),
    val friends: List<String> = emptyList(),
    val isCurrentUser: Boolean = false
) {
    val stableID: String get() = firebaseUID ?: id
}
