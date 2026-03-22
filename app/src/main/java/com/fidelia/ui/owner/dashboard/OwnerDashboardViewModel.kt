package com.fidelia.ui.owner.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import com.fidelia.data.model.Business
import com.fidelia.data.model.OwnerMetrics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardState(
    val business: Business? = null,
    val metrics: OwnerMetrics = OwnerMetrics(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class OwnerDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FideliaApp
    private val authRepo = app.authRepository
    private val bizRepo = app.businessRepository

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    val currentUser get() = authRepo.currentUser

    init { load() }

    fun load() {
        val uid = authRepo.currentUser?.uid ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val bizResult = bizRepo.getBusinessByOwner(uid)
            if (bizResult.isSuccess) {
                val business = bizResult.getOrNull()
                _state.value = _state.value.copy(business = business, isLoading = false)
                if (business != null) loadMetrics(business.id)
            } else {
                _state.value = _state.value.copy(isLoading = false, error = bizResult.exceptionOrNull()?.localizedMessage)
            }
        }
    }

    private fun loadMetrics(businessId: String) {
        viewModelScope.launch {
            val result = bizRepo.getOwnerMetrics(businessId)
            if (result.isSuccess) {
                val metrics = result.getOrNull() ?: OwnerMetrics()
                _state.value = _state.value.copy(metrics = metrics)
            }
        }
    }
}
