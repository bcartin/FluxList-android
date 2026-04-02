package com.garsontech.fluxlist.di

import com.garsontech.fluxlist.data.repository.ListItemRepositoryImpl
import com.garsontech.fluxlist.data.repository.ProjectRepositoryImpl
import com.garsontech.fluxlist.data.repository.TaskListRepositoryImpl
import com.garsontech.fluxlist.data.repository.UserRepositoryImpl
import com.garsontech.fluxlist.domain.repository.ListItemRepository
import com.garsontech.fluxlist.domain.repository.ProjectRepository
import com.garsontech.fluxlist.domain.repository.TaskListRepository
import com.garsontech.fluxlist.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindProjectRepository(impl: ProjectRepositoryImpl): ProjectRepository

    @Binds
    @Singleton
    abstract fun bindTaskListRepository(impl: TaskListRepositoryImpl): TaskListRepository

    @Binds
    @Singleton
    abstract fun bindListItemRepository(impl: ListItemRepositoryImpl): ListItemRepository
}
