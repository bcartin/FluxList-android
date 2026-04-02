package com.garsontech.fluxlist.ui.listdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.domain.model.ListItem
import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.usecase.item.AddListItemUseCase
import com.garsontech.fluxlist.domain.usecase.item.ClearCompletedItemsUseCase
import com.garsontech.fluxlist.domain.usecase.item.DeleteListItemUseCase
import com.garsontech.fluxlist.domain.usecase.item.GetListItemsUseCase
import com.garsontech.fluxlist.domain.usecase.item.ToggleListItemUseCase
import com.garsontech.fluxlist.domain.usecase.list.GetTaskListByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ListDetailUiState(
    val taskList: TaskList? = null,
    val items: List<ListItem> = emptyList(),
    val newItemName: String = "",
    val isLoading: Boolean = true,
    val showMenu: Boolean = false
)

@HiltViewModel
class ListDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTaskListByIdUseCase: GetTaskListByIdUseCase,
    private val getListItemsUseCase: GetListItemsUseCase,
    private val addListItemUseCase: AddListItemUseCase,
    private val toggleListItemUseCase: ToggleListItemUseCase,
    private val deleteListItemUseCase: DeleteListItemUseCase,
    private val clearCompletedItemsUseCase: ClearCompletedItemsUseCase
) : ViewModel() {

    private val listId: String = savedStateHandle.get<String>("listId") ?: ""

    private val _uiState = MutableStateFlow(ListDetailUiState())
    val uiState: StateFlow<ListDetailUiState> = _uiState.asStateFlow()

    init {
        loadTaskList()
        loadItems()
    }

    private fun loadTaskList() {
        viewModelScope.launch {
            val taskList = getTaskListByIdUseCase(listId)
            _uiState.value = _uiState.value.copy(taskList = taskList, isLoading = false)
        }
    }

    private fun loadItems() {
        viewModelScope.launch {
            getListItemsUseCase(listId).collectLatest { items ->
                _uiState.value = _uiState.value.copy(items = items)
            }
        }
    }

    fun updateNewItemName(name: String) {
        _uiState.value = _uiState.value.copy(newItemName = name)
    }

    fun addItem() {
        val name = _uiState.value.newItemName.trim()
        if (name.isBlank()) return

        viewModelScope.launch {
            val item = ListItem(
                id = UUID.randomUUID().toString(),
                name = name,
                taskListId = listId
            )
            addListItemUseCase(item)
            _uiState.value = _uiState.value.copy(newItemName = "")
        }
    }

    fun toggleItem(item: ListItem) {
        viewModelScope.launch {
            toggleListItemUseCase(item)
        }
    }

    fun deleteItem(item: ListItem) {
        viewModelScope.launch {
            deleteListItemUseCase(item)
        }
    }

    fun showMenu() {
        _uiState.value = _uiState.value.copy(showMenu = true)
    }

    fun hideMenu() {
        _uiState.value = _uiState.value.copy(showMenu = false)
    }

    fun clearCompletedItems() {
        viewModelScope.launch {
            clearCompletedItemsUseCase(listId)
        }
    }

    fun reloadTaskList() {
        loadTaskList()
    }
}
