package com.example.yusufsy_3tib.util

import java.text.SimpleDateFormat
import java.util.Locale

object TanggalUtil {
    // Mengubah "2026-12-06T14:57:49..." menjadi "6 Des 2026"
    fun formatIso(iso: String?): String {
        if (iso.isNullOrBlank() || iso.length < 10) return ""
        return try {
            val asli = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso.substring(0, 10))
                ?: return ""
            SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID")).format(asli)
        } catch (e: Exception) {
            iso.substring(0, 10)
        }
    }
}
