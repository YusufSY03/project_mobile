package com.example.yusufsy_3tib.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cache_daerah")
data class DaerahEntity(
    @PrimaryKey val slug: String,
    val nama: String,
    val jenis: String,
    val deskripsiSingkat: String,
    val sumber: String
)
