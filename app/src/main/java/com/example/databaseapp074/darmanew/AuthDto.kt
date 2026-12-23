package com.example.databaseapp074.data

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

@Serializable
data class UserProfileDto(
    val id: Long = 0L,
    val nama: String,
    val email: String,
    val role: String = "mahasiswa"
)

@Serializable
data class AuthResponseDto(
    val token: String,
    val user: UserProfileDto
)

/**
 * Exception khusus saat server membalas HTTP 401 Unauthorized (token kedaluwarsa / tidak valid).
 */
class SessionExpiredException(
    message: String = "Sesi habis, silakan login ulang."
) : Exception(message)
