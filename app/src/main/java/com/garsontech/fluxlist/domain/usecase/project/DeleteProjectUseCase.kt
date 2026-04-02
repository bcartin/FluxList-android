package com.garsontech.fluxlist.domain.usecase.project

import com.garsontech.fluxlist.domain.model.Project
import com.garsontech.fluxlist.domain.repository.ProjectRepository
import javax.inject.Inject

class DeleteProjectUseCase @Inject constructor(
    private val projectRepository: ProjectRepository
) {
    suspend operator fun invoke(project: Project) {
        projectRepository.deleteProject(project)
    }
}
