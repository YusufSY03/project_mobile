package com.example.yusufsy_3tib.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    const val BASE_URL = "https://ayzwsmmmymxlalwhdcdw.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_FSOlvJk4azzPUxSTj2Wn5g_fQ0LNDAg"
    private const val SCHEMA = "mobile"

    // Setiap permintaan otomatis membawa apikey dan schema "mobile"
    private val klien: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val asli = chain.request()
                val sifatBaca = asli.method == "GET" || asli.method == "HEAD"
                val permintaan = asli.newBuilder()
                    .header("apikey", API_KEY)
                    .header(if (sifatBaca) "Accept-Profile" else "Content-Profile", SCHEMA)
                    .build()
                chain.proceed(permintaan)
            }
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(klien)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: ApiService by lazy { retrofit.create(ApiService::class.java) }
}
