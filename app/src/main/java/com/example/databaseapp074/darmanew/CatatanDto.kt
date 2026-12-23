package com.example.databaseapp074.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CatatanDto(
    val id: Long = 0L,
    val judul: String,
    val isi: String = "",
    val selesai: Boolean = false,
    @SerialName("dibuat_pada")
    val dibuatPada: Long = 0L
)

@Serializable
data class CatatanRequest(
    val judul: String,
    val isi: String = "",
    val selesai: Boolean? = null
)

@Serializable
data class ApiErrorResponse(
    val error: String = ""
)

fun CatatanDto.toDomain(): Catatan = Catatan(
    id = id,
    judul = judul,
    isi = isi,
    dibuatPada = dibuatPada
)
