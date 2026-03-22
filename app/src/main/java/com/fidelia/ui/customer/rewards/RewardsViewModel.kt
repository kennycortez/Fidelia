package com.fidelia.ui.customer.rewards

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import com.fidelia.data.model.StampCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class RewardsState {
    data object Loading : RewardsState()
    data class Success(val card: StampCard) : RewardsState()
    data class Error(val message: String) : RewardsState()
    data object NotFound : RewardsState()
}

class RewardsViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FideliaApp
    private val authRepo = app.authRepository
    private val bizRepo = app.businessRepository

    private val _state = MutableStateFlow<RewardsState>(RewardsState.Loading)
    val state: StateFlow<RewardsState> = _state.asStateFlow()

    fun load(businessId: String) {
        val uid = authRepo.currentUser?.uid ?: return
        viewModelScope.launch {
            _state.value = RewardsState.Loading
            val result = bizRepo.getStampCard(uid, businessId)
            if (result.isSuccess) {
                val card = result.getOrNull()
                _state.value = if (card != null) RewardsState.Success(card) else RewardsState.NotFound
            } else {
                _state.value = RewardsState.Error(result.exceptionOrNull()?.localizedMessage ?: "Error")
            }
        }
    }
}
