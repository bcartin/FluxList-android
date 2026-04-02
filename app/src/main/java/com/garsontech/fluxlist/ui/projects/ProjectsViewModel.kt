package com.garsontech.fluxlist.ui.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.domain.model.Project
import com.garsontech.fluxlist.domain.usecase.project.CreateProjectUseCase
import com.garsontech.fluxlist.domain.usecase.project.DeleteProjectUseCase
import com.garsontech.fluxlist.domain.usecase.project.GetProjectsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ProjectsUiState(
    val projects: List<Project> = emptyList(),
    val newProjectName: String = "",
    val searchQuery: String = ""
)

@HiltViewModel
class ProjectsViewModel @Inject constructor(
    private val getProjectsUseCase: GetProjectsUseCase,
    private val createProjectUseCase: CreateProjectUseCase,
    private val deleteProjectUseCase: DeleteProjectUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectsUiState())
    val uiState: StateFlow<ProjectsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getProjectsUseCase().collectLatest { projects ->
                _uiState.value = _uiState.value.copy(projects = projects)
            }
        }
    }

    fun updateNewProjectName(name: String) {
        _uiState.value = _uiState.value.copy(newProjectName = name)
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun createProject() {
        val name = _uiState.value.newProjectName.trim()
        if (name.isBlank()) return
        viewModelScope.launch {
            createProjectUseCase(Project(id = UUID.randomUUID().toString(), name = name))
            _uiState.value = _uiState.value.copy(newProjectName = "")
        }
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch { deleteProjectUseCase(project) }
    }

    val filteredProjects: List<Project>
        get() {
            val query = _uiState.value.searchQuery
            return if (query.isBlank()) _uiState.value.projects
            else _uiState.value.projects.filter { it.name.contains(query, ignoreCase = true) }
        }
}
