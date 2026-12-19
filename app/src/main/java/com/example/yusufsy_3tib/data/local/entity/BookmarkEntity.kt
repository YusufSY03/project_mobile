package com.example.yusufsy_3tib.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Nama tabel tetap, kunci berubah dari nama destinasi menjadi slug
@Entity(tableName = "bookmark_destinasi")
data class BookmarkEntity(
    @PrimaryKey
    val slug: String,
    val createdAt: Long = System.currentTimeMillis()
)
