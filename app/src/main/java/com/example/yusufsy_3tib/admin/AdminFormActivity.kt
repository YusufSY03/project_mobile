package com.example.yusufsy_3tib.admin

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.local.entity.DaerahEntity
import com.example.yusufsy_3tib.data.local.entity.FotoEntity
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.data.remote.dto.DestinasiDto
import com.example.yusufsy_3tib.data.repo.AdminRepository
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.ActivityAdminFormBinding
import com.example.yusufsy_3tib.util.Konstanta
import com.example.yusufsy_3tib.util.Sesi
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class AdminFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminFormBinding
    private lateinit var wisata: WisataRepository
    private val admin = AdminRepository()

    private var slugUbah: String? = null
    private var daftarDaerah: List<DaerahEntity> = emptyList()
    private var daerahTerpilih: DaerahEntity? = null
    private var fotoLama: List<FotoEntity> = emptyList()
    private val daftarKategori = listOf("Alam", "Sejarah", "Budaya")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Sesi.isAdmin(this)) {
            finish()
            return
        }
        enableEdgeToEdge()
        binding = ActivityAdminFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }
        binding.toolbar.setNavigationOnClickListener { finish() }

        wisata = WisataRepository(applicationContext)
        slugUbah = intent.getStringExtra(Konstanta.EXTRA_SLUG)
        binding.toolbar.title = if (slugUbah == null) "Tambah Destinasi" else "Ubah Destinasi"

        binding.etDaerah.setOnClickListener { pilihDaerah() }
        binding.etKategori.setOnClickListener { pilihKategori() }
        binding.btnSimpan.setOnClickListener { simpan() }

        lifecycleScope.launch {
            daftarDaerah = wisata.semuaDaerahMentah()
            val slug = slugUbah ?: return@launch
            val destinasi = wisata.cariDestinasi(slug)
            if (destinasi == null) {
                finish()
                return@launch
            }
            fotoLama = wisata.semuaFoto().filter { it.slug == slug }
            isiForm(destinasi)
        }
    }

    private fun isiForm(d: Destinasi) {
        binding.etNama.setText(d.nama)
        // Nama dikunci saat mengubah, karena slug berasal dari nama
        binding.etNama.isEnabled = false
        daerahTerpilih = daftarDaerah.firstOrNull { it.slug == d.daerahSlug }
        binding.etDaerah.setText(d.namaDaerah)
        binding.etKategori.setText(d.kategori)
        binding.etLat.setText(d.latitude.toString())
        binding.etLon.setText(d.longitude.toString())
        binding.etLokasi.setText(d.lokasi)
        binding.etDeskripsi.setText(d.deskripsi)
        binding.etFoto1.setText(fotoLama.firstOrNull { it.nomor == 1 }?.urlFoto.orEmpty())
        binding.etFoto2.setText(fotoLama.firstOrNull { it.nomor == 2 }?.urlFoto.orEmpty())
    }

    private fun pilihDaerah() {
        val nama = daftarDaerah.map { it.nama }.toTypedArray()
        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih Daerah")
            .setItems(nama) { _, indeks ->
                daerahTerpilih = daftarDaerah[indeks]
                binding.etDaerah.setText(daftarDaerah[indeks].nama)
                binding.tilDaerah.error = null
            }
            .show()
    }

    private fun pilihKategori() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih Kategori")
            .setItems(daftarKategori.toTypedArray()) { _, indeks ->
                binding.etKategori.setText(daftarKategori[indeks])
                binding.tilKategori.error = null
            }
            .show()
    }

    // "Air Terjun Sarasah" menjadi "air_terjun_sarasah"
    private fun buatSlug(nama: String): String =
        nama.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    private fun simpan() {
        val nama = binding.etNama.text.toString().trim()
        val kategori = binding.etKategori.text.toString().trim()
        val daerah = daerahTerpilih
        val lat = binding.etLat.text.toString().replace(',', '.').toDoubleOrNull()
        val lon = binding.etLon.text.toString().replace(',', '.').toDoubleOrNull()

        binding.tilNama.error = null
        binding.tilKategori.error = null
        binding.tilLat.error = null
        binding.tilLon.error = null

        if (nama.isEmpty()) {
            binding.tilNama.error = "Wajib diisi"
            return
        }
        if (daerah == null) {
            binding.tilDaerah.error = getString(R.string.admin_pilih_daerah)
            return
        }
        if (kategori.isEmpty()) {
            binding.tilKategori.error = "Wajib dipilih"
            return
        }
        if (lat == null || lon == null) {
            Toast.makeText(this, R.string.admin_koordinat_salah, Toast.LENGTH_SHORT).show()
            return
        }

        val slug = slugUbah ?: buatSlug(nama)
        val data = DestinasiDto(
            slug = slug,
            nama = nama,
            daerahSlug = daerah.slug,
            kategori = kategori,
            deskripsi = binding.etDeskripsi.text.toString().trim(),
            lokasi = binding.etLokasi.text.toString().trim(),
            latitude = lat,
            longitude = lon
        )

        binding.btnSimpan.isEnabled = false
        lifecycleScope.launch {
            // Saat menambah, pastikan slug belum dipakai
            if (slugUbah == null && wisata.cariDestinasi(slug) != null) {
                binding.btnSimpan.isEnabled = true
                binding.tilNama.error = getString(R.string.admin_slug_ada)
                return@launch
            }

            var berhasil = if (slugUbah == null) admin.tambahDestinasi(data) else admin.ubahDestinasi(slug, data)

            // Foto 1 dan 2: kosong dilewati, baru ditambah, berubah diperbarui
            if (berhasil) {
                val daftarUrl = listOf(
                    1 to binding.etFoto1.text.toString().trim(),
                    2 to binding.etFoto2.text.toString().trim()
                )
                for ((nomor, url) in daftarUrl) {
                    if (url.isEmpty()) continue
                    val lama = fotoLama.firstOrNull { it.nomor == nomor }
                    val ok = when {
                        lama == null -> admin.tambahFoto(slug, nomor, url)
                        lama.urlFoto != url -> admin.ubahFoto(slug, nomor, url)
                        else -> true
                    }
                    if (!ok) berhasil = false
                }
            }

            if (berhasil) {
                wisata.sinkron()
                Toast.makeText(this@AdminFormActivity, "Tersimpan", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                binding.btnSimpan.isEnabled = true
                Toast.makeText(this@AdminFormActivity, R.string.admin_simpan_gagal, Toast.LENGTH_LONG).show()
            }
        }
    }
}
