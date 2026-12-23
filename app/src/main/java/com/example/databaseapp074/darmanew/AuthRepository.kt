package com.example.databaseapp074.data

import com.example.databaseapp074.security.TokenManager
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Mengelola alur Authentication (Register, Login, Cek Sesi /auth/me, dan Logout)
 * serta menyimpan JWT secara aman via [TokenManager] (EncryptedSharedPreferences AES-256).
 */
class AuthRepository(
    private val api: AuthApiService,
    private val tokenManager: TokenManager
) {
    fun isLoggedIn(): Boolean = tokenManager.hasToken()

    fun logout() {
        tokenManager.clearToken()
    }

    suspend fun register(
        nama: String,
        email: String,
        password: String
    ): Result<UserProfileDto> = runCatchingAuth(clearTokenOn401 = false) {
        val response = api.register(
            RegisterRequest(
                nama = nama.trim(),
                email = email.trim(),
                password = password
            )
        )
        tokenManager.saveToken(response.token)
        response.user
    }

    suspend fun login(email: String, password: String): Result<UserProfileDto> =
        runCatchingAuth(clearTokenOn401 = false) {
            val response = api.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )
            tokenManager.saveToken(response.token)
            response.user
        }

    suspend fun ambilProfilAktif(): Result<UserProfileDto> =
        runCatchingAuth(clearTokenOn401 = true) {
            api.getProfile()
        }

    private suspend inline fun <T> runCatchingAuth(
        clearTokenOn401: Boolean,
        block: suspend () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Result.failure(
            Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
        )
    } catch (e: HttpException) {
        val pesanServer = parseErrorMessage(e)
        if (e.code() == 401 && clearTokenOn401) {
            tokenManager.clearToken()
            Result.failure(
                SessionExpiredException(pesanServer ?: "Sesi habis, silakan login ulang.")
            )
        } else {
            Result.failure(
                Exception(pesanServer ?: "Autentikasi gagal (HTTP ${e.code()}).")
            )
        }
    } catch (e: SerializationException) {
        Result.failure(Exception("Format respons server tidak sesuai."))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan saat autentikasi."))
    }

    private fun parseErrorMessage(exception: HttpException): String? {
        val rawBody = exception.response()?.errorBody()?.string()?.trim().orEmpty()
        if (rawBody.isBlank()) return null
        return runCatching {
            RetrofitClient.json.decodeFromString<ApiErrorResponse>(rawBody).error
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }
}
