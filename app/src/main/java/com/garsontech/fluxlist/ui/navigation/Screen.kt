package com.garsontech.fluxlist.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {
    @Serializable
    data object Splash : Screen()

    @Serializable
    data object Home : Screen()

    @Serializable
    data class SignIn(val startInCreateMode: Boolean = false) : Screen()

    @Serializable
    data class ListDetail(val listId: String) : Screen()

    @Serializable
    data object CreateList : Screen()

    @Serializable
    data class EditList(val listId: String) : Screen()

    @Serializable
    data object Profile : Screen()

    @Serializable
    data object ProjectsList : Screen()

    @Serializable
    data object FavoritesList : Screen()

    @Serializable
    data object FriendsList : Screen()

    @Serializable
    data object AddPerson : Screen()

    @Serializable
    data object ListsOverview : Screen()

    @Serializable
    data object Paywall : Screen()
}
