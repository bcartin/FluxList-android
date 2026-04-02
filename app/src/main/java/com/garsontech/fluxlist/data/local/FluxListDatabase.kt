package com.garsontech.fluxlist.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.garsontech.fluxlist.data.local.converter.Converters
import com.garsontech.fluxlist.data.local.dao.ListItemDao
import com.garsontech.fluxlist.data.local.dao.ProjectDao
import com.garsontech.fluxlist.data.local.dao.TaskListDao
import com.garsontech.fluxlist.data.local.dao.UserDao
import com.garsontech.fluxlist.data.local.entity.ListItemEntity
import com.garsontech.fluxlist.data.local.entity.ProjectEntity
import com.garsontech.fluxlist.data.local.entity.TaskListEntity
import com.garsontech.fluxlist.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ProjectEntity::class,
        TaskListEntity::class,
        ListItemEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class FluxListDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun projectDao(): ProjectDao
    abstract fun taskListDao(): TaskListDao
    abstract fun listItemDao(): ListItemDao
}
