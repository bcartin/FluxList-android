package com.garsontech.fluxlist.ui.editlist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.domain.model.ListColor
import com.garsontech.fluxlist.domain.model.ListIcon
import com.garsontech.fluxlist.domain.model.Project
import com.garsontech.fluxlist.domain.usecase.list.GetTaskListByIdUseCase
import com.garsontech.fluxlist.domain.usecase.list.UpdateTaskListUseCase
import com.garsontech.fluxlist.domain.usecase.project.GetProjectsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditListUiState(
    val name: String = "",
    val selectedColor: ListColor = ListColor.BLUE,
    val selectedIcon: ListIcon = ListIcon.CHECKLIST,
    val selectedProjectId: String? = null,
    val projects: List<Project> = emptyList(),
    val isSaving: Boolean = false,
    val savedSuccessfully: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class EditListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTaskListByIdUseCase: GetTaskListByIdUseCase,
    private val updateTaskListUseCase: UpdateTaskListUseCase,
    private val getProjectsUseCase: GetProjectsUseCase
) : ViewModel() {

    private val listId: String = savedStateHandle.get<String>("listId") ?: ""

    private val _uiState = MutableStateFlow(EditListUiState())
    val uiState: StateFlow<EditListUiState> = _uiState.asStateFlow()

    init {
        loadTaskList()
        loadProjects()
    }

    private fun loadTaskList() {
        viewModelScope.launch {
            val taskList = getTaskListByIdUseCase(listId) ?: return@launch
            _uiState.value = _uiState.value.copy(
                name = taskList.name,
                selectedColor = taskList.color,
                selectedIcon = taskList.icon,
                selectedProjectId = taskList.projectId,
                isLoading = false
            )
        }
    }

    private fun loadProjects() {
        viewModelScope.launch {
            getProjectsUseCase().collectLatest { projects ->
                _uiState.value = _uiState.value.copy(projects = projects)
            }
        }
    }

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun selectColor(color: ListColor) {
        _uiState.value = _uiState.value.copy(selectedColor = color)
    }

    fun selectIcon(icon: ListIcon) {
        _uiState.value = _uiState.value.copy(selectedIcon = icon)
    }

    fun selectProject(projectId: String?) {
        _uiState.value = _uiState.value.copy(selectedProjectId = projectId)
    }

    fun saveList() {
        val state = _uiState.value
        if (state.name.isBlank()) return

        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            val taskList = getTaskListByIdUseCase(listId) ?: return@launch
            val updated = taskList.copy(
                name = state.name.trim(),
                icon = state.selectedIcon,
                color = state.selectedColor,
                projectId = state.selectedProjectId
            )
            updateTaskListUseCase(updated)
            _uiState.value = _uiState.value.copy(
                isSaving = false,
                savedSuccessfully = true
            )
        }
    }
}
