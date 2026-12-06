package com.example.yusufsy_3tib.data.api

import com.example.yusufsy_3tib.data.model.DestinasiViral
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface DestinasiApiService {

    @Headers("Accept-Profile: mobile")
    @GET("destinasi_viral")
    suspend fun getDestinasi(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<DestinasiViral>

    @Headers("Content-Profile: mobile")
    @POST("destinasi_viral")
    suspend fun addDestinasi(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("destinasi_viral")
    suspend fun editDestinasi(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("destinasi_viral")
    suspend fun deleteDestinasi(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}

