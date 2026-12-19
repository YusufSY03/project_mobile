package com.example.yusufsy_3tib.data.repo

import com.example.yusufsy_3tib.data.remote.RetrofitClient
import com.example.yusufsy_3tib.data.remote.dto.UlasanBaru
import com.example.yusufsy_3tib.data.remote.dto.UlasanDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class UlasanRepository {

    // Mengembalikan null bila gagal (jaringan atau server)
    suspend fun ambil(slug: String): List<UlasanDto>? = withContext(Dispatchers.IO) {
        try {
            val respons = RetrofitClient.api.ambilUlasan("eq.$slug")
            if (respons.isSuccessful) respons.body().orEmpty() else null
        } catch (e: IOException) {
            null
        }
    }

    suspend fun kirim(baru: UlasanBaru): Boolean = withContext(Dispatchers.IO) {
        try {
            RetrofitClient.api.kirimUlasan(baru).isSuccessful
        } catch (e: IOException) {
            false
        }
    }

    suspend fun hapus(id: Long): Boolean = withContext(Dispatchers.IO) {
        try {
            RetrofitClient.api.hapusUlasan("eq.$id").isSuccessful
        } catch (e: IOException) {
            false
        }
    }
}
