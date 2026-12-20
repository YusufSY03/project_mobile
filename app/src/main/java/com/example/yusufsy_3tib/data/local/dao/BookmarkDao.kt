package com.example.yusufsy_3tib.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.yusufsy_3tib.data.local.entity.BookmarkEntity

@Dao
interface BookmarkDao {

    @Query("SELECT slug FROM bookmark_destinasi WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getAllSlug(userId: Long): List<String>

    @Query("SELECT COUNT(*) FROM bookmark_destinasi WHERE userId = :userId AND slug = :slug")
    suspend fun hitung(userId: Long, slug: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmark_destinasi WHERE userId = :userId AND slug = :slug")
    suspend fun hapusBySlug(userId: Long, slug: String)
}
