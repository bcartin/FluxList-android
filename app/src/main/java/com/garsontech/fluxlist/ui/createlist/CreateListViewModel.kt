package com.garsontech.fluxlist.ui.createlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.data.repository.BillingRepositoryImpl
import com.garsontech.fluxlist.domain.model.ListColor
import com.garsontech.fluxlist.domain.model.ListIcon
import com.garsontech.fluxlist.domain.model.Project
import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.model.User
import com.garsontech.fluxlist.domain.repository.UserRepository
import com.garsontech.fluxlist.domain.usecase.list.CreateTaskListUseCase
import com.garsontech.fluxlist.domain.usecase.project.GetProjectsUseCase
import kotlinx.coroutines.flow.first
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CreateListUiState(
    val name: String = "",
    val selectedColor: ListColor = ListColor.BLUE,
    val selectedIcon: ListIcon = ListIcon.CHECKLIST,
    val selectedProjectId: String? = null,
    val projects: List<Project> = emptyList(),
    val isSaving: Boolean = false,
    val savedSuccessfully: Boolean = false,
    val isPro: Boolean = false,
    val sharedUsers: List<User> = emptyList(),
    val friends: List<User> = emptyList(),
    val showAddPerson: Boolean = false,
    val personSearchQuery: String = "",
    val personSearchResults: List<User> = emptyList()
)

@HiltViewModel
class CreateListViewModel @Inject constructor(
    private val createTaskListUseCase: CreateTaskListUseCase,
    private val getProjectsUseCase: GetProjectsUseCase,
    private val userRepository: UserRepository,
    private val billingRepository: BillingRepositoryImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateListUiState())
    val uiState: StateFlow<CreateListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getProjectsUseCase().collectLatest { projects ->
                _uiState.value = _uiState.value.copy(projects = projects)
            }
        }
        viewModelScope.launch {
            billingRepository.isPro.collectLatest { isPro ->
                _uiState.value = _uiState.value.copy(isPro = isPro)
            }
        }
        loadFriends()
    }

    private fun loadFriends() {
        viewModelScope.launch {
            val user = userRepository.getCurrentUser().first() ?: return@launch
            val friends = user.friends.mapNotNull { id ->
                userRepository.getUserById(id)
            }
            _uiState.value = _uiState.value.copy(friends = friends)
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

    fun showAddPerson() {
        _uiState.value = _uiState.value.copy(showAddPerson = true, personSearchQuery = "", personSearchResults = emptyList())
    }

    fun hideAddPerson() {
        _uiState.value = _uiState.value.copy(showAddPerson = false)
    }

    fun updatePersonSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(personSearchQuery = query)
    }

    fun searchPeople() {
        val query = _uiState.value.personSearchQuery.trim()
        if (query.isBlank()) return
        viewModelScope.launch {
            val results = userRepository.searchUsersByEmail(query)
            val sharedIds = _uiState.value.sharedUsers.map { it.id }.toSet()
            _uiState.value = _uiState.value.copy(
                personSearchResults = results.filter { it.id !in sharedIds }
            )
        }
    }

    fun addSharedUser(user: User) {
        val current = _uiState.value.sharedUsers
        if (current.none { it.id == user.id }) {
            _uiState.value = _uiState.value.copy(
                sharedUsers = current + user,
                personSearchResults = _uiState.value.personSearchResults.filter { it.id != user.id }
            )
        }
    }

    fun removeSharedUser(user: User) {
        _uiState.value = _uiState.value.copy(
            sharedUsers = _uiState.value.sharedUsers.filter { it.id != user.id }
        )
    }

    fun saveList() {
        val state = _uiState.value
        if (state.name.isBlank()) return

        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            val taskList = TaskList(
                id = UUID.randomUUID().toString(),
                name = state.name.trim(),
                icon = state.selectedIcon,
                color = state.selectedColor,
                projectId = state.selectedProjectId,
                userIDs = state.sharedUsers.map { it.id }
            )

            createTaskListUseCase(taskList, isPro = true)
            _uiState.value = _uiState.value.copy(
                isSaving = false,
                savedSuccessfully = true
            )
        }
    }
}
