package com.example.yusufsy_3tib.daerah

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.yusufsy_3tib.data.dummy.dataDaerah
import com.example.yusufsy_3tib.databinding.ActivityDaerahBinding
import com.example.yusufsy_3tib.util.Konstanta

class DaerahActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDaerahBinding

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

        // Ambil nama daerah dengan fallback default
        val namaDaerah = intent.getStringExtra(Konstanta.EXTRA_NAMA_DAERAH) ?: "Daftar Destinasi"

        // Set judul Toolbar dan tombol navigasi kembali
        binding.toolbar.title = namaDaerah
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // Mengambil list destinasi dari dataDaerah (Map) di DestinasiData.kt
        val destinasiDaerah = dataDaerah[namaDaerah] ?: emptyList()

        val adapter = DestinasiAdapter(this, destinasiDaerah)
        binding.lvDestinasi.adapter = adapter
    }
}