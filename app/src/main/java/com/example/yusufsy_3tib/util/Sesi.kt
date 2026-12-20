package com.example.yusufsy_3tib.util

import android.content.Context
import com.example.yusufsy_3tib.data.remote.dto.PenggunaDto

// Mengelola data pengguna yang sedang login (disimpan di SharedPreferences "user_pref")
object Sesi {
    private fun pref(context: Context) =
        context.getSharedPreferences(Konstanta.PREF_USER, Context.MODE_PRIVATE)

    fun simpan(context: Context, pengguna: PenggunaDto) {
        val nama = pengguna.namaTampilan?.takeIf { it.isNotBlank() } ?: pengguna.username
        pref(context).edit()
            .putBoolean(Konstanta.KEY_IS_LOGIN, true)
            .putLong(Konstanta.KEY_USER_ID, pengguna.id)
            .putString(Konstanta.KEY_USERNAME, pengguna.username)
            .putString(Konstanta.KEY_NAMA_TAMPILAN, nama)
            .putString(Konstanta.KEY_ROLE, pengguna.role)
            .apply()
    }

    fun userId(context: Context): Long = pref(context).getLong(Konstanta.KEY_USER_ID, 0L)

    fun username(context: Context): String =
        pref(context).getString(Konstanta.KEY_USERNAME, "") ?: ""

    fun namaTampilan(context: Context): String =
        pref(context).getString(Konstanta.KEY_NAMA_TAMPILAN, null)
            ?: username(context).ifEmpty { "Pengguna" }

    fun role(context: Context): String =
        pref(context).getString(Konstanta.KEY_ROLE, "user") ?: "user"

    fun isAdmin(context: Context): Boolean = role(context) == "admin"

    // Hanya nama yang berubah; role, username, dan user_id tetap
    fun perbaruiNama(context: Context, nama: String) {
        pref(context).edit().putString(Konstanta.KEY_NAMA_TAMPILAN, nama).apply()
    }

    fun keluar(context: Context) {
        pref(context).edit().clear().apply()
    }
}
