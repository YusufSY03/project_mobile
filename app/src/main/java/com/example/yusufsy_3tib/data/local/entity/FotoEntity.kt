package com.example.yusufsy_3tib.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cache_foto")
data class FotoEntity(
    @PrimaryKey val id: Long,
    val slug: String,
    val nomor: Int,
    val urlFoto: String,
    val linkSumber: String,
    val fotografer: String,
    val lisensi: String
)
