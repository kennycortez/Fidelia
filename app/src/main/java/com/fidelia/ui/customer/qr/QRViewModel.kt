package com.fidelia.ui.customer.qr

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import com.fidelia.data.repository.QRRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class QRScreenState(
    val qrContent: String? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val secondsLeft: Int = 60
)

class QRViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FideliaApp
    private val repo: QRRepository = app.qrRepository
    private val auth = app.authRepository

    private val _state = MutableStateFlow(QRScreenState())
    val state: StateFlow<QRScreenState> = _state.asStateFlow()

    private var refreshJob: Job? = null
    private val REFRESH_INTERVAL_SEC = 60

    init { generateNewToken() }

    fun generateNewToken() {
        val uid = auth.currentUser?.uid ?: run {
            _state.value = _state.value.copy(error = "No autenticado", isLoading = false)
            return
        }
        refreshJob?.cancel()
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repo.generateStampToken(uid)
                .onSuccess { content ->
                    _state.value = _state.value.copy(qrContent = content, isLoading = false, secondsLeft = REFRESH_INTERVAL_SEC)
                    startCountdown()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.localizedMessage)
                }
        }
    }

    private fun startCountdown() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            var seconds = REFRESH_INTERVAL_SEC
            while (isActive && seconds > 0) {
                delay(1000)
                seconds--
                _state.value = _state.value.copy(secondsLeft = seconds)
            }
            if (isActive) generateNewToken()
        }
    }

    override fun onCleared() {
        super.onCleared()
        refreshJob?.cancel()
    }
}

