package com.example.yusufsy_3tib.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DaerahDto(
    val slug: String = "",
    val nama: String = "",
    val jenis: String? = null,
    @SerializedName("deskripsi_singkat") val deskripsiSingkat: String? = null,
    val sumber: String? = null
)

data class DestinasiDto(
    val slug: String = "",
    val nama: String = "",
    @SerializedName("daerah_slug") val daerahSlug: String = "",
    val kategori: String = "",
    val deskripsi: String? = null,
    val lokasi: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class FotoDto(
    val id: Long = 0,
    val slug: String = "",
    val nomor: Int = 0,
    @SerializedName("url_foto") val urlFoto: String = "",
    @SerializedName("link_sumber") val linkSumber: String? = null,
    val fotografer: String? = null,
    val lisensi: String? = null
)

data class FotoBaru(
    val slug: String,
    val nomor: Int,
    @SerializedName("url_foto") val urlFoto: String,
    @SerializedName("link_sumber") val linkSumber: String,
    val fotografer: String = "",
    val lisensi: String = ""
)

data class FotoUbah(
    @SerializedName("url_foto") val urlFoto: String,
    @SerializedName("link_sumber") val linkSumber: String
)
