package com.example.yusufsy_3tib.data.api

import com.example.yusufsy_3tib.data.model.UlasanViral
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface UlasanApiService {

    @Headers("Accept-Profile: mobile")
    @GET("ulasan_viral")
    suspend fun getUlasan(
        @Header("apikey") apiKey: String,
        @Query("nama_destinasi") destinasiFilter: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<UlasanViral>

    @Headers("Content-Profile: mobile")
    @POST("ulasan_viral")
    suspend fun addUlasan(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("ulasan_viral")
    suspend fun editUlasan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("ulasan_viral")
    suspend fun deleteUlasan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}

