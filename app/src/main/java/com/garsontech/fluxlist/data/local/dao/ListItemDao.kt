package com.garsontech.fluxlist.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.garsontech.fluxlist.data.local.entity.ListItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ListItemDao {
    @Query("SELECT * FROM list_items WHERE taskListId = :taskListId ORDER BY createdAt ASC")
    fun getItemsByTaskList(taskListId: String): Flow<List<ListItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ListItemEntity)

    @Update
    suspend fun updateItem(item: ListItemEntity)

    @Delete
    suspend fun deleteItem(item: ListItemEntity)

    @Query("SELECT * FROM list_items WHERE id = :id")
    suspend fun getItemById(id: String): ListItemEntity?

    @Query("SELECT * FROM list_items WHERE taskListId = :taskListId")
    suspend fun getItemsByTaskListOnce(taskListId: String): List<ListItemEntity>

    @Query("SELECT * FROM list_items WHERE taskListId IN (:taskListIds) AND isCompleted = 1")
    suspend fun getCompletedItemsForLists(taskListIds: List<String>): List<ListItemEntity>

    @Query("DELETE FROM list_items WHERE taskListId = :taskListId")
    suspend fun deleteAllItemsForList(taskListId: String)

    @Query("DELETE FROM list_items WHERE taskListId IN (:taskListIds) AND isCompleted = 1")
    suspend fun deleteCompletedItemsForLists(taskListIds: List<String>)
}
