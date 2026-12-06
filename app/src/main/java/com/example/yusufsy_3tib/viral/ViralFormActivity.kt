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
import com.example.yusufsy_3tib.databinding.ActivityViralFormBinding
import kotlinx.coroutines.launch

class ViralFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityViralFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        // Mode tambah (POST) atau edit (PATCH), dibedakan dari ada tidaknya id
        val isEdit = intent.hasExtra("id")
        val destinasiId = intent.getLongExtra("id", 0)

        binding.toolbar.title = getString(
            if (isEdit) R.string.title_form_viral_edit else R.string.title_form_viral_tambah
        )
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSaveViral.text = getString(
            if (isEdit) R.string.btn_update_viral else R.string.btn_simpan_viral
        )

        if (isEdit) {
            binding.etNama.setText(intent.getStringExtra("nama"))
            binding.etLokasi.setText(intent.getStringExtra("lokasi"))
            binding.etKategori.setText(intent.getStringExtra("kategori"))
            binding.etDeskripsi.setText(intent.getStringExtra("deskripsi"))
        }

        binding.btnSaveViral.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val lokasi = binding.etLokasi.text.toString().trim()
            val kategori = binding.etKategori.text.toString().trim()
            val deskripsi = binding.etDeskripsi.text.toString().trim()

            if (nama.isBlank() || lokasi.isBlank() ||
                kategori.isBlank() || deskripsi.isBlank()
            ) {
                Toast.makeText(
                    this, getString(R.string.toast_isi_semua_kolom), Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "nama" to nama,
                "lokasi" to lokasi,
                "kategori" to kategori,
                "deskripsi" to deskripsi
            )

            binding.btnSaveViral.isEnabled = false
            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.service
                    val response = if (isEdit) {
                        api.editDestinasi(RetrofitClient.API_KEY, "eq.$destinasiId", data)
                    } else {
                        api.addDestinasi(RetrofitClient.API_KEY, data)
                    }
                    if (response.isSuccessful) {
                        finish()
                    } else {
                        Toast.makeText(
                            this@ViralFormActivity,
                            getString(R.string.toast_gagal_kode, response.code()),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@ViralFormActivity,
                        getString(R.string.toast_koneksi_gagal),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                binding.btnSaveViral.isEnabled = true
            }
        }
    }
}
