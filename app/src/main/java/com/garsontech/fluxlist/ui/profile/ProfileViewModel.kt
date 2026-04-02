package com.garsontech.fluxlist.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.data.remote.FirebaseAuthDataSource
import com.garsontech.fluxlist.data.remote.FirestoreDataSource
import com.garsontech.fluxlist.data.repository.BillingRepositoryImpl
import com.garsontech.fluxlist.domain.model.User
import com.garsontech.fluxlist.domain.repository.ListItemRepository
import com.garsontech.fluxlist.domain.repository.TaskListRepository
import com.garsontech.fluxlist.domain.repository.UserRepository
import com.garsontech.fluxlist.domain.usecase.auth.SignOutUseCase
import com.garsontech.fluxlist.util.Constants.Firestore as FS
import kotlinx.coroutines.flow.first
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val editedName: String = "",
    val firebaseEmail: String? = null,
    val isPro: Boolean = false,
    val isSignedIn: Boolean = false,
    val showSavedMessage: Boolean = false,
    val showDeleteConfirmation: Boolean = false,
    val accountDeleted: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authDataSource: FirebaseAuthDataSource,
    private val signOutUseCase: SignOutUseCase,
    private val billingRepository: BillingRepositoryImpl,
    private val taskListRepository: TaskListRepository,
    private val listItemRepository: ListItemRepository,
    private val firestoreDataSource: FirestoreDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            billingRepository.isPro.collectLatest { isPro ->
                _uiState.value = _uiState.value.copy(isPro = isPro)
            }
        }
        viewModelScope.launch {
            userRepository.getCurrentUser().collectLatest { user ->
                val isInitialLoad = _uiState.value.user == null
                _uiState.value = _uiState.value.copy(
                    user = user,
                    editedName = if (isInitialLoad) (user?.name ?: "") else _uiState.value.editedName,
                    firebaseEmail = authDataSource.currentUser?.email,
                    isSignedIn = authDataSource.currentUser != null
                )
            }
        }
    }

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(editedName = name)
    }

    fun saveName() {
        val user = _uiState.value.user ?: return
        val newName = _uiState.value.editedName.trim()
        if (newName.isBlank() || newName == user.name) return

        viewModelScope.launch {
            userRepository.updateUser(user.copy(name = newName))
            _uiState.value = _uiState.value.copy(showSavedMessage = true)
        }
    }

    fun dismissSavedMessage() {
        _uiState.value = _uiState.value.copy(showSavedMessage = false)
    }

    fun showDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(showDeleteConfirmation = true)
    }

    fun dismissDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(showDeleteConfirmation = false)
    }

    fun deleteAccount() {
        _uiState.value = _uiState.value.copy(showDeleteConfirmation = false)
        viewModelScope.launch {
            try {
                val uid = authDataSource.currentUser?.uid

                // 1. Delete all local list items and lists
                val lists = taskListRepository.getAllTaskLists().first()
                for (list in lists) {
                    listItemRepository.deleteAllItemsForList(list.id)
                    taskListRepository.deleteTaskList(list)
                }

                // 2. Delete Firestore user document
                if (uid != null) {
                    try {
                        firestoreDataSource.deleteDocument(FS.USERS_COLLECTION, uid)
                    } catch (_: Exception) {}
                }

                // 3. Delete local user
                val user = _uiState.value.user
                if (user != null) {
                    userRepository.deleteUser(user.id)
                }

                // 4. Delete Firebase Auth account
                authDataSource.deleteAccount()

                _uiState.value = _uiState.value.copy(accountDeleted = true)
            } catch (_: Exception) {
                // If Firebase delete fails (e.g., needs re-auth), sign out instead
                signOutUseCase()
                _uiState.value = _uiState.value.copy(accountDeleted = true)
            }
        }
    }

    fun signOut() {
        signOutUseCase()
    }
}
