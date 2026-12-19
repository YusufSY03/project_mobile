package com.example.yusufsy_3tib.util

import com.example.yusufsy_3tib.R

// Warna lencana per kategori: Alam hijau, Sejarah terakota, Budaya emas
object KategoriUtil {
    fun warnaLatar(kategori: String): Int = when (kategori) {
        "Alam" -> R.color.hijau_muda
        "Sejarah" -> R.color.terakota_muda
        "Budaya" -> R.color.emas_muda
        else -> R.color.abu_garis
    }

    fun warnaTeks(kategori: String): Int = when (kategori) {
        "Alam" -> R.color.hijau_gelap
        "Sejarah" -> R.color.terakota
        else -> R.color.teks_gelap
    }
}
