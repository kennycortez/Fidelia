package com.fidelia.ui.owner.scan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ScanUiState {
    data object Idle : ScanUiState()           // cámara activa, esperando
    data object Processing : ScanUiState()     // procesando QR escaneado
    data class Success(val message: String) : ScanUiState()
    data class Failure(val message: String) : ScanUiState()
}

class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FideliaApp
    private val qrRepo = app.qrRepository
    private val authRepo = app.authRepository
    private val bizRepo = app.businessRepository

    private val _state = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    private var businessId = ""
    private var businessName = ""

    init { loadBusiness() }

    private fun loadBusiness() {
        val uid = authRepo.currentUser?.uid ?: return
        viewModelScope.launch {
            val result = bizRepo.getBusinessByOwner(uid)
            if (result.isSuccess) {
                val biz = result.getOrNull()
                businessId = biz?.id ?: ""
                businessName = biz?.name ?: ""
            }
        }
    }

    fun processQRCode(rawValue: String) {
        if (_state.value is ScanUiState.Processing) return  // evitar doble escaneo
        val ownerId = authRepo.currentUser?.uid ?: return

        viewModelScope.launch {
            _state.value = ScanUiState.Processing
            val result = qrRepo.processScannedQR(
                qrContent    = rawValue,
                ownerId      = ownerId,
                businessId   = businessId,
                businessName = businessName
            )
            if (result.isSuccess) {
                val scanResult = result.getOrNull()!!
                _state.value = if (scanResult.success) ScanUiState.Success(scanResult.message)
                               else ScanUiState.Failure(scanResult.message)
            } else {
                _state.value = ScanUiState.Failure(result.exceptionOrNull()?.localizedMessage ?: "Error al procesar el QR")
            }
        }
    }

    fun resetToIdle() { _state.value = ScanUiState.Idle }
}
