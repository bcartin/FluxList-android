package com.garsontech.fluxlist.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

enum class ListIcon(val displayName: String, val icon: ImageVector, val iosName: String) {
    CHECKLIST("Checklist", Icons.AutoMirrored.Filled.List, "list.bullet"),
    CART("Cart", Icons.Default.ShoppingCart, "cart"),
    HOME("Home", Icons.Default.Home, "house"),
    BRIEFCASE("Briefcase", Icons.Default.Work, "briefcase"),
    CALENDAR("Calendar", Icons.Default.CalendarMonth, "calendar"),
    SMILEY("Smiley", Icons.Default.SentimentSatisfied, "face.smiling"),
    STAR("Star", Icons.Default.Star, "star"),
    HEART("Heart", Icons.Default.Favorite, "heart"),
    BOOK("Book", Icons.AutoMirrored.Filled.MenuBook, "book"),
    MUSIC("Music", Icons.Default.MusicNote, "music.note"),
    CAMERA("Camera", Icons.Default.PhotoCamera, "camera"),
    AIRPLANE("Airplane", Icons.Default.Flight, "airplane"),
    CHAT("Chat", Icons.AutoMirrored.Filled.Chat, "message"),
    CAR("Car", Icons.Default.DirectionsCar, "car.side"),
    GLOBE("Globe", Icons.Default.Language, "globe"),
    GAMEPAD("Gamepad", Icons.Default.SportsEsports, "gamecontroller"),
    GIFT("Gift", Icons.Default.CardGiftcard, "gift"),
    FILM("Film", Icons.Default.Movie, "movieclapper"),
    THEATER("Theater", Icons.Default.TheaterComedy, "theatermasks"),
    LINK("Link", Icons.Default.Link, "link");

    companion object {
        private val iosNameMap = entries.associateBy { it.iosName }

        fun fromStorageValue(value: String): ListIcon {
            return iosNameMap[value]
                ?: try { valueOf(value) } catch (_: Exception) { CHECKLIST }
        }
    }
}