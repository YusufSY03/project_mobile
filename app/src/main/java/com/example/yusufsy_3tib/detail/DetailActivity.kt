package com.example.yusufsy_3tib.detail

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import com.google.android.material.snackbar.Snackbar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.local.AppDatabase
import com.example.yusufsy_3tib.data.local.entity.BookmarkEntity
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.ActivityDetailBinding
import com.example.yusufsy_3tib.util.KategoriUtil
import com.example.yusufsy_3tib.util.Konstanta
import com.example.yusufsy_3tib.util.Sesi
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var db: AppDatabase
    private var slug = ""
    private var sudahBookmark = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.title = "Detail Destinasi"
        binding.toolbar.setNavigationOnClickListener { finish() }

        val slugDiterima = intent.getStringExtra(Konstanta.EXTRA_SLUG)
        if (slugDiterima == null) {
            finish()
            return
        }
        slug = slugDiterima
        db = AppDatabase.getInstance(this)

        // Dua tab: Informasi dan Ulasan
        binding.viewPager.adapter = DetailTabsAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = if (position == 0) "Informasi" else "Ulasan"
        }.attach()

        // Tombol Tulis Ulasan hanya tampil di tab Ulasan
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.fabTulisUlasan.visibility = if (position == 1) View.VISIBLE else View.GONE
            }
        })

        binding.btnBookmark.setOnClickListener { ubahBookmark() }

        lifecycleScope.launch {
            val destinasi = WisataRepository(applicationContext).cariDestinasi(slug)
            if (destinasi == null) {
                finish()
                return@launch
            }
            tampilkan(destinasi)
            sudahBookmark = db.bookmarkDao().hitung(Sesi.userId(this@DetailActivity), slug) > 0
            aturIkonBookmark()
        }
    }

    private fun tampilkan(destinasi: Destinasi) {
        binding.tvNamaDestinasi.text = destinasi.nama
        binding.tvDaerah.text = destinasi.namaDaerah
        binding.tvKategori.text = destinasi.kategori
        binding.tvKategori.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(this, KategoriUtil.warnaLatar(destinasi.kategori))
        )
        binding.tvKategori.setTextColor(
            ContextCompat.getColor(this, KategoriUtil.warnaTeks(destinasi.kategori))
        )

        // Bila belum ada foto, tetap tampil satu kotak abu
        val fotoTampil = destinasi.foto.ifEmpty { listOf("") }
        binding.vpFoto.adapter = FotoDetailAdapter(fotoTampil)
        if (fotoTampil.size > 1) {
            binding.dotsFoto.attachTo(binding.vpFoto)
        } else {
            binding.dotsFoto.visibility = View.GONE
        }
    }

    private fun ubahBookmark() {
        lifecycleScope.launch {
            if (sudahBookmark) {
                db.bookmarkDao().hapusBySlug(Sesi.userId(this@DetailActivity), slug)
                Snackbar.make(binding.coordinatorDetail, R.string.snackbar_wishlist_dihapus, Snackbar.LENGTH_LONG)
                    .setAction(R.string.snackbar_batal) {
                        // Batal: masukkan kembali ke wishlist
                        lifecycleScope.launch {
                            db.bookmarkDao().insert(BookmarkEntity(userId = Sesi.userId(this@DetailActivity), slug = slug))
                            sudahBookmark = true
                            aturIkonBookmark()
                        }
                    }
                    .show()
            } else {
                db.bookmarkDao().insert(BookmarkEntity(userId = Sesi.userId(this@DetailActivity), slug = slug))
                Snackbar.make(binding.coordinatorDetail, R.string.snackbar_wishlist_ditambah, Snackbar.LENGTH_SHORT)
                    .show()
            }
            sudahBookmark = !sudahBookmark
            aturIkonBookmark()
        }
    }

    // Tersimpan: ikon terisi berwarna terakota. Belum: ikon garis berwarna abu.
    private fun aturIkonBookmark() {
        binding.imgBookmark.setImageResource(
            if (sudahBookmark) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border
        )
        binding.imgBookmark.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(this, if (sudahBookmark) R.color.terakota else R.color.teks_abu)
        )
    }

    fun tombolTulisUlasan() = binding.fabTulisUlasan

    // Dipanggil UlasanFragment setelah daftar ulasan dimuat
    fun perbaruiBadgeUlasan(jumlah: Int) {
        val tab = binding.tabLayout.getTabAt(1) ?: return
        val badge = tab.orCreateBadge
        badge.isVisible = jumlah > 0
        badge.number = jumlah
    }
}
