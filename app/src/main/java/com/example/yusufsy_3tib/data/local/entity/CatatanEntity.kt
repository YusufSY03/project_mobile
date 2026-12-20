package com.example.yusufsy_3tib.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catatan_perjalanan")
data class CatatanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    val destinasi: String,
    val isiCatatan: String,
    val createdAt: Long = System.currentTimeMillis(),
    val fotoPath: String? = null,
    // Pemilik catatan (id pengguna). Bukan kunci, hanya penyaring.
    @ColumnInfo(defaultValue = "0") val userId: Long = 0
)
