package com.garsontech.fluxlist.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import com.garsontech.fluxlist.data.sync.SyncManager
import com.garsontech.fluxlist.domain.usecase.auth.ResetPasswordUseCase
import com.garsontech.fluxlist.domain.usecase.auth.SignInUseCase
import com.garsontech.fluxlist.domain.usecase.auth.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SignInUiState(
    val email: String = "",
    val password: String = "",
    val isCreateMode: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val resetEmailSent: Boolean = false
)

@HiltViewModel
class SignInViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val syncManager: SyncManager
) : ViewModel() {

    private val startInCreateMode: Boolean = savedStateHandle.get<Boolean>("startInCreateMode") ?: false

    private val _uiState = MutableStateFlow(SignInUiState(isCreateMode = startInCreateMode))
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email, error = null)
    }

    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password, error = null)
    }

    fun toggleMode() {
        _uiState.value = _uiState.value.copy(
            isCreateMode = !_uiState.value.isCreateMode,
            error = null
        )
    }

    fun submit() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(error = "Please fill in all fields")
            return
        }

        _uiState.value = state.copy(isLoading = true, error = null)

        viewModelScope.launch {
            val result = if (state.isCreateMode) {
                signUpUseCase(state.email, state.password)
            } else {
                signInUseCase(state.email, state.password)
            }

            result.fold(
                onSuccess = {
                    try {
                        if (state.isCreateMode) {
                            syncManager.pushAllToFirestore()
                        } else {
                            syncManager.pullFromFirestore()
                        }
                    } catch (e: Exception) {
                        Log.e("SignInViewModel", "Sync failed", e)
                    }
                    _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "An error occurred"
                    )
                }
            )
        }
    }

    fun resetPassword() {
        val email = _uiState.value.email
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Enter your email first")
            return
        }

        viewModelScope.launch {
            resetPasswordUseCase(email).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(resetEmailSent = true)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(error = e.message)
                }
            )
        }
    }
}
