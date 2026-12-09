package com.example.yusufsy_3tib.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val BASE_URL = "https://ayzwsmmmymxlalwhdcdw.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_FSOlvJk4azzPUxSTj2Wn5g_fQ0LNDAg"

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
