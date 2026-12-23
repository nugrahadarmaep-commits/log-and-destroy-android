package com.example.databaseapp074.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity Room: satu objek [Catatan] sama dengan satu baris di tabel `catatan`.
 *
 * Nilai disimpan sebagai kolom SQLite, bukan sebagai objek Kotlin di memori.
 * [id] dibuat otomatis oleh database. Nilai 0 berarti "belum punya id, buat yang baru".
 * Waktu disimpan sebagai Long (milidetik), bukan tipe Date, supaya tidak perlu TypeConverter.
 */
@Entity(tableName = "catatan")
data class Catatan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val judul: String,
    val isi: String,
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: Long = System.currentTimeMillis()
)