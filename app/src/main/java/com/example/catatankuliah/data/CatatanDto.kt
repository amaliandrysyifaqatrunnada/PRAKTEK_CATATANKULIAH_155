package com.example.catatankuliah.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO (Data Transfer Object) untuk JSON Serialization Pertemuan 12 REST API.
 */
@Serializable
data class CatatanDto(
    val id: Long = 0,
    val judul: String,
    val isi: String,
    @SerialName("mata_kuliah")
    val mataKuliah: String = "",
    val kategori: String = "",
    @SerialName("dibuat_pada")
    val dibuatPada: Long = System.currentTimeMillis()
)

@Serializable
data class CreateCatatanRequest(
    val judul: String,
    val isi: String,
    @SerialName("mata_kuliah")
    val mataKuliah: String = "",
    val kategori: String = ""
)

@Serializable
data class UpdateCatatanRequest(
    val judul: String,
    val isi: String,
    @SerialName("mata_kuliah")
    val mataKuliah: String = "",
    val kategori: String = ""
)
