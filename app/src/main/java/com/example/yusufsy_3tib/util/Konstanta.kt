package com.example.yusufsy_3tib.util

// Kumpulan nama key yang dipakai di banyak file, supaya tidak salah ketik
object Konstanta {
    // SharedPreferences
    const val PREF_USER = "user_pref"          // data sesi login
    const val PREF_APP = "app_pref"            // pengaturan aplikasi
    const val KEY_IS_LOGIN = "is_login"
    const val KEY_USERNAME = "username"
    const val KEY_TUTORIAL_SEEN = "tutorial_seen"

    // Key data yang dikirim lewat Intent
    const val EXTRA_NAMA_DAERAH = "extra_nama_daerah"
    const val EXTRA_NAMA = "extra_nama"
    const val EXTRA_DESKRIPSI = "extra_deskripsi"
    const val EXTRA_GAMBAR = "extra_gambar"
    const val EXTRA_DARI_AWAL = "extra_dari_awal"
}
