package com.fidelia.ui.owner.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import com.fidelia.data.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HistoryState {
    data object Loading : HistoryState()
    data class Success(val transactions: List<Transaction>) : HistoryState()
    data class Error(val message: String) : HistoryState()
}

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FideliaApp
    private val authRepo = app.authRepository
    private val bizRepo = app.businessRepository

    private val _state = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state: StateFlow<HistoryState> = _state.asStateFlow()

    init { load() }

    fun load() {
        val uid = authRepo.currentUser?.uid ?: return
        viewModelScope.launch {
            _state.value = HistoryState.Loading
            val bizResult = bizRepo.getBusinessByOwner(uid)
            if (bizResult.isSuccess) {
                val biz = bizResult.getOrNull()
                if (biz == null) { _state.value = HistoryState.Success(emptyList()); return@launch }
                val txResult = bizRepo.getTransactionsByBusiness(biz.id)
                _state.value = if (txResult.isSuccess)
                    HistoryState.Success(txResult.getOrNull() ?: emptyList())
                else
                    HistoryState.Error(txResult.exceptionOrNull()?.localizedMessage ?: "Error")
            } else {
                _state.value = HistoryState.Error(bizResult.exceptionOrNull()?.localizedMessage ?: "Error")
            }
        }
    }
}
