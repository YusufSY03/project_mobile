package com.example.yusufsy_3tib.data.model

import com.google.gson.annotations.SerializedName

data class DestinasiViral(
    val id: Long,
    val nama: String,
    val lokasi: String,
    val kategori: String,
    val deskripsi: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)