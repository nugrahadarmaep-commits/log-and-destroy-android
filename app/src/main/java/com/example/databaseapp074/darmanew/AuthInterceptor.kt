package com.example.databaseapp074.data

import com.example.databaseapp074.security.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menyisipkan header `Authorization: Bearer <token>` otomatis ke semua request terproteksi.
 * Endpoint publik (`/auth/login` dan `/auth/register`) dikecualikan.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        val isPublicAuthEndpoint =
            path.endsWith("/auth/login") || path.endsWith("/auth/register")

        if (isPublicAuthEndpoint) {
            return chain.proceed(original)
        }

        val token = tokenManager.getToken()
        if (token.isNullOrBlank()) {
            return chain.proceed(original)
        }

        val authenticatedRequest = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
