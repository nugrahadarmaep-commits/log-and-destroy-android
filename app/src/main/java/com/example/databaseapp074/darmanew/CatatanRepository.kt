package com.example.databaseapp074.data

import com.example.databaseapp074.security.TokenManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Repository menyatukan REST API terproteksi JWT (Retrofit) untuk catatan
 * dan DataStore untuk preferensi non-sensitif.
 */
class CatatanRepository(
    private val api: CatatanApiService,
    private val dataStore: PengaturanDataStore,
    private val tokenManager: TokenManager
) {
    val namaPengguna: Flow<String> = dataStore.namaPengguna
    val tampilkanIsi: Flow<Boolean> = dataStore.tampilkanIsi

    suspend fun ambilSemuaCatatan(): Result<List<Catatan>> = runCatchingApi {
        api.getSemuaCatatan().map { it.toDomain() }
    }

    suspend fun sisipkan(judul: String, isi: String): Result<Catatan> = runCatchingApi {
        api.tambahCatatan(CatatanRequest(judul = judul, isi = isi)).toDomain()
    }

    suspend fun perbarui(id: Long, judul: String, isi: String): Result<Catatan> = runCatchingApi {
        api.perbaruiCatatan(id = id, request = CatatanRequest(judul = judul, isi = isi)).toDomain()
    }

    suspend fun hapusById(id: Long): Result<Unit> = runCatchingApi {
        val response = api.hapusCatatan(id)
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
        response.body()?.close()
    }

    suspend fun simpanNama(nama: String) = dataStore.simpanNama(nama)
    suspend fun simpanTampilkanIsi(tampilkan: Boolean) = dataStore.simpanTampilkanIsi(tampilkan)

    private suspend inline fun <T> runCatchingApi(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Result.failure(
            Exception("Tidak ada koneksi internet atau server tidak terjangkau. Periksa jaringan lalu coba lagi.")
        )
    } catch (e: HttpException) {
        val pesanServer = parseErrorMessage(e)
        if (e.code() == 401) {
            tokenManager.clearToken()
            Result.failure(
                SessionExpiredException(pesanServer ?: "Sesi habis, silakan login ulang.")
            )
        } else {
            Result.failure(
                Exception(pesanServer ?: "Server bermasalah (HTTP ${e.code()}).")
            )
        }
    } catch (e: SerializationException) {
        Result.failure(Exception("Format data dari server tidak sesuai."))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan yang tidak terduga."))
    }

    private fun parseErrorMessage(exception: HttpException): String? {
        val rawBody = exception.response()?.errorBody()?.string()?.trim().orEmpty()
        if (rawBody.isBlank()) return null
        return runCatching {
            RetrofitClient.json.decodeFromString<ApiErrorResponse>(rawBody).error
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }
}
