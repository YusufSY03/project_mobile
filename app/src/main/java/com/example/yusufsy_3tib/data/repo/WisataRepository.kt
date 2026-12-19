package com.example.yusufsy_3tib.data.repo

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.example.yusufsy_3tib.data.local.AppDatabase
import com.example.yusufsy_3tib.data.local.entity.DaerahEntity
import com.example.yusufsy_3tib.data.local.entity.DestinasiEntity
import com.example.yusufsy_3tib.data.local.entity.FotoEntity
import com.example.yusufsy_3tib.data.model.Daerah
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Satu pintu untuk data wisata: ambil dari Supabase, simpan di Room, baca dari Room
class WisataRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val dao = db.wisataDao()

    companion object {
        const val TAG = "JRM_SINKRON"
    }

    // Ambil data terbaru dari Supabase lalu timpa cache. Mengembalikan true bila berhasil.
    suspend fun sinkron(): Boolean = withContext(Dispatchers.IO) {
        try {
            val api = RetrofitClient.api
            val resDaerah = api.ambilDaerah()
            val resDestinasi = api.ambilDestinasi()
            val resFoto = api.ambilFoto()

            if (!resDaerah.isSuccessful || !resDestinasi.isSuccessful || !resFoto.isSuccessful) {
                Log.w(
                    TAG,
                    "Sinkron gagal: daerah=${resDaerah.code()} " +
                        "destinasi=${resDestinasi.code()} foto=${resFoto.code()}"
                )
                return@withContext false
            }

            val daerah = resDaerah.body().orEmpty().map {
                DaerahEntity(it.slug, it.nama, it.jenis.orEmpty(), it.deskripsiSingkat.orEmpty(), it.sumber.orEmpty())
            }
            val destinasi = resDestinasi.body().orEmpty()
                .filter { it.latitude != null && it.longitude != null }
                .map {
                    DestinasiEntity(
                        it.slug, it.nama, it.daerahSlug, it.kategori,
                        it.deskripsi.orEmpty(), it.lokasi.orEmpty(),
                        it.latitude ?: 0.0, it.longitude ?: 0.0
                    )
                }
            val foto = resFoto.body().orEmpty().map {
                FotoEntity(
                    it.id, it.slug, it.nomor, it.urlFoto,
                    it.linkSumber.orEmpty(), it.fotografer.orEmpty(), it.lisensi.orEmpty()
                )
            }

            // Jangan mengosongkan cache bila server mengembalikan data kosong
            if (daerah.isEmpty() || destinasi.isEmpty()) {
                Log.w(TAG, "Sinkron dibatalkan: daerah=${daerah.size} destinasi=${destinasi.size}")
                return@withContext false
            }

            db.withTransaction {
                dao.hapusFoto()
                dao.hapusDestinasi()
                dao.hapusDaerah()
                dao.isiDaerah(daerah)
                dao.isiDestinasi(destinasi)
                dao.isiFoto(foto)
            }
            Log.i(
                TAG,
                "Sinkron berhasil: daerah=${daerah.size} destinasi=${destinasi.size} foto=${foto.size}"
            )
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Sinkron error: ${e.javaClass.simpleName} ${e.message}")
            false
        }
    }

    suspend fun daftarDaerah(): List<Daerah> = withContext(Dispatchers.IO) {
        val destinasi = dao.semuaDestinasi()
        val foto = dao.semuaFoto()
        dao.semuaDaerah().map { d ->
            Daerah(
                slug = d.slug,
                nama = d.nama,
                jenis = d.jenis,
                deskripsiSingkat = d.deskripsiSingkat,
                sampul = foto.firstOrNull { it.slug == d.slug && it.nomor == 0 }?.urlFoto,
                jumlahDestinasi = destinasi.count { it.daerahSlug == d.slug }
            )
        }
    }

    suspend fun daftarDestinasi(): List<Destinasi> = withContext(Dispatchers.IO) {
        val daerah = dao.semuaDaerah().associateBy { it.slug }
        val foto = dao.semuaFoto().groupBy { it.slug }
        dao.semuaDestinasi().map { t ->
            Destinasi(
                slug = t.slug,
                nama = t.nama,
                daerahSlug = t.daerahSlug,
                namaDaerah = daerah[t.daerahSlug]?.nama.orEmpty(),
                kategori = t.kategori,
                deskripsi = t.deskripsi,
                lokasi = t.lokasi,
                latitude = t.latitude,
                longitude = t.longitude,
                foto = foto[t.slug].orEmpty()
                    .filter { it.nomor > 0 }
                    .sortedBy { it.nomor }
                    .map { it.urlFoto }
            )
        }
    }

    suspend fun cariDaerah(slug: String): Daerah? = daftarDaerah().firstOrNull { it.slug == slug }

    suspend fun cariDestinasi(slug: String): Destinasi? =
        daftarDestinasi().firstOrNull { it.slug == slug }

    suspend fun destinasiPerDaerah(daerahSlug: String): List<Destinasi> =
        daftarDestinasi().filter { it.daerahSlug == daerahSlug }

    // Semua baris foto (dipakai halaman Kredit Foto)
    suspend fun semuaFoto(): List<FotoEntity> = withContext(Dispatchers.IO) { dao.semuaFoto() }

    suspend fun semuaDaerahMentah(): List<DaerahEntity> = withContext(Dispatchers.IO) { dao.semuaDaerah() }
}
