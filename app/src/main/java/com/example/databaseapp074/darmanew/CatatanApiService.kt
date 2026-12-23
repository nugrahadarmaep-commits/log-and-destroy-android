package com.example.databaseapp074.data

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CatatanApiService {
    @GET("catatan")
    suspend fun getSemuaCatatan(
        @Query("status") status: String? = null,
        @Query("q") q: String? = null
    ): List<CatatanDto>

    @POST("catatan")
    suspend fun tambahCatatan(@Body request: CatatanRequest): CatatanDto

    @PUT("catatan/{id}")
    suspend fun perbaruiCatatan(
        @Path("id") id: Long,
        @Body request: CatatanRequest
    ): CatatanDto

    @DELETE("catatan/{id}")
    suspend fun hapusCatatan(@Path("id") id: Long): Response<ResponseBody>
}
