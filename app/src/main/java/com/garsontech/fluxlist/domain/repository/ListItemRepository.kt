package com.garsontech.fluxlist.domain.repository

import com.garsontech.fluxlist.domain.model.ListItem
import kotlinx.coroutines.flow.Flow

interface ListItemRepository {
    fun getItemsByTaskList(taskListId: String): Flow<List<ListItem>>
    suspend fun createItem(item: ListItem)
    suspend fun updateItem(item: ListItem)
    suspend fun deleteItem(item: ListItem)
    suspend fun getItemById(id: String): ListItem?
    suspend fun deleteAllItemsForList(taskListId: String)
    suspend fun deleteCompletedItemsForLists(taskListIds: List<String>)
}
