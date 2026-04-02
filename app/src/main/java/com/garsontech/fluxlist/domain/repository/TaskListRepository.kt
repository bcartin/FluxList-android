package com.garsontech.fluxlist.domain.repository

import com.garsontech.fluxlist.domain.model.TaskList
import kotlinx.coroutines.flow.Flow

interface TaskListRepository {
    fun getAllTaskLists(): Flow<List<TaskList>>
    fun getTaskListsByProject(projectId: String): Flow<List<TaskList>>
    suspend fun createTaskList(taskList: TaskList)
    suspend fun updateTaskList(taskList: TaskList)
    suspend fun deleteTaskList(taskList: TaskList)
    suspend fun getTaskListById(id: String): TaskList?
    suspend fun getTaskListCount(): Int
}
