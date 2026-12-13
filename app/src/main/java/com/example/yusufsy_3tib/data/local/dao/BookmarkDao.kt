package com.example.yusufsy_3tib.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.yusufsy_3tib.data.local.entity.BookmarkEntity

@Dao
interface BookmarkDao {

    @Query("SELECT namaDestinasi FROM bookmark_destinasi ORDER BY createdAt DESC")
    suspend fun getAllNama(): List<String>

    @Query("SELECT COUNT(*) FROM bookmark_destinasi WHERE namaDestinasi = :nama")
    suspend fun hitung(nama: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmark_destinasi WHERE namaDestinasi = :nama")
    suspend fun hapusByNama(nama: String)
}
