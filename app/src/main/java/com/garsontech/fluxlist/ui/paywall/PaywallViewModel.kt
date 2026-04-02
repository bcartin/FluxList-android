package com.garsontech.fluxlist.ui.paywall

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.garsontech.fluxlist.data.repository.BillingRepositoryImpl
import com.garsontech.fluxlist.domain.model.ProTier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PaywallUiState(
    val selectedTier: ProTier = ProTier.YEARLY,
    val isLoading: Boolean = false,
    val purchaseSuccess: Boolean = false
)

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val billingRepository: BillingRepositoryImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaywallUiState())
    val uiState: StateFlow<PaywallUiState> = _uiState.asStateFlow()

    val products = billingRepository.products

    init {
        viewModelScope.launch {
            billingRepository.startConnection()
            billingRepository.queryProducts()
        }
        viewModelScope.launch {
            billingRepository.purchaseEvent.collectLatest { success ->
                if (success) {
                    billingRepository.onPurchaseSuccess()
                    _uiState.value = _uiState.value.copy(purchaseSuccess = true)
                }
            }
        }
    }

    fun selectTier(tier: ProTier) {
        _uiState.value = _uiState.value.copy(selectedTier = tier)
    }

    fun purchase(activity: Activity) {
        val tier = _uiState.value.selectedTier
        val productDetails = billingRepository.products.value[tier] ?: return
        billingRepository.launchPurchaseFlow(activity, productDetails, tier)
    }

    fun getButtonLabel(): String {
        return when (_uiState.value.selectedTier) {
            ProTier.YEARLY -> "Subscribe Yearly"
            ProTier.MONTHLY -> "Subscribe Monthly"
            ProTier.LIFETIME -> "Purchase Lifetime"
        }
    }
}
