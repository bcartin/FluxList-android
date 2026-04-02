package com.garsontech.fluxlist.data.repository

import com.garsontech.fluxlist.data.local.dao.ListItemDao
import com.garsontech.fluxlist.data.local.entity.ListItemEntity
import com.garsontech.fluxlist.data.sync.SyncManager
import com.garsontech.fluxlist.domain.model.ListItem
import com.garsontech.fluxlist.domain.repository.ListItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ListItemRepositoryImpl @Inject constructor(
    private val listItemDao: ListItemDao,
    private val syncManager: dagger.Lazy<SyncManager>
) : ListItemRepository {

    override fun getItemsByTaskList(taskListId: String): Flow<List<ListItem>> {
        return listItemDao.getItemsByTaskList(taskListId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun createItem(item: ListItem) {
        listItemDao.insertItem(item.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().pushListItem(item) } catch (_: Exception) {}
        }
    }

    override suspend fun updateItem(item: ListItem) {
        listItemDao.updateItem(item.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().pushListItem(item) } catch (_: Exception) {}
        }
    }

    override suspend fun deleteItem(item: ListItem) {
        listItemDao.deleteItem(item.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().deleteListItemFromFirestore(item) } catch (_: Exception) {}
        }
    }

    override suspend fun getItemById(id: String): ListItem? {
        return listItemDao.getItemById(id)?.toDomain()
    }

    override suspend fun deleteAllItemsForList(taskListId: String) {
        if (!syncManager.get().isSyncing) {
            val items = listItemDao.getItemsByTaskListOnce(taskListId)
            listItemDao.deleteAllItemsForList(taskListId)
            for (entity in items) {
                try { syncManager.get().deleteListItemFromFirestore(entity.toDomain()) } catch (_: Exception) {}
            }
        } else {
            listItemDao.deleteAllItemsForList(taskListId)
        }
    }

    override suspend fun deleteCompletedItemsForLists(taskListIds: List<String>) {
        if (!syncManager.get().isSyncing) {
            val completedItems = listItemDao.getCompletedItemsForLists(taskListIds)
            listItemDao.deleteCompletedItemsForLists(taskListIds)
            for (entity in completedItems) {
                try { syncManager.get().deleteListItemFromFirestore(entity.toDomain()) } catch (_: Exception) {}
            }
        } else {
            listItemDao.deleteCompletedItemsForLists(taskListIds)
        }
    }

    private fun ListItemEntity.toDomain() = ListItem(
        id = id,
        name = name,
        isCompleted = isCompleted,
        createdAt = createdAt,
        createdBy = createdBy,
        taskListId = taskListId
    )

    private fun ListItem.toEntity() = ListItemEntity(
        id = id,
        name = name,
        isCompleted = isCompleted,
        createdAt = createdAt,
        createdBy = createdBy,
        taskListId = taskListId
    )
}
