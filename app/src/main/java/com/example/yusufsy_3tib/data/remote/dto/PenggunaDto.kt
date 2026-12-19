package com.example.yusufsy_3tib.data.remote.dto

import com.google.gson.annotations.SerializedName

// Baris tabel mobile.pengguna yang dibaca dari server
data class PenggunaDto(
    val id: Long = 0,
    val username: String = "",
    @SerializedName("password_hash") val passwordHash: String = "",
    @SerializedName("nama_tampilan") val namaTampilan: String? = null,
    val role: String = "user"
)

// Data yang dikirim saat mendaftar (role diisi otomatis "user" oleh database)
data class PenggunaBaru(
    val username: String,
    @SerializedName("password_hash") val passwordHash: String,
    @SerializedName("nama_tampilan") val namaTampilan: String
)
