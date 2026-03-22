package com.fidelia.ui.owner.promotion

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import com.fidelia.data.model.Promotion
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

sealed class CreatePromoState {
    data object Idle : CreatePromoState()
    data object Loading : CreatePromoState()
    data object Success : CreatePromoState()
    data class Error(val message: String) : CreatePromoState()
}

class CreatePromotionViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FideliaApp
    private val authRepo = app.authRepository
    private val bizRepo = app.businessRepository

    private val _state = MutableStateFlow<CreatePromoState>(CreatePromoState.Idle)
    val state: StateFlow<CreatePromoState> = _state.asStateFlow()

    fun createPromotion(title: String, description: String, daysValid: Int) {
        if (title.isBlank()) { _state.value = CreatePromoState.Error("El título es obligatorio"); return }
        val uid = authRepo.currentUser?.uid ?: return
        viewModelScope.launch {
            _state.value = CreatePromoState.Loading
            val bizResult = bizRepo.getBusinessByOwner(uid)
            if (!bizResult.isSuccess) {
                _state.value = CreatePromoState.Error(bizResult.exceptionOrNull()?.localizedMessage ?: "Error")
                return@launch
            }
            val business = bizResult.getOrNull()
            if (business == null) { _state.value = CreatePromoState.Error("No tienes un negocio registrado"); return@launch }

            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, daysValid) }
            val promo = Promotion(
                businessId   = business.id,
                businessName = business.name,
                title        = title.trim(),
                description  = description.trim(),
                validUntil   = Timestamp(cal.time),
                active       = true
            )
            val createResult = bizRepo.createPromotion(promo)
            _state.value = if (createResult.isSuccess) CreatePromoState.Success
                           else CreatePromoState.Error(createResult.exceptionOrNull()?.localizedMessage ?: "Error al crear")
        }
    }

    fun resetState() { _state.value = CreatePromoState.Idle }
}
