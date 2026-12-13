package com.example.yusufsy_3tib.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmark_destinasi")
data class BookmarkEntity(
    @PrimaryKey
    val namaDestinasi: String,
    val createdAt: Long = System.currentTimeMillis()
)
