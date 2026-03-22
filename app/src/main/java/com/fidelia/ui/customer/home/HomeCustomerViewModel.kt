package com.fidelia.ui.customer.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import com.fidelia.data.model.StampCard
import com.fidelia.data.repository.AuthRepository
import com.fidelia.data.repository.BusinessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HomeCustomerState {
    data object Loading : HomeCustomerState()
    data class Success(val cards: List<StampCard>) : HomeCustomerState()
    data class Error(val message: String) : HomeCustomerState()
}

class HomeCustomerViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FideliaApp
    private val authRepo: AuthRepository = app.authRepository
    private val bizRepo: BusinessRepository = app.businessRepository

    private val _state = MutableStateFlow<HomeCustomerState>(HomeCustomerState.Loading)
    val state: StateFlow<HomeCustomerState> = _state.asStateFlow()

    val currentUser get() = authRepo.currentUser

    init { loadCards() }

    fun loadCards() {
        val uid = authRepo.currentUser?.uid ?: return
        viewModelScope.launch {
            _state.value = HomeCustomerState.Loading
            bizRepo.getStampCards(uid)
                .onSuccess { _state.value = HomeCustomerState.Success(it) }
                .onFailure { _state.value = HomeCustomerState.Error(it.localizedMessage ?: "Error al cargar") }
        }
    }
}

