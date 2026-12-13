package com.example.yusufsy_3tib.detail

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.dummy.dataUlasanDestinasi
import com.example.yusufsy_3tib.data.dummy.ulasanDefault
import com.example.yusufsy_3tib.data.local.AppDatabase
import com.example.yusufsy_3tib.data.local.entity.BookmarkEntity
import com.example.yusufsy_3tib.databinding.ActivityDetailBinding
import com.example.yusufsy_3tib.util.Konstanta
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Mengatur agar Toolbar mentok ke atas dan tidak terpotong
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        // Setup Toolbar dan fungsi tombol Back secara langsung
        binding.toolbar.title = "Detail Destinasi"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // Menangkap data dari Intent
        val nama = intent.getStringExtra(Konstanta.EXTRA_NAMA) ?: "Destinasi Wisata"
        val imageResId = intent.getIntExtra(Konstanta.EXTRA_GAMBAR, 0)

        // Memasang nama dan gambar ke komponen UI atas
        binding.tvNamaDestinasi.text = nama
        if (imageResId != 0) {
            binding.imgDestinasi.setImageResource(imageResId)
        }

        // Tombol bookmark di Toolbar (disimpan ke Room berdasarkan nama destinasi)
        binding.toolbar.inflateMenu(R.menu.menu_detail)
        val itemBookmark = binding.toolbar.menu.findItem(R.id.action_bookmark)
        val db = AppDatabase.getInstance(this)
        var sudahBookmark = false

        fun aturIkonBookmark() {
            itemBookmark.setIcon(
                if (sudahBookmark) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border
            )
        }

        lifecycleScope.launch {
            sudahBookmark = db.bookmarkDao().hitung(nama) > 0
            aturIkonBookmark()
        }

        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_bookmark) {
                lifecycleScope.launch {
                    if (sudahBookmark) {
                        db.bookmarkDao().hapusByNama(nama)
                        Toast.makeText(this@DetailActivity, "Dihapus dari Wishlist", Toast.LENGTH_SHORT).show()
                    } else {
                        db.bookmarkDao().insert(BookmarkEntity(namaDestinasi = nama))
                        Toast.makeText(this@DetailActivity, "Ditambahkan ke Wishlist", Toast.LENGTH_SHORT).show()
                    }
                    sudahBookmark = !sudahBookmark
                    aturIkonBookmark()
                }
                true
            } else {
                false
            }
        }

        // Menghitung jumlah ulasan untuk ditampilkan di Badge Tab Ulasan
        val jumlahUlasan = (dataUlasanDestinasi[nama] ?: ulasanDefault).size

        // 1. Inisialisasi adapter Tab (Pertemuan 10)
        val tabsAdapter = DetailTabsAdapter(this)

        // 2. Pasang adapter ke ViewPager2
        binding.viewPager.adapter = tabsAdapter

        // 3. Hubungkan TabLayout dan ViewPager2 dengan TabLayoutMediator
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Informasi"
                }
                1 -> {
                    tab.text = "Ulasan"
                    // Menambahkan badge angka sesuai jumlah ulasan (Tahap 2.1 Modul)
                    val badge = tab.getOrCreateBadge()
                    badge.isVisible = true
                    badge.number = jumlahUlasan
                }
            }
        }.attach()
    }
}