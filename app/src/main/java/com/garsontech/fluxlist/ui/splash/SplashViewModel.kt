package com.garsontech.fluxlist.ui.splash

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.data.repository.BillingRepositoryImpl
import com.garsontech.fluxlist.domain.model.User
import com.garsontech.fluxlist.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val billingRepository: BillingRepositoryImpl
) : ViewModel() {

    private val _navigateToHome = MutableStateFlow(false)
    val navigateToHome: StateFlow<Boolean> = _navigateToHome

    init {
        viewModelScope.launch {
            ensureCurrentUserExists()
            try {
                billingRepository.startConnection()
                billingRepository.checkPurchases()
            } catch (e: Exception) {
                Log.e("SplashViewModel", "Billing check failed", e)
            }
            delay(1500)
            _navigateToHome.value = true
        }
    }

    private suspend fun ensureCurrentUserExists() {
        val currentUser = userRepository.getCurrentUser().first()
        if (currentUser == null) {
            userRepository.createUser(
                User(
                    id = UUID.randomUUID().toString(),
                    name = "Me",
                    isCurrentUser = true
                )
            )
        }
    }
}
