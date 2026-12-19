package com.example.yusufsy_3tib.profil

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.ActivityKreditFotoBinding
import kotlinx.coroutines.launch

class KreditFotoActivity : AppCompatActivity() {
    private lateinit var binding: ActivityKreditFotoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKreditFotoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.rvKredit.layoutManager = LinearLayoutManager(this)

        val repo = WisataRepository(applicationContext)
        lifecycleScope.launch {
            val namaDaerah = repo.semuaDaerahMentah().associate { it.slug to it.nama }
            val namaDestinasi = repo.daftarDestinasi().associate { it.slug to it.nama }

            val daftar = repo.semuaFoto().map { foto ->
                KreditFoto(
                    judul = namaDestinasi[foto.slug] ?: namaDaerah[foto.slug] ?: foto.slug,
                    keterangan = if (foto.nomor == 0) "Sampul" else getString(R.string.kredit_foto_ke, foto.nomor),
                    fotografer = foto.fotografer,
                    lisensi = foto.lisensi,
                    link = foto.linkSumber
                )
            }.sortedWith(compareBy({ it.judul }, { it.keterangan }))

            binding.rvKredit.adapter = KreditFotoAdapter(daftar)
        }
    }
}
