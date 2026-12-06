package com.example.yusufsy_3tib.viral

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.api.RetrofitClient
import com.example.yusufsy_3tib.data.model.UlasanViral
import com.example.yusufsy_3tib.databinding.ActivityUlasanViralBinding
import kotlinx.coroutines.launch

class UlasanViralActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUlasanViralBinding
    private lateinit var adapter: UlasanViralAdapter
    private var namaDestinasi: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUlasanViralBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        namaDestinasi = intent.getStringExtra("nama_destinasi") ?: ""

        binding.toolbar.title = getString(R.string.title_ulasan_viral, namaDestinasi)
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = UlasanViralAdapter(
            onEdit = { ulasan -> openForm(ulasan) },
            onDelete = { ulasan -> confirmDelete(ulasan) }
        )
        binding.rvUlasan.layoutManager = LinearLayoutManager(this)
        binding.rvUlasan.adapter = adapter

        binding.fabAddUlasan.setOnClickListener { openForm() }
    }

    override fun onResume() {
        super.onResume()
        loadUlasan()
    }

    private fun openForm(ulasan: UlasanViral? = null) {
        val intent = Intent(this, UlasanViralFormActivity::class.java)
        intent.putExtra("nama_destinasi", namaDestinasi)
        if (ulasan != null) {
            intent.putExtra("id", ulasan.id)
            intent.putExtra("nama_pengunjung", ulasan.namaPengunjung)
            intent.putExtra("rating", ulasan.rating)
            intent.putExtra("komentar", ulasan.komentar)
        }
        startActivity(intent)
    }

    private fun loadUlasan() {
        lifecycleScope.launch {
            try {
                val daftar = RetrofitClient.ulasanService.getUlasan(
                    RetrofitClient.API_KEY, "eq.$namaDestinasi"
                )
                adapter.updateUlasan(daftar)
                binding.tvEmpty.isVisible = daftar.isEmpty()
            } catch (e: Exception) {
                Toast.makeText(
                    this@UlasanViralActivity,
                    getString(R.string.toast_gagal_muat_ulasan),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun confirmDelete(ulasan: UlasanViral) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_hapus_ulasan_judul))
            .setMessage(
                getString(R.string.dialog_hapus_ulasan_pesan, ulasan.namaPengunjung)
            )
            .setNegativeButton(getString(R.string.btn_batal), null)
            .setPositiveButton(getString(R.string.btn_hapus_viral)) { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.ulasanService.deleteUlasan(
                            RetrofitClient.API_KEY, "eq.${ulasan.id}"
                        )
                        if (response.isSuccessful) loadUlasan()
                        else Toast.makeText(
                            this@UlasanViralActivity,
                            getString(R.string.toast_gagal_kode, response.code()),
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@UlasanViralActivity,
                            getString(R.string.toast_koneksi_gagal),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }.show()
    }
}

