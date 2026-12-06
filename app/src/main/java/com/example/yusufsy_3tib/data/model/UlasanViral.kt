package com.example.yusufsy_3tib.data.model

import com.google.gson.annotations.SerializedName

data class UlasanViral(
    val id: Long,
    @SerializedName("nama_destinasi")
    val namaDestinasi: String,
    @SerializedName("nama_pengunjung")
    val namaPengunjung: String,
    val rating: String,
    val komentar: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

