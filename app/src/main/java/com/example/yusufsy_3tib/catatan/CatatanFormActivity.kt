package com.example.yusufsy_3tib.catatan

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.local.AppDatabase
import com.example.yusufsy_3tib.data.local.entity.CatatanEntity
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.ActivityCatatanFormBinding
import com.example.yusufsy_3tib.util.Sesi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class CatatanFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCatatanFormBinding
    private lateinit var db: AppDatabase
    private var fotoPath: String? = null
    private var tersimpan = false

    // Pemilih foto bawaan sistem (tidak butuh izin penyimpanan)
    private val pilihFoto = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) salinFoto(uri) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCatatanFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
        db = AppDatabase.getInstance(this)

        muatSaranDestinasi()

        binding.btnTambahFoto.setOnClickListener {
            pilihFoto.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.btnHapusFoto.setOnClickListener {
            hapusBerkasFoto()
            fotoPath = null
            binding.cardFoto.visibility = View.GONE
            binding.btnTambahFoto.text = "Tambah Foto"
        }

        binding.btnSimpanCatatan.setOnClickListener { simpan() }
    }

    // Kolom destinasi menyarankan nama dari 28 destinasi (tetap boleh mengetik bebas)
    private fun muatSaranDestinasi() {
        lifecycleScope.launch {
            val nama = WisataRepository(applicationContext).daftarDestinasi().map { it.nama }
            binding.etDestinasi.setAdapter(
                ArrayAdapter(this@CatatanFormActivity, R.layout.item_dropdown, nama)
            )
        }
    }

    private fun salinFoto(uri: Uri) {
        lifecycleScope.launch {
            val hasil = withContext(Dispatchers.IO) {
                try {
                    val folder = File(filesDir, "catatan").apply { mkdirs() }
                    val tujuan = File(folder, "foto_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(uri)?.use { masuk ->
                        tujuan.outputStream().use { keluar -> masuk.copyTo(keluar) }
                    }
                    if (tujuan.length() > 0) tujuan.absolutePath else null
                } catch (e: Exception) {
                    null
                }
            }

            if (hasil == null) {
                Toast.makeText(this@CatatanFormActivity, R.string.catatan_foto_gagal, Toast.LENGTH_SHORT).show()
                return@launch
            }
            hapusBerkasFoto()
            fotoPath = hasil
            binding.cardFoto.visibility = View.VISIBLE
            Glide.with(this@CatatanFormActivity).load(File(hasil)).centerCrop().into(binding.imgPreview)
            binding.btnTambahFoto.text = "Ganti Foto"
        }
    }

    private fun simpan() {
        val judul = binding.etJudul.text.toString().trim()
        val destinasi = binding.etDestinasi.text.toString().trim()
        val isiCatatan = binding.etIsiCatatan.text.toString().trim()

        if (judul.isBlank() || destinasi.isBlank() || isiCatatan.isBlank()) {
            Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSimpanCatatan.isEnabled = false
        lifecycleScope.launch {
            try {
                db.catatanDao().insert(
                    CatatanEntity(
                        judul = judul,
                        destinasi = destinasi,
                        isiCatatan = isiCatatan,
                        fotoPath = fotoPath,
                        userId = Sesi.userId(this@CatatanFormActivity)
                    )
                )
                tersimpan = true
                finish()
            } catch (e: Exception) {
                binding.btnSimpanCatatan.isEnabled = true
                Toast.makeText(this@CatatanFormActivity, "Gagal menyimpan catatan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hapusBerkasFoto() {
        fotoPath?.let { File(it).delete() }
    }

    // Keluar tanpa menyimpan: buang foto yang sempat disalin
    override fun onDestroy() {
        if (!tersimpan && isFinishing) hapusBerkasFoto()
        super.onDestroy()
    }
}
