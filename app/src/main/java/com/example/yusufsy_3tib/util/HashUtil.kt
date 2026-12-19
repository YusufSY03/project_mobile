package com.example.yusufsy_3tib.util

import java.security.MessageDigest

object HashUtil {
    // Mengubah teks menjadi hash SHA-256 (heksadesimal huruf kecil)
    fun sha256(teks: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(teks.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
