package com.example.yusufsy_3tib.util

import java.util.Calendar

object Sapaan {
    // Sapaan sesuai jam di perangkat
    fun waktu(): String {
        val jam = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            jam < 11 -> "Selamat pagi"
            jam < 15 -> "Selamat siang"
            jam < 18 -> "Selamat sore"
            else -> "Selamat malam"
        }
    }
}
