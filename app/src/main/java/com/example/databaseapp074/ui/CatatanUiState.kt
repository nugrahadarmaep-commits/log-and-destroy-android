package com.example.databaseapp074.ui

import com.example.databaseapp074.data.Catatan

/**
 * State eksklusif untuk pemuatan daftar catatan dari REST API.
 * Menggunakan sealed interface agar tidak ada kondisi ambigu (misal Loading + Error bersamaan).
 */
sealed interface CatatanNetworkState {
    data object Loading : CatatanNetworkState
    data class Success(val daftar: List<Catatan>) : CatatanNetworkState
    data class Error(val pesan: String) : CatatanNetworkState
}

/**
 * Foto seluruh layar utama catatan pada satu waktu.
 * Daftar catatan berasal dari REST API terproteksi JWT; preferensi ringan dari DataStore.
 */
data class CatatanUiState(
    val networkState: CatatanNetworkState = CatatanNetworkState.Loading,
    val judulInput: String = "",
    val isiInput: String = "",
    val sedangMenyimpan: Boolean = false,
    val pesan: String? = null,
    val sesiKedaluwarsaPesan: String? = null,
    val catatanYangDiedit: Catatan? = null,
    val namaInput: String = "",
    val namaTersimpan: String = "",
    val tampilkanIsi: Boolean = true
) {
    val sedangMengedit: Boolean get() = catatanYangDiedit != null
}
