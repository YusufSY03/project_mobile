package com.example.yusufsy_3tib.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cache_destinasi")
data class DestinasiEntity(
    @PrimaryKey val slug: String,
    val nama: String,
    val daerahSlug: String,
    val kategori: String,
    val deskripsi: String,
    val lokasi: String,
    val latitude: Double,
    val longitude: Double
)
