package com.example.databaseapp074.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Delegate ini wajib berada di tingkat file, bukan di dalam kelas.
 * DataStore menolak dibuat dua kali untuk nama file yang sama.
 */
private val Context.pengaturanDataStore by preferencesDataStore(name = "pengaturan_catatan")

private object KunciPengaturan {
    val NAMA_PENGGUNA = stringPreferencesKey("nama_pengguna")
    val TAMPILKAN_ISI = booleanPreferencesKey("tampilkan_isi")
}

/**
 * Menyimpan pengaturan kecil berbentuk kunci-nilai.
 * Bukan tempat daftar catatan: itu tugas Room.
 */
class PengaturanDataStore(private val context: Context) {
    val namaPengguna: Flow<String> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.NAMA_PENGGUNA] ?: ""
    }

    val tampilkanIsi: Flow<Boolean> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.TAMPILKAN_ISI] ?: true
    }

    suspend fun simpanNama(nama: String) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.NAMA_PENGGUNA] = nama.trim()
        }
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.TAMPILKAN_ISI] = tampilkan
        }
    }
}