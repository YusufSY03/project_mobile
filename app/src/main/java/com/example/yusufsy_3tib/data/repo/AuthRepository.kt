package com.example.yusufsy_3tib.data.repo

import com.example.yusufsy_3tib.data.remote.RetrofitClient
import com.example.yusufsy_3tib.data.remote.dto.PenggunaBaru
import com.example.yusufsy_3tib.data.remote.dto.PenggunaDto
import com.example.yusufsy_3tib.util.HashUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

sealed class HasilAuth {
    data class Sukses(val pengguna: PenggunaDto) : HasilAuth()
    object GagalKredensial : HasilAuth()
    object UsernameAda : HasilAuth()
    object GagalJaringan : HasilAuth()
    data class GagalServer(val kode: Int) : HasilAuth()
}

class AuthRepository {

    suspend fun login(username: String, password: String): HasilAuth =
        withContext(Dispatchers.IO) {
            try {
                val respons = RetrofitClient.api.cariPengguna("eq.$username")
                if (!respons.isSuccessful) {
                    return@withContext HasilAuth.GagalServer(respons.code())
                }
                val pengguna = respons.body()?.firstOrNull()
                    ?: return@withContext HasilAuth.GagalKredensial
                if (pengguna.passwordHash == HashUtil.sha256(password)) {
                    HasilAuth.Sukses(pengguna)
                } else {
                    HasilAuth.GagalKredensial
                }
            } catch (e: IOException) {
                HasilAuth.GagalJaringan
            }
        }

    suspend fun daftar(namaTampilan: String, username: String, password: String): HasilAuth =
        withContext(Dispatchers.IO) {
            try {
                val body = PenggunaBaru(username, HashUtil.sha256(password), namaTampilan)
                val respons = RetrofitClient.api.daftarPengguna(body)
                when {
                    respons.code() == 409 -> HasilAuth.UsernameAda
                    !respons.isSuccessful -> HasilAuth.GagalServer(respons.code())
                    else -> {
                        val pengguna = respons.body()?.firstOrNull()
                            ?: return@withContext HasilAuth.GagalServer(respons.code())
                        HasilAuth.Sukses(pengguna)
                    }
                }
            } catch (e: IOException) {
                HasilAuth.GagalJaringan
            }
        }
}
