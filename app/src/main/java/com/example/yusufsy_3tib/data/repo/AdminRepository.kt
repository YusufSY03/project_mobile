package com.example.yusufsy_3tib.data.repo

import com.example.yusufsy_3tib.data.remote.RetrofitClient
import com.example.yusufsy_3tib.data.remote.dto.DestinasiDto
import com.example.yusufsy_3tib.data.remote.dto.FotoBaru
import com.example.yusufsy_3tib.data.remote.dto.FotoUbah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

// Semua fungsi mengembalikan true bila server menerima perubahan
class AdminRepository {
    private val api get() = RetrofitClient.api

    private suspend fun aman(blok: suspend () -> Boolean): Boolean = withContext(Dispatchers.IO) {
        try {
            blok()
        } catch (e: IOException) {
            false
        }
    }

    suspend fun tambahDestinasi(data: DestinasiDto) = aman { api.tambahDestinasi(data).isSuccessful }

    suspend fun ubahDestinasi(slug: String, data: DestinasiDto) =
        aman { api.ubahDestinasi("eq.$slug", data).isSuccessful }

    suspend fun tambahFoto(slug: String, nomor: Int, url: String) =
        aman { api.tambahFoto(FotoBaru(slug, nomor, url, url)).isSuccessful }

    suspend fun ubahFoto(slug: String, nomor: Int, url: String) =
        aman { api.ubahFoto("eq.$slug", "eq.$nomor", FotoUbah(url, url)).isSuccessful }

    // Urutan hapus: ulasan, foto, lalu destinasi
    suspend fun hapusDestinasi(slug: String) = aman {
        api.hapusUlasanDestinasi("eq.$slug").isSuccessful &&
            api.hapusFotoDestinasi("eq.$slug").isSuccessful &&
            api.hapusDestinasi("eq.$slug").isSuccessful
    }
}
