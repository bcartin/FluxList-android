package com.garsontech.fluxlist.domain.model

data class TaskList(
    val id: String,
    val name: String,
    val icon: ListIcon,
    val color: ListColor,
    val projectId: String? = null,
    val userIDs: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val createdBy: String? = null
)
