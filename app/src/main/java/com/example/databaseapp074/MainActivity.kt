package com.example.databaseapp074

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.databaseapp074.ui.AuthScreen
import com.example.databaseapp074.ui.AuthUiState
import com.example.databaseapp074.ui.AuthViewModel
import com.example.databaseapp074.ui.CatatanScreen
import com.example.databaseapp074.ui.theme.Pertemuan6Theme

/**
 * Activity memasang proteksi layar FLAG_SECURE (anti-screenshot & Recent Apps preview),
 * edge-to-edge, tema Material 3, dan gerbang autentikasi [LogAndDestroyApp].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        enableEdgeToEdge()
        setContent {
            Pertemuan6Theme {
                LogAndDestroyApp()
            }
        }
    }
}

@Composable
private fun LogAndDestroyApp(authViewModel: AuthViewModel = viewModel()) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    when (val state = authState) {
        is AuthUiState.Authenticated -> {
            CatatanScreen(
                user = state.user,
                onLogout = authViewModel::logout,
                onSessionExpired = authViewModel::onSessionExpired
            )
        }

        is AuthUiState.Loading,
        is AuthUiState.Unauthenticated,
        is AuthUiState.Error -> {
            AuthScreen(
                errorMessage = (state as? AuthUiState.Error)?.pesan,
                isLoading = state is AuthUiState.Loading,
                onLogin = authViewModel::login,
                onRegister = authViewModel::register,
                onClearError = authViewModel::clearError
            )
        }
    }
}
