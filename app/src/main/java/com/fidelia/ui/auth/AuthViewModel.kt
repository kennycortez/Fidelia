package com.fidelia.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fidelia.FideliaApp
import com.fidelia.data.model.UserProfile
import com.fidelia.data.model.UserRole
import com.fidelia.data.repository.AuthRepository
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    data object Idle : AuthUiState()
    data object Loading : AuthUiState()
    data class Authenticated(val user: UserProfile) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: AuthRepository = (application as FideliaApp).authRepository

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Comprueba si hay sesión activa al iniciar
    init {
        viewModelScope.launch {
            repo.authStateFlow.collect { firebaseUser ->
                if (firebaseUser != null && _uiState.value is AuthUiState.Idle) {
                    val profile = repo.getUserProfile(firebaseUser.uid)
                    if (profile != null) _uiState.value = AuthUiState.Authenticated(profile)
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repo.signInWithEmail(email, password)
                .onSuccess { _uiState.value = AuthUiState.Authenticated(it) }
                .onFailure { _uiState.value = AuthUiState.Error(it.localizedMessage ?: "Error al iniciar sesión") }
        }
    }

    fun registerWithEmail(email: String, password: String, name: String, role: UserRole) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repo.registerWithEmail(email, password, name, role)
                .onSuccess { _uiState.value = AuthUiState.Authenticated(it) }
                .onFailure { _uiState.value = AuthUiState.Error(it.localizedMessage ?: "Error al registrarse") }
        }
    }

    fun signInWithGoogle(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repo.signInWithGoogle(account)
                .onSuccess { _uiState.value = AuthUiState.Authenticated(it) }
                .onFailure { _uiState.value = AuthUiState.Error(it.localizedMessage ?: "Error con Google") }
        }
    }

    fun signOut() {
        repo.signOut()
        _uiState.value = AuthUiState.Idle
    }

    fun clearError() {
        _uiState.value = AuthUiState.Idle
    }
}

