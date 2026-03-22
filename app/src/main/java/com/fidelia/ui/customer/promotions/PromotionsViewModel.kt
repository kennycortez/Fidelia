package com.fidelia.ui.customer.promotions

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import com.fidelia.data.model.Promotion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class PromotionsState {
    data object Loading : PromotionsState()
    data class Success(val promotions: List<Promotion>) : PromotionsState()
    data class Error(val message: String) : PromotionsState()
}

class PromotionsViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as FideliaApp).businessRepository

    private val _state = MutableStateFlow<PromotionsState>(PromotionsState.Loading)
    val state: StateFlow<PromotionsState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = PromotionsState.Loading
            repo.getActivePromotions()
                .onSuccess { _state.value = PromotionsState.Success(it) }
                .onFailure { _state.value = PromotionsState.Error(it.localizedMessage ?: "Error") }
        }
    }
}

