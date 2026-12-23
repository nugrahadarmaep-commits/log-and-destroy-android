package com.example.databaseapp074.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Database Room menyatukan entity dan DAO, lalu membuka satu file SQLite.
 *
 * Instance dijaga tunggal. Membuka database berulang kali boros dan bisa bentrok.
 * Selalu pakai applicationContext, bukan Activity, supaya database tidak ikut
 * tertahan oleh layar yang sudah ditutup.
 *
 * exportSchema dimatikan karena praktikum ini belum memakai file skema.
 * Pada aplikasi yang sudah rilis, skema diekspor dan perubahan tabel wajib lewat Migration.
 */
@Database(
    entities = [Catatan::class],
    version = 1,
    exportSchema = false
)
abstract class CatatanDatabase : RoomDatabase() {
    abstract fun catatanDao(): CatatanDao

    companion object {
        @Volatile
        private var INSTANCE: CatatanDatabase? = null

        fun getInstance(context: Context): CatatanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CatatanDatabase::class.java,
                    "catatan_kuliah.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}