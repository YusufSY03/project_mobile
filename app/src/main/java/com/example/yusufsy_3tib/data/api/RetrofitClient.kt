package com.example.yusufsy_3tib.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val BASE_URL = "https://ayzwsmmmymxlalwhdcdw.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_FSOlvJk4azzPUxSTj2Wn5g_fQ0LNDAg"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Tabel 1: destinasi_viral
    val service: DestinasiApiService by lazy {
        retrofit.create(DestinasiApiService::class.java)
    }

    // Tabel 2: ulasan_viral
    val ulasanService: UlasanApiService by lazy {
        retrofit.create(UlasanApiService::class.java)
    }
}

