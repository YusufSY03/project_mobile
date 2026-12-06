package com.example.yusufsy_3tib.viral

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.api.RetrofitClient
import com.example.yusufsy_3tib.databinding.ActivityUlasanViralFormBinding
import kotlinx.coroutines.launch

class UlasanViralFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityUlasanViralFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        val namaDestinasi = intent.getStringExtra("nama_destinasi") ?: ""

        // Mode tambah (POST) atau edit (PATCH), dibedakan dari ada tidaknya id
        val isEdit = intent.hasExtra("id")
        val ulasanId = intent.getLongExtra("id", 0)

        binding.toolbar.title = getString(
            if (isEdit) R.string.title_form_ulasan_edit else R.string.title_form_ulasan_tambah
        )
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.tvNamaDestinasi.text =
            getString(R.string.label_destinasi_ulasan, namaDestinasi)
        binding.btnSaveUlasan.text = getString(
            if (isEdit) R.string.btn_update_viral else R.string.btn_simpan_viral
        )

        if (isEdit) {
            binding.etNamaPengunjung.setText(intent.getStringExtra("nama_pengunjung"))
            binding.etRating.setText(intent.getStringExtra("rating"))
            binding.etKomentar.setText(intent.getStringExtra("komentar"))
        }

        binding.btnSaveUlasan.setOnClickListener {
            val namaPengunjung = binding.etNamaPengunjung.text.toString().trim()
            val rating = binding.etRating.text.toString().trim()
            val komentar = binding.etKomentar.text.toString().trim()

            if (namaPengunjung.isBlank() || rating.isBlank() || komentar.isBlank()) {
                Toast.makeText(
                    this, getString(R.string.toast_isi_semua_kolom), Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val nilai = rating.toIntOrNull()
            if (nilai == null || nilai !in 1..5) {
                Toast.makeText(
                    this, getString(R.string.toast_rating_tidak_valid), Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "nama_destinasi" to namaDestinasi,
                "nama_pengunjung" to namaPengunjung,
                "rating" to rating,
                "komentar" to komentar
            )

            binding.btnSaveUlasan.isEnabled = false
            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.ulasanService
                    val response = if (isEdit) {
                        api.editUlasan(RetrofitClient.API_KEY, "eq.$ulasanId", data)
                    } else {
                        api.addUlasan(RetrofitClient.API_KEY, data)
                    }
                    if (response.isSuccessful) {
                        finish()
                    } else {
                        Toast.makeText(
                            this@UlasanViralFormActivity,
                            getString(R.string.toast_gagal_kode, response.code()),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@UlasanViralFormActivity,
                        getString(R.string.toast_koneksi_gagal),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                binding.btnSaveUlasan.isEnabled = true
            }
        }
    }
}

