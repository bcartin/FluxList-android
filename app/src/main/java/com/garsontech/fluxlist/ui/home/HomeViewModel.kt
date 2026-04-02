package com.garsontech.fluxlist.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.domain.model.ListItem
import com.garsontech.fluxlist.domain.model.Project
import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.model.User
import com.garsontech.fluxlist.data.remote.FirestoreDataSource
import com.garsontech.fluxlist.data.repository.BillingRepositoryImpl
import com.garsontech.fluxlist.domain.repository.ListItemRepository
import com.garsontech.fluxlist.domain.repository.TaskListRepository
import com.garsontech.fluxlist.domain.repository.UserRepository
import com.garsontech.fluxlist.util.Constants.Firestore as FS
import com.garsontech.fluxlist.domain.usecase.item.GetListItemsUseCase
import com.garsontech.fluxlist.util.Constants
import com.garsontech.fluxlist.domain.usecase.item.ToggleListItemUseCase
import com.garsontech.fluxlist.domain.usecase.list.GetTaskListsUseCase
import com.garsontech.fluxlist.domain.usecase.project.GetProjectsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val allTaskLists: List<TaskList> = emptyList(),
    val listItems: Map<String, List<ListItem>> = emptyMap(),
    val projects: List<Project> = emptyList(),
    val userName: String? = null,
    val selectedProjectId: String? = null,
    val filterLabel: String = "All",
    val isLoading: Boolean = true,
    val showMenu: Boolean = false,
    val showFilterMenu: Boolean = false,
    val showEllipsisMenu: Boolean = false,
    val showFreeLimitError: Boolean = false,
    val isPro: Boolean = false,
    val sharedUsers: Map<String, List<User>> = emptyMap()
) {
    val taskLists: List<TaskList>
        get() = if (selectedProjectId == null) allTaskLists
                else allTaskLists.filter { it.projectId == selectedProjectId }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTaskListsUseCase: GetTaskListsUseCase,
    private val getListItemsUseCase: GetListItemsUseCase,
    private val toggleListItemUseCase: ToggleListItemUseCase,
    private val getProjectsUseCase: GetProjectsUseCase,
    private val listItemRepository: ListItemRepository,
    private val userRepository: UserRepository,
    private val billingRepository: BillingRepositoryImpl,
    private val taskListRepository: TaskListRepository,
    private val firestoreDataSource: FirestoreDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadTaskLists()
        loadProjects()
        loadUser()
        viewModelScope.launch {
            billingRepository.isPro.collectLatest { isPro ->
                _uiState.value = _uiState.value.copy(isPro = isPro)
            }
        }
    }

    private fun loadUser() {
        viewModelScope.launch {
            userRepository.getCurrentUser().collectLatest { user ->
                _uiState.value = _uiState.value.copy(userName = user?.name)
            }
        }
    }

    private fun loadTaskLists() {
        viewModelScope.launch {
            getTaskListsUseCase().collectLatest { lists ->
                _uiState.value = _uiState.value.copy(
                    allTaskLists = lists,
                    isLoading = false
                )
                lists.forEach { list ->
                    loadItemsForList(list.id)
                    if (list.userIDs.isNotEmpty()) {
                        loadSharedUsersForList(list.id, list.userIDs)
                    }
                }
            }
        }
    }

    private fun loadProjects() {
        viewModelScope.launch {
            getProjectsUseCase().collectLatest { projects ->
                _uiState.value = _uiState.value.copy(projects = projects)
            }
        }
    }

    private fun loadSharedUsersForList(listId: String, userIDs: List<String>) {
        viewModelScope.launch {
            val currentUser = userRepository.getCurrentUser().first()
            val currentUid = currentUser?.firebaseUID ?: currentUser?.id
            val users = userIDs
                .filter { it != currentUid }
                .mapNotNull { uid -> resolveUser(uid) }
            val current = _uiState.value.sharedUsers.toMutableMap()
            current[listId] = users
            _uiState.value = _uiState.value.copy(sharedUsers = current)
        }
    }

    private suspend fun resolveUser(firebaseUid: String): User? {
        // Try local DB first (by firebaseUID)
        userRepository.getUserByFirebaseUID(firebaseUid)?.let { return it }
        // Also try by id field
        userRepository.getUserById(firebaseUid)?.let { return it }
        // Fall back to Firestore
        return try {
            val doc = firestoreDataSource.getDocumentData(FS.USERS_COLLECTION, firebaseUid)
            if (doc != null) {
                val name = (doc["name"] as? String) ?: return null
                val user = User(
                    id = firebaseUid,
                    firebaseUID = firebaseUid,
                    name = name,
                    email = doc["email"] as? String
                )
                // Cache locally for next time
                userRepository.createUser(user)
                user
            } else null
        } catch (_: Exception) { null }
    }

    private fun loadItemsForList(listId: String) {
        viewModelScope.launch {
            getListItemsUseCase(listId).collectLatest { items ->
                val currentItems = _uiState.value.listItems.toMutableMap()
                currentItems[listId] = items
                _uiState.value = _uiState.value.copy(listItems = currentItems)
            }
        }
    }

    fun toggleItem(item: ListItem) {
        viewModelScope.launch {
            toggleListItemUseCase(item)
        }
    }

    fun toggleMenu() {
        _uiState.value = _uiState.value.copy(showMenu = !_uiState.value.showMenu)
    }

    fun dismissMenu() {
        _uiState.value = _uiState.value.copy(showMenu = false)
    }

    fun toggleFilterMenu() {
        _uiState.value = _uiState.value.copy(showFilterMenu = !_uiState.value.showFilterMenu)
    }

    fun dismissFilterMenu() {
        _uiState.value = _uiState.value.copy(showFilterMenu = false)
    }

    fun selectAllFilter() {
        _uiState.value = _uiState.value.copy(
            selectedProjectId = null,
            filterLabel = "All",
            showFilterMenu = false
        )
    }

    fun selectProjectFilter(project: Project) {
        _uiState.value = _uiState.value.copy(
            selectedProjectId = project.id,
            filterLabel = project.name,
            showFilterMenu = false
        )
    }

    fun toggleEllipsisMenu() {
        _uiState.value = _uiState.value.copy(showEllipsisMenu = !_uiState.value.showEllipsisMenu)
    }

    fun dismissEllipsisMenu() {
        _uiState.value = _uiState.value.copy(showEllipsisMenu = false)
    }

    fun checkCanCreateList(onAllowed: () -> Unit) {
        viewModelScope.launch {
            val isPro = billingRepository.isPro.value
            if (isPro) {
                onAllowed()
                return@launch
            }
            val count = taskListRepository.getTaskListCount()
            if (count >= Constants.FREE_LIST_LIMIT) {
                _uiState.value = _uiState.value.copy(showFreeLimitError = true)
            } else {
                onAllowed()
            }
        }
    }

    fun dismissFreeLimitError() {
        _uiState.value = _uiState.value.copy(showFreeLimitError = false)
    }

    fun clearCompleted() {
        _uiState.value = _uiState.value.copy(showEllipsisMenu = false)
        val displayedListIds = _uiState.value.taskLists.map { it.id }
        if (displayedListIds.isEmpty()) return
        viewModelScope.launch {
            listItemRepository.deleteCompletedItemsForLists(displayedListIds)
        }
    }
}
