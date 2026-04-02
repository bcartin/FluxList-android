package com.garsontech.fluxlist.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.domain.model.User
import com.garsontech.fluxlist.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FavoritesUiState(
    val suggestions: List<String> = emptyList(),
    val newSuggestion: String = ""
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    private var currentUser: User? = null

    init {
        viewModelScope.launch {
            userRepository.getCurrentUser().collectLatest { user ->
                currentUser = user
                _uiState.value = _uiState.value.copy(
                    suggestions = user?.favoriteSuggestions ?: emptyList()
                )
            }
        }
    }

    fun updateNewSuggestion(text: String) {
        _uiState.value = _uiState.value.copy(newSuggestion = text)
    }

    fun addSuggestion() {
        val name = _uiState.value.newSuggestion.trim()
        if (name.isBlank()) return
        val user = currentUser ?: return

        viewModelScope.launch {
            val updated = user.copy(favoriteSuggestions = user.favoriteSuggestions + name)
            userRepository.updateUser(updated)
            _uiState.value = _uiState.value.copy(newSuggestion = "")
        }
    }

    fun removeSuggestion(item: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            val updated = user.copy(favoriteSuggestions = user.favoriteSuggestions - item)
            userRepository.updateUser(updated)
        }
    }
}
