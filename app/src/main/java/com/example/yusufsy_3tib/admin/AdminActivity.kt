package com.example.yusufsy_3tib.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.data.repo.AdminRepository
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.ActivityAdminBinding
import com.example.yusufsy_3tib.util.Konstanta
import com.example.yusufsy_3tib.util.Sesi
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class AdminActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminBinding
    private lateinit var wisata: WisataRepository
    private val admin = AdminRepository()
    private lateinit var adapter: AdminAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Penjaga: hanya peran admin yang boleh masuk
        if (!Sesi.isAdmin(this)) {
            Toast.makeText(this, R.string.admin_bukan_admin, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }
        binding.toolbar.setNavigationOnClickListener { finish() }

        wisata = WisataRepository(applicationContext)
        adapter = AdminAdapter(onUbah = { bukaForm(it.slug) }, onHapus = { konfirmasiHapus(it) })
        binding.rvAdmin.layoutManager = LinearLayoutManager(this)
        binding.rvAdmin.adapter = adapter

        binding.fabTambah.setOnClickListener { bukaForm(null) }
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) muat()
    }

    private fun muat() {
        lifecycleScope.launch {
            val daftar = wisata.daftarDestinasi()
            adapter.perbarui(daftar)
            binding.tvKosong.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun bukaForm(slug: String?) {
        val intent = Intent(this, AdminFormActivity::class.java)
        if (slug != null) intent.putExtra(Konstanta.EXTRA_SLUG, slug)
        startActivity(intent)
    }

    private fun konfirmasiHapus(destinasi: Destinasi) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus ${destinasi.nama}")
            .setMessage(R.string.admin_hapus_pesan)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    if (admin.hapusDestinasi(destinasi.slug)) {
                        wisata.sinkron()
                        muat()
                    } else {
                        Toast.makeText(this@AdminActivity, R.string.admin_simpan_gagal, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
