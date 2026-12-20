package com.example.yusufsy_3tib.data.remote

import com.example.yusufsy_3tib.data.remote.dto.DaerahDto
import com.example.yusufsy_3tib.data.remote.dto.DestinasiDto
import com.example.yusufsy_3tib.data.remote.dto.FotoDto
import com.example.yusufsy_3tib.data.remote.dto.FotoBaru
import com.example.yusufsy_3tib.data.remote.dto.FotoUbah
import com.example.yusufsy_3tib.data.remote.dto.PenggunaBaru
import com.example.yusufsy_3tib.data.remote.dto.PenggunaDto
import com.example.yusufsy_3tib.data.remote.dto.PenggunaUbah
import com.example.yusufsy_3tib.data.remote.dto.UlasanBaru
import com.example.yusufsy_3tib.data.remote.dto.UlasanDto
import com.example.yusufsy_3tib.data.remote.dto.UlasanUbahNama
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

// Daftar endpoint Supabase (PostgREST). Part berikutnya menambahkan endpoint di sini.
interface ApiService {

    // ---- Pengguna (Part 4) ----
    @GET("pengguna")
    suspend fun cariPengguna(
        @Query("username") filter: String,
        @Query("select") kolom: String = "id,username,password_hash,nama_tampilan,role",
        @Query("limit") batas: Int = 1
    ): Response<List<PenggunaDto>>

    @Headers("Prefer: return=representation")
    @POST("pengguna")
    suspend fun daftarPengguna(@Body body: PenggunaBaru): Response<List<PenggunaDto>>

    @PATCH("pengguna")
    suspend fun ubahPengguna(@Query("id") filter: String, @Body body: PenggunaUbah): Response<Unit>

    // ---- Data wisata (Part 5) ----
    @GET("daerah")
    suspend fun ambilDaerah(
        @Query("select") kolom: String = "*",
        @Query("order") urut: String = "nama.asc"
    ): Response<List<DaerahDto>>

    @GET("destinasi")
    suspend fun ambilDestinasi(
        @Query("select") kolom: String = "*",
        @Query("order") urut: String = "nama.asc"
    ): Response<List<DestinasiDto>>

    @GET("foto")
    suspend fun ambilFoto(
        @Query("select") kolom: String = "*",
        @Query("order") urut: String = "slug.asc,nomor.asc"
    ): Response<List<FotoDto>>

    // ---- Ulasan (Part 8) ----
    @GET("ulasan")
    suspend fun ambilUlasan(
        @Query("destinasi_slug") filter: String,
        @Query("select") kolom: String = "*",
        @Query("order") urut: String = "created_at.desc"
    ): Response<List<UlasanDto>>

    @POST("ulasan")
    suspend fun kirimUlasan(@Body body: UlasanBaru): Response<Unit>

    @DELETE("ulasan")
    suspend fun hapusUlasan(@Query("id") filter: String): Response<Unit>

    @PATCH("ulasan")
    suspend fun ubahNamaUlasan(@Query("pengguna_id") filter: String, @Body body: UlasanUbahNama): Response<Unit>

    // ---- Admin (Part 11) ----
    @POST("destinasi")
    suspend fun tambahDestinasi(@Body body: DestinasiDto): Response<Unit>

    @PATCH("destinasi")
    suspend fun ubahDestinasi(@Query("slug") filter: String, @Body body: DestinasiDto): Response<Unit>

    @DELETE("destinasi")
    suspend fun hapusDestinasi(@Query("slug") filter: String): Response<Unit>

    @POST("foto")
    suspend fun tambahFoto(@Body body: FotoBaru): Response<Unit>

    @PATCH("foto")
    suspend fun ubahFoto(
        @Query("slug") filterSlug: String,
        @Query("nomor") filterNomor: String,
        @Body body: FotoUbah
    ): Response<Unit>

    @DELETE("foto")
    suspend fun hapusFotoDestinasi(@Query("slug") filter: String): Response<Unit>

    @DELETE("ulasan")
    suspend fun hapusUlasanDestinasi(@Query("destinasi_slug") filter: String): Response<Unit>
}
