package com.garsontech.fluxlist.util

object Constants {
    const val FREE_LIST_LIMIT = 2
    const val DATABASE_NAME = "fluxlist_database"
    const val DEBOUNCE_DELAY_MS = 300L

    object ProductIds {
        const val MONTHLY = "com.garsontech.fluxlist.monthly"
        const val YEARLY = "com.garsontech.fluxlist.yearly"
        const val LIFETIME = "com.garsontech.fluxlist.pro"
    }

    object Firestore {
        const val USERS_COLLECTION = "users"
        const val PROJECTS_COLLECTION = "projects"
        const val LISTS_COLLECTION = "lists"
        const val ITEMS_SUBCOLLECTION = "items"
    }
}
