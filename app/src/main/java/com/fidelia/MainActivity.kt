package com.fidelia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fidelia.core.navigation.AppNavigation
import com.fidelia.core.navigation.Screen
import com.fidelia.data.model.UserRole
import com.fidelia.ui.auth.AuthUiState
import com.fidelia.ui.auth.AuthViewModel
import com.fidelia.ui.theme.FideliaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FideliaTheme {
                val authViewModel: AuthViewModel = viewModel()
                val authState by authViewModel.uiState.collectAsState()

                // Determinar destino inicial basado en sesión activa
                val startDestination = when (val s = authState) {
                    is AuthUiState.Authenticated ->
                        if (s.user.role == UserRole.OWNER) Screen.OwnerDashboard.route
                        else Screen.CustomerHome.route
                    else -> Screen.Login.route
                }

                AppNavigation(startDestination = startDestination)
            }
        }
    }
}
