package com.example.databaseapp074.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) adalah satu-satunya tempat perintah SQL ditulis.
 *
 * Fungsi suspend dijalankan di luar main thread. Room yang memindahkannya.
 * Fungsi yang mengembalikan Flow tidak memakai suspend: Room mengirim daftar baru
 * setiap kali tabel berubah, dan pengamat pertama langsung mendapat isi tabel saat ini.
 */
@Dao
interface CatatanDao {
    @Query("SELECT * FROM catatan ORDER BY dibuat_pada DESC")
    fun amatiSemua(): Flow<List<Catatan>>

    @Query("SELECT * FROM catatan WHERE id = :id")
    suspend fun cariById(id: Long): Catatan?

    @Insert
    suspend fun sisipkan(catatan: Catatan): Long

    @Update
    suspend fun perbarui(catatan: Catatan)

    @Delete
    suspend fun hapus(catatan: Catatan)

    @Query("DELETE FROM catatan WHERE id = :id")
    suspend fun hapusById(id: Long)
}