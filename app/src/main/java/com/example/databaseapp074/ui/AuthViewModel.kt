package com.example.databaseapp074.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.databaseapp074.data.AuthRepository
import com.example.databaseapp074.data.RetrofitClient
import com.example.databaseapp074.data.SessionExpiredException
import com.example.databaseapp074.security.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)
    private val repository = AuthRepository(
        api = RetrofitClient.createAuthApi(tokenManager),
        tokenManager = tokenManager
    )

    private val _uiState = MutableStateFlow<AuthUiState>(
        if (repository.isLoggedIn()) AuthUiState.Loading else AuthUiState.Unauthenticated
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        if (repository.isLoggedIn()) {
            muatProfilSesi()
        }
    }

    private fun muatProfilSesi() {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.ambilProfilAktif()
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Authenticated(user)
                }
                .onFailure { error ->
                    if (error is SessionExpiredException) {
                        _uiState.value = AuthUiState.Error(
                            error.message ?: "Sesi habis, silakan login ulang."
                        )
                    } else {
                        _uiState.value = AuthUiState.Error(
                            error.message ?: "Gagal memverifikasi sesi. Silakan login kembali."
                        )
                    }
                }
        }
    }

    fun login(email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.login(email, password)
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Authenticated(user)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(
                        error.message ?: "Email atau password salah."
                    )
                }
        }
    }

    fun register(nama: String, email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.register(nama, email, password)
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Authenticated(user)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(
                        error.message ?: "Gagal mendaftarkan akun."
                    )
                }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState.Unauthenticated
    }

    fun onSessionExpired(pesan: String) {
        repository.logout()
        _uiState.value = AuthUiState.Error(pesan)
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) {
            _uiState.value = AuthUiState.Unauthenticated
        }
    }
}
