package com.garsontech.fluxlist.data.repository

import com.garsontech.fluxlist.data.local.dao.ProjectDao
import com.garsontech.fluxlist.data.local.entity.ProjectEntity
import com.garsontech.fluxlist.data.sync.SyncManager
import com.garsontech.fluxlist.domain.model.Project
import com.garsontech.fluxlist.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao,
    private val syncManager: dagger.Lazy<SyncManager>
) : ProjectRepository {

    override fun getAllProjects(): Flow<List<Project>> {
        return projectDao.getAllProjects().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun createProject(project: Project) {
        projectDao.insertProject(project.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().pushProject(project) } catch (_: Exception) {}
        }
    }

    override suspend fun updateProject(project: Project) {
        projectDao.updateProject(project.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().pushProject(project) } catch (_: Exception) {}
        }
    }

    override suspend fun deleteProject(project: Project) {
        projectDao.deleteProject(project.toEntity())
        if (!syncManager.get().isSyncing) {
            try { syncManager.get().deleteProjectFromFirestore(project.id) } catch (_: Exception) {}
        }
    }

    override suspend fun getProjectById(id: String): Project? {
        return projectDao.getProjectById(id)?.toDomain()
    }

    private fun ProjectEntity.toDomain() = Project(id = id, name = name)
    private fun Project.toEntity() = ProjectEntity(id = id, name = name)
}
