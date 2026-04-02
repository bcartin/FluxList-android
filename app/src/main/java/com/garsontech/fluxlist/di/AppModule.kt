package com.garsontech.fluxlist.di

import android.content.Context
import androidx.room.Room
import com.garsontech.fluxlist.data.local.FluxListDatabase
import com.garsontech.fluxlist.data.local.dao.ListItemDao
import com.garsontech.fluxlist.data.local.dao.ProjectDao
import com.garsontech.fluxlist.data.local.dao.TaskListDao
import com.garsontech.fluxlist.data.local.dao.UserDao
import com.garsontech.fluxlist.util.Constants
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideFluxListDatabase(@ApplicationContext context: Context): FluxListDatabase {
        return Room.databaseBuilder(
            context,
            FluxListDatabase::class.java,
            Constants.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideUserDao(database: FluxListDatabase): UserDao = database.userDao()

    @Provides
    fun provideProjectDao(database: FluxListDatabase): ProjectDao = database.projectDao()

    @Provides
    fun provideTaskListDao(database: FluxListDatabase): TaskListDao = database.taskListDao()

    @Provides
    fun provideListItemDao(database: FluxListDatabase): ListItemDao = database.listItemDao()
}
