package com.example.yusufsy_3tib.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.yusufsy_3tib.data.local.entity.DaerahEntity
import com.example.yusufsy_3tib.data.local.entity.DestinasiEntity
import com.example.yusufsy_3tib.data.local.entity.FotoEntity

@Dao
interface WisataDao {

    @Query("SELECT * FROM cache_daerah ORDER BY nama")
    suspend fun semuaDaerah(): List<DaerahEntity>

    @Query("SELECT * FROM cache_destinasi ORDER BY nama")
    suspend fun semuaDestinasi(): List<DestinasiEntity>

    @Query("SELECT * FROM cache_foto ORDER BY slug, nomor")
    suspend fun semuaFoto(): List<FotoEntity>

    @Query("DELETE FROM cache_daerah")
    suspend fun hapusDaerah()

    @Query("DELETE FROM cache_destinasi")
    suspend fun hapusDestinasi()

    @Query("DELETE FROM cache_foto")
    suspend fun hapusFoto()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun isiDaerah(daftar: List<DaerahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun isiDestinasi(daftar: List<DestinasiEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun isiFoto(daftar: List<FotoEntity>)
}
