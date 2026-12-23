package com.example.databaseapp074.data

import com.example.databaseapp074.BuildConfig
import com.example.databaseapp074.security.TokenManager
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private fun buildRetrofit(tokenManager: TokenManager): Retrofit {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    fun createAuthApi(tokenManager: TokenManager): AuthApiService =
        buildRetrofit(tokenManager).create(AuthApiService::class.java)

    fun createCatatanApi(tokenManager: TokenManager): CatatanApiService =
        buildRetrofit(tokenManager).create(CatatanApiService::class.java)
}
