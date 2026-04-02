package com.garsontech.fluxlist.domain.model

data class ListItem(
    val id: String,
    val name: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val createdBy: String? = null,
    val taskListId: String
)
