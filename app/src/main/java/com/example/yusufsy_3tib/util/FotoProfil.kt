package com.example.yusufsy_3tib.util

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Foto profil per pengguna, disimpan sebagai berkas. Keberadaan berkas = sudah ada foto.
// Logout tidak menghapus foto, jadi foto muncul lagi saat akun itu masuk kembali.
object FotoProfil {

    fun berkas(context: Context, userId: Long): File =
        File(context.filesDir, "profil/pp_$userId.jpg")

    fun ada(context: Context, userId: Long): Boolean {
        val f = berkas(context, userId)
        return f.exists() && f.length() > 0
    }

    // Menyalin isi uri ke berkas foto profil; false bila gagal atau hasilnya kosong
    suspend fun simpan(context: Context, userId: Long, uri: Uri): Boolean =
        withContext(Dispatchers.IO) {
            val tujuan = berkas(context, userId)
            try {
                tujuan.parentFile?.mkdirs()
                context.contentResolver.openInputStream(uri)?.use { masuk ->
                    tujuan.outputStream().use { keluar -> masuk.copyTo(keluar) }
                }
                if (tujuan.length() > 0) {
                    true
                } else {
                    tujuan.delete()
                    false
                }
            } catch (e: Exception) {
                tujuan.delete()
                false
            }
        }

    // Memuat foto bulat dengan Glide. Signature = waktu ubah berkas, supaya cache tidak menampilkan foto lama.
    fun tampilkan(context: Context, userId: Long, tujuan: ImageView) {
        val f = berkas(context, userId)
        Glide.with(tujuan).load(f).signature(ObjectKey(f.lastModified())).circleCrop().into(tujuan)
    }

    fun hapus(context: Context, userId: Long) {
        berkas(context, userId).delete()
    }
}
