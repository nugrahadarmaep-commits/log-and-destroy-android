package com.example.databaseapp074.ui

import com.example.databaseapp074.data.Catatan

/**
 * Semua tindakan pengguna. UI mengirim event, ViewModel memutuskan perubahan state,
 * pemanggilan REST API, atau penyimpanan DataStore.
 */
sealed interface CatatanEvent {
    data object MuatUlang : CatatanEvent
    data class JudulBerubah(val nilai: String) : CatatanEvent
    data class IsiBerubah(val nilai: String) : CatatanEvent
    data object Simpan : CatatanEvent
    data class Hapus(val id: Long) : CatatanEvent
    data class MulaiUbah(val catatan: Catatan) : CatatanEvent
    data object BatalUbah : CatatanEvent
    data class NamaBerubah(val nilai: String) : CatatanEvent
    data object SimpanNama : CatatanEvent
    data class TampilkanIsiBerubah(val nilai: Boolean) : CatatanEvent
    data object PesanDitampilkan : CatatanEvent
}
