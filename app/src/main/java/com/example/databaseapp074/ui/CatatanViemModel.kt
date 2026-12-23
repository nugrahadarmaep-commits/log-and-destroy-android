package com.example.databaseapp074.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.databaseapp074.data.CatatanRepository
import com.example.databaseapp074.data.PengaturanDataStore
import com.example.databaseapp074.data.RetrofitClient
import com.example.databaseapp074.data.SessionExpiredException
import com.example.databaseapp074.security.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatatanViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)
    private val repository = CatatanRepository(
        api = RetrofitClient.createCatatanApi(tokenManager),
        dataStore = PengaturanDataStore(application),
        tokenManager = tokenManager
    )

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    private var activeUserId: Long? = null

    init {
        amatiPreferensi()
    }

    fun pastikanDimuatUntukUser(userId: Long) {
        if (activeUserId == userId) return
        activeUserId = userId
        _uiState.update {
            it.copy(
                sesiKedaluwarsaPesan = null,
                catatanYangDiedit = null,
                judulInput = "",
                isiInput = "",
                pesan = null
            )
        }
        muatCatatan()
    }

    fun resetSesiLokal() {
        activeUserId = null
        _uiState.update {
            it.copy(
                networkState = CatatanNetworkState.Loading,
                sesiKedaluwarsaPesan = null,
                catatanYangDiedit = null,
                judulInput = "",
                isiInput = "",
                sedangMenyimpan = false,
                pesan = null
            )
        }
    }

    private fun amatiPreferensi() {
        viewModelScope.launch {
            combine(
                repository.namaPengguna,
                repository.tampilkanIsi
            ) { nama, tampilkan ->
                nama to tampilkan
            }.collect { (nama, tampilkan) ->
                _uiState.update { current ->
                    current.copy(
                        namaTersimpan = nama,
                        tampilkanIsi = tampilkan
                    )
                }
            }
        }
    }

    private fun muatCatatan() {
        _uiState.update { it.copy(networkState = CatatanNetworkState.Loading) }
        viewModelScope.launch {
            repository.ambilSemuaCatatan()
                .onSuccess { daftar ->
                    _uiState.update { it.copy(networkState = CatatanNetworkState.Success(daftar)) }
                }
                .onFailure { error ->
                    if (error is SessionExpiredException) {
                        _uiState.update {
                            it.copy(
                                sesiKedaluwarsaPesan = error.message
                                    ?: "Sesi habis, silakan login ulang."
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                networkState = CatatanNetworkState.Error(
                                    error.message ?: "Gagal memuat catatan."
                                )
                            )
                        }
                    }
                }
        }
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
            CatatanEvent.MuatUlang -> muatCatatan()
            is CatatanEvent.JudulBerubah -> {
                _uiState.update { it.copy(judulInput = event.nilai, pesan = null) }
            }
            is CatatanEvent.IsiBerubah -> {
                _uiState.update { it.copy(isiInput = event.nilai, pesan = null) }
            }
            CatatanEvent.Simpan -> simpanCatatan()
            is CatatanEvent.Hapus -> hapusCatatan(event.id)
            is CatatanEvent.MulaiUbah -> {
                _uiState.update {
                    it.copy(
                        catatanYangDiedit = event.catatan,
                        judulInput = event.catatan.judul,
                        isiInput = event.catatan.isi,
                        pesan = null
                    )
                }
            }
            CatatanEvent.BatalUbah -> {
                _uiState.update {
                    it.copy(
                        catatanYangDiedit = null,
                        judulInput = "",
                        isiInput = "",
                        sedangMenyimpan = false,
                        pesan = null
                    )
                }
            }
            is CatatanEvent.NamaBerubah -> {
                _uiState.update { it.copy(namaInput = event.nilai) }
            }
            CatatanEvent.SimpanNama -> {
                val nama = _uiState.value.namaInput
                viewModelScope.launch {
                    repository.simpanNama(nama)
                    _uiState.update { it.copy(namaInput = "", pesan = "Nama disimpan") }
                }
            }
            is CatatanEvent.TampilkanIsiBerubah -> {
                viewModelScope.launch {
                    repository.simpanTampilkanIsi(event.nilai)
                }
            }
            CatatanEvent.PesanDitampilkan -> {
                _uiState.update { it.copy(pesan = null) }
            }
        }
    }

    private fun simpanCatatan() {
        val currentState = _uiState.value
        if (currentState.sedangMenyimpan) return

        val judul = currentState.judulInput.trim()
        val isi = currentState.isiInput.trim()

        if (judul.isEmpty()) {
            _uiState.update { it.copy(pesan = "Judul tidak boleh kosong") }
            return
        }

        _uiState.update { it.copy(sedangMenyimpan = true, pesan = null) }

        viewModelScope.launch {
            val targetEdit = currentState.catatanYangDiedit
            if (targetEdit != null) {
                repository.perbarui(targetEdit.id, judul, isi)
                    .onSuccess { updated ->
                        _uiState.update { state ->
                            val daftarLama =
                                (state.networkState as? CatatanNetworkState.Success)?.daftar
                                    ?: emptyList()
                            val daftarBaru =
                                daftarLama.map { if (it.id == updated.id) updated else it }
                            state.copy(
                                networkState = CatatanNetworkState.Success(daftarBaru),
                                catatanYangDiedit = null,
                                judulInput = "",
                                isiInput = "",
                                sedangMenyimpan = false,
                                pesan = "Catatan diperbarui"
                            )
                        }
                    }
                    .onFailure { error -> tanganiErrorMutasi(error, "Gagal memperbarui catatan") }
            } else {
                repository.sisipkan(judul, isi)
                    .onSuccess { baru ->
                        _uiState.update { state ->
                            val daftarLama =
                                (state.networkState as? CatatanNetworkState.Success)?.daftar
                                    ?: emptyList()
                            state.copy(
                                networkState = CatatanNetworkState.Success(listOf(baru) + daftarLama),
                                judulInput = "",
                                isiInput = "",
                                sedangMenyimpan = false,
                                pesan = "Catatan disimpan"
                            )
                        }
                    }
                    .onFailure { error -> tanganiErrorMutasi(error, "Gagal menyimpan catatan") }
            }
        }
    }

    private fun hapusCatatan(id: Long) {
        viewModelScope.launch {
            repository.hapusById(id)
                .onSuccess {
                    _uiState.update { state ->
                        val daftarLama =
                            (state.networkState as? CatatanNetworkState.Success)?.daftar
                                ?: emptyList()
                        state.copy(
                            networkState = CatatanNetworkState.Success(
                                daftarLama.filterNot { it.id == id }
                            ),
                            pesan = "Catatan berhasil dihapus"
                        )
                    }
                }
                .onFailure { error -> tanganiErrorMutasi(error, "Gagal menghapus catatan") }
        }
    }

    private fun tanganiErrorMutasi(error: Throwable, fallback: String) {
        if (error is SessionExpiredException) {
            _uiState.update {
                it.copy(
                    sedangMenyimpan = false,
                    sesiKedaluwarsaPesan = error.message ?: "Sesi habis, silakan login ulang."
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    sedangMenyimpan = false,
                    pesan = error.message ?: fallback
                )
            }
        }
    }
}
