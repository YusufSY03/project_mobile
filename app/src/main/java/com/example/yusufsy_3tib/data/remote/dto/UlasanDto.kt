package com.example.yusufsy_3tib.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UlasanDto(
    val id: Long = 0,
    @SerializedName("destinasi_slug") val destinasiSlug: String = "",
    @SerializedName("pengguna_id") val penggunaId: Long? = null,
    @SerializedName("nama_pengunjung") val namaPengunjung: String? = null,
    val rating: Int = 0,
    val komentar: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class UlasanBaru(
    @SerializedName("destinasi_slug") val destinasiSlug: String,
    @SerializedName("pengguna_id") val penggunaId: Long,
    @SerializedName("nama_pengunjung") val namaPengunjung: String,
    val rating: Int,
    val komentar: String
)

// Dipakai untuk menyamakan nama di ulasan lama setelah pengguna mengganti nama tampilan
data class UlasanUbahNama(
    @SerializedName("nama_pengunjung") val namaPengunjung: String
)
