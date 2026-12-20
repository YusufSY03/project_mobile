package com.example.yusufsy_3tib.data.repo

import com.example.yusufsy_3tib.data.remote.RetrofitClient
import com.example.yusufsy_3tib.data.remote.dto.PenggunaBaru
import com.example.yusufsy_3tib.data.remote.dto.PenggunaDto
import com.example.yusufsy_3tib.data.remote.dto.PenggunaUbah
import com.example.yusufsy_3tib.data.remote.dto.UlasanUbahNama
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

sealed class HasilUbahProfil {
    object Sukses : HasilUbahProfil()
    object PasswordLamaSalah : HasilUbahProfil()
    object GagalJaringan : HasilUbahProfil()
    data class GagalServer(val kode: Int) : HasilUbahProfil()
}

class AuthRepository {

    // Mengubah nama dan/atau password. namaBaru null = nama tidak diubah,
    // passwordBaru null = password tidak diubah. Role tidak pernah ikut terkirim.
    suspend fun ubahProfil(
        userId: Long,
        username: String,
        namaBaru: String?,
        passwordLama: String?,
        passwordBaru: String?
    ): HasilUbahProfil = withContext(Dispatchers.IO) {
        try {
            // (a) Bila ganti password, pastikan password lama cocok dulu
            if (passwordBaru != null) {
                val cek = RetrofitClient.api.cariPengguna("eq.$username")
                if (!cek.isSuccessful) {
                    return@withContext HasilUbahProfil.GagalServer(cek.code())
                }
                val pengguna = cek.body()?.firstOrNull()
                    ?: return@withContext HasilUbahProfil.PasswordLamaSalah
                if (pengguna.passwordHash != HashUtil.sha256(passwordLama.orEmpty())) {
                    return@withContext HasilUbahProfil.PasswordLamaSalah
                }
            }

            // (b) Ubah baris pengguna
            val body = PenggunaUbah(
                namaTampilan = namaBaru,
                passwordHash = passwordBaru?.let { HashUtil.sha256(it) }
            )
            val respons = RetrofitClient.api.ubahPengguna("eq.$userId", body)
            if (!respons.isSuccessful) {
                return@withContext HasilUbahProfil.GagalServer(respons.code())
            }

            // (c) Samakan nama di ulasan lama; kegagalan di sini diabaikan
            if (namaBaru != null) {
                try {
                    RetrofitClient.api.ubahNamaUlasan("eq.$userId", UlasanUbahNama(namaBaru))
                } catch (e: IOException) {
                    // Diabaikan: perubahan profil tetap dianggap berhasil
                }
            }
            HasilUbahProfil.Sukses
        } catch (e: IOException) {
            HasilUbahProfil.GagalJaringan
        }
    }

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
