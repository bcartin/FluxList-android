package com.garsontech.fluxlist.domain.usecase.project

import com.garsontech.fluxlist.domain.model.Project
import com.garsontech.fluxlist.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProjectsUseCase @Inject constructor(
    private val projectRepository: ProjectRepository
) {
    operator fun invoke(): Flow<List<Project>> {
        return projectRepository.getAllProjects()
    }
}
