package com.fidelia.ui.customer.redeem

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class RedeemState(
    val qrContent: String? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val secondsLeft: Int = 120
)

class RedeemViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FideliaApp
    private val repo = app.qrRepository
    private val auth = app.authRepository

    private val _state = MutableStateFlow(RedeemState())
    val state: StateFlow<RedeemState> = _state.asStateFlow()
    private var refreshJob: Job? = null

    fun generateRedeemToken(businessId: String) {
        val uid = auth.currentUser?.uid ?: return
        refreshJob?.cancel()
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repo.generateRedeemToken(uid, businessId)
                .onSuccess { content ->
                    _state.value = _state.value.copy(qrContent = content, isLoading = false, secondsLeft = 120)
                    startCountdown(businessId)
                }
                .onFailure { _state.value = _state.value.copy(isLoading = false, error = it.localizedMessage) }
        }
    }

    private fun startCountdown(businessId: String) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            var s = 120
            while (isActive && s > 0) { delay(1000); s--; _state.value = _state.value.copy(secondsLeft = s) }
            if (isActive) generateRedeemToken(businessId)
        }
    }

    override fun onCleared() { super.onCleared(); refreshJob?.cancel() }
}

