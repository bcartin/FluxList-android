package com.garsontech.fluxlist.data.repository

import com.garsontech.fluxlist.data.local.dao.TaskListDao
import com.garsontech.fluxlist.data.local.entity.TaskListEntity
import com.garsontech.fluxlist.data.sync.SyncManager
import com.garsontech.fluxlist.domain.model.ListColor
import com.garsontech.fluxlist.domain.model.ListIcon
import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.repository.TaskListRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TaskListRepositoryImpl @Inject constructor(
    private val taskListDao: TaskListDao,
    private val gson: Gson,
    private val syncManager: dagger.Lazy<SyncManager>
) : TaskListRepository {

    override fun getAllTaskLists(): Flow<List<TaskList>> {
        return taskListDao.getAllTaskLists().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTaskListsByProject(projectId: String): Flow<List<TaskList>> {
        return taskListDao.getTaskListsByProject(projectId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun createTaskList(taskList: TaskList) {
        taskListDao.insertTaskList(taskList.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().pushTaskList(taskList) } catch (_: Exception) {}
        }
    }

    override suspend fun updateTaskList(taskList: TaskList) {
        taskListDao.updateTaskList(taskList.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().pushTaskList(taskList) } catch (_: Exception) {}
        }
    }

    override suspend fun deleteTaskList(taskList: TaskList) {
        taskListDao.deleteTaskList(taskList.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().deleteTaskListFromFirestore(taskList.id) } catch (_: Exception) {}
        }
    }

    override suspend fun getTaskListById(id: String): TaskList? {
        return taskListDao.getTaskListById(id)?.toDomain()
    }

    override suspend fun getTaskListCount(): Int {
        return taskListDao.getTaskListCount()
    }

    private fun TaskListEntity.toDomain(): TaskList {
        val listType = object : TypeToken<List<String>>() {}.type
        return TaskList(
            id = id,
            name = name,
            icon = ListIcon.fromStorageValue(icon),
            color = try { ListColor.valueOf(color) } catch (_: Exception) { ListColor.BLUE },
            projectId = projectId,
            userIDs = gson.fromJson(userIDs, listType) ?: emptyList(),
            createdAt = createdAt,
            createdBy = createdBy
        )
    }

    private fun TaskList.toEntity(): TaskListEntity {
        return TaskListEntity(
            id = id,
            name = name,
            icon = icon.iosName,
            color = color.name,
            projectId = projectId,
            userIDs = gson.toJson(userIDs),
            createdAt = createdAt,
            createdBy = createdBy
        )
    }
}
