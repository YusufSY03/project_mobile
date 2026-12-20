package com.example.yusufsy_3tib.data.local.entity

import androidx.room.Entity

// Wishlist per pengguna: kunci gabungan id pengguna + slug destinasi
@Entity(tableName = "bookmark_destinasi", primaryKeys = ["userId", "slug"])
data class BookmarkEntity(
    val userId: Long,
    val slug: String,
    val createdAt: Long = System.currentTimeMillis()
)
