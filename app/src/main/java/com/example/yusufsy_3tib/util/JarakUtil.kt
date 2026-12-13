package com.example.yusufsy_3tib.util

import android.location.Location
import java.util.Locale

object JarakUtil {
    // Jarak garis lurus (meter) antara dua titik koordinat
    fun hitungMeter(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val hasil = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, hasil)
        return hasil[0]
    }

    fun formatJarak(meter: Float): String {
        val lokal = Locale.forLanguageTag("id-ID")
        return when {
            meter < 1000f -> "${meter.toInt()} m"
            meter < 100000f -> String.format(lokal, "%,.1f km", meter / 1000f)
            else -> String.format(lokal, "%,.0f km", meter / 1000f)
        }
    }
}
