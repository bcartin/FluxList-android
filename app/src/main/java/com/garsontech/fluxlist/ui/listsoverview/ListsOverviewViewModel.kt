package com.garsontech.fluxlist.ui.listsoverview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.repository.UserRepository
import com.garsontech.fluxlist.domain.usecase.item.GetListItemsUseCase
import com.garsontech.fluxlist.domain.usecase.list.DeleteTaskListUseCase
import com.garsontech.fluxlist.domain.usecase.list.GetTaskListsUseCase
import kotlinx.coroutines.flow.combine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListsOverviewUiState(
    val taskLists: List<TaskList> = emptyList(),
    val itemCounts: Map<String, Pair<Int, Int>> = emptyMap(),
    val searchQuery: String = ""
)

@HiltViewModel
class ListsOverviewViewModel @Inject constructor(
    private val getTaskListsUseCase: GetTaskListsUseCase,
    private val getListItemsUseCase: GetListItemsUseCase,
    private val deleteTaskListUseCase: DeleteTaskListUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListsOverviewUiState())
    val uiState: StateFlow<ListsOverviewUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                getTaskListsUseCase(),
                userRepository.getCurrentUser()
            ) { lists, user ->
                val userId = user?.stableID
                lists.filter { it.createdBy == userId }
            }.collectLatest { ownedLists ->
                _uiState.value = _uiState.value.copy(taskLists = ownedLists)
                ownedLists.forEach { list -> loadItemCount(list.id) }
            }
        }
    }

    private fun loadItemCount(listId: String) {
        viewModelScope.launch {
            getListItemsUseCase(listId).collectLatest { items ->
                val completed = items.count { it.isCompleted }
                val counts = _uiState.value.itemCounts.toMutableMap()
                counts[listId] = Pair(completed, items.size)
                _uiState.value = _uiState.value.copy(itemCounts = counts)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun deleteList(taskList: TaskList) {
        viewModelScope.launch {
            deleteTaskListUseCase(taskList)
        }
    }
}
