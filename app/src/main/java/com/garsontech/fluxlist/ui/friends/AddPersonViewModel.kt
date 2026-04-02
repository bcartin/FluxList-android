package com.garsontech.fluxlist.ui.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.domain.model.User
import com.garsontech.fluxlist.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddPersonUiState(
    val searchQuery: String = "",
    val searchResults: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AddPersonViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPersonUiState())
    val uiState: StateFlow<AddPersonUiState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query, error = null) }
    }

    fun searchUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val results = userRepository.searchUsersByEmail(_uiState.value.searchQuery)
                _uiState.update { it.copy(searchResults = results, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun addFriend(friendId: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser().first() ?: return@launch
                if (!currentUser.friends.contains(friendId)) {
                    val updatedFriends = currentUser.friends + friendId
                    userRepository.updateUser(currentUser.copy(friends = updatedFriends))
                }
                // Remove from search results to indicate they were added
                _uiState.update { state ->
                    state.copy(searchResults = state.searchResults.filter { it.id != friendId })
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}
