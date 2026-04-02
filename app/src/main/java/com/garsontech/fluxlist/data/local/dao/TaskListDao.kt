package com.garsontech.fluxlist.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.garsontech.fluxlist.data.local.entity.TaskListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskListDao {
    @Query("SELECT * FROM task_lists ORDER BY createdAt DESC")
    fun getAllTaskLists(): Flow<List<TaskListEntity>>

    @Query("SELECT * FROM task_lists WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getTaskListsByProject(projectId: String): Flow<List<TaskListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskList(taskList: TaskListEntity)

    @Update
    suspend fun updateTaskList(taskList: TaskListEntity)

    @Delete
    suspend fun deleteTaskList(taskList: TaskListEntity)

    @Query("SELECT * FROM task_lists WHERE id = :id")
    suspend fun getTaskListById(id: String): TaskListEntity?

    @Query("SELECT COUNT(*) FROM task_lists")
    suspend fun getTaskListCount(): Int
}
