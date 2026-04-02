package com.garsontech.fluxlist.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "task_lists",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("projectId")]
)
data class TaskListEntity(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String,
    val color: String,
    val projectId: String? = null,
    val userIDs: String = "[]",
    val createdAt: Long = System.currentTimeMillis(),
    val createdBy: String? = null
)
