package com.garsontech.fluxlist.ui.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.domain.model.User
import com.garsontech.fluxlist.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FriendsUiState(
    val friends: List<User> = emptyList()
)

@HiltViewModel
class FriendsViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendsUiState())
    val uiState: StateFlow<FriendsUiState> = _uiState.asStateFlow()

    private var currentUser: User? = null

    init {
        loadFriends()
    }

    private fun loadFriends() {
        viewModelScope.launch {
            userRepository.getCurrentUser().collectLatest { user ->
                currentUser = user
                if (user != null) {
                    val friends = user.friends.mapNotNull { id ->
                        userRepository.getUserById(id)
                    }
                    _uiState.update { it.copy(friends = friends) }
                }
            }
        }
    }

    fun removeFriend(friendId: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            val updatedFriends = user.friends.filter { it != friendId }
            userRepository.updateUser(user.copy(friends = updatedFriends))
            _uiState.update { state ->
                state.copy(friends = state.friends.filter { it.id != friendId })
            }
        }
    }
}
