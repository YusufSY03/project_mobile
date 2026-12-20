package com.example.yusufsy_3tib.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.yusufsy_3tib.data.local.entity.CatatanEntity

@Dao
interface CatatanDao {

    @Query("SELECT * FROM catatan_perjalanan WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getAll(userId: Long): List<CatatanEntity>

    @Insert
    suspend fun insert(catatan: CatatanEntity)

    @Delete
    suspend fun delete(catatan: CatatanEntity)
}