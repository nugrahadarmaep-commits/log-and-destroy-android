package com.example.databaseapp074.ui

import com.example.databaseapp074.data.UserProfileDto

/**
 * State eksklusif untuk siklus autentikasi aplikasi.
 */
sealed interface AuthUiState {
    data object Loading : AuthUiState
    data object Unauthenticated : AuthUiState
    data class Authenticated(val user: UserProfileDto) : AuthUiState
    data class Error(val pesan: String) : AuthUiState
}
