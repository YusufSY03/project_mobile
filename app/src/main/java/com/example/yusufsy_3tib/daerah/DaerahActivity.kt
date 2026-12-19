package com.example.yusufsy_3tib.daerah

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.ActivityDaerahBinding
import com.example.yusufsy_3tib.util.Konstanta
import com.example.yusufsy_3tib.util.Navigasi
import com.example.yusufsy_3tib.util.muatGambar
import kotlinx.coroutines.launch

class DaerahActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDaerahBinding
    private lateinit var adapter: DestinasiCardAdapter
    private var semuaDestinasi: List<Destinasi> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDaerahBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        val slugDaerah = intent.getStringExtra(Konstanta.EXTRA_SLUG_DAERAH)
        if (slugDaerah == null) {
            finish()
            return
        }

        adapter = DestinasiCardAdapter(emptyList()) { Navigasi.bukaDetail(this, it) }
        binding.rvDestinasi.layoutManager = LinearLayoutManager(this)
        binding.rvDestinasi.adapter = adapter
        binding.chipGroupKategori.setOnCheckedStateChangeListener { _, _ -> tampilkanDaftar() }

        val repo = WisataRepository(applicationContext)
        lifecycleScope.launch {
            val daerah = repo.cariDaerah(slugDaerah)
            if (daerah == null) {
                finish()
                return@launch
            }
            binding.toolbar.title = daerah.nama
            binding.imgSampul.muatGambar(daerah.sampul)
            binding.tvDeskripsiDaerah.text = daerah.deskripsiSingkat
            semuaDestinasi = repo.destinasiPerDaerah(slugDaerah)
            tampilkanDaftar()
        }
    }

    private fun tampilkanDaftar() {
        val kategori = when (binding.chipGroupKategori.checkedChipId) {
            R.id.chipAlam -> "Alam"
            R.id.chipSejarah -> "Sejarah"
            R.id.chipBudaya -> "Budaya"
            else -> null
        }
        val hasil = if (kategori == null) semuaDestinasi else semuaDestinasi.filter { it.kategori == kategori }
        adapter.perbarui(hasil)
        binding.tvKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }
}
