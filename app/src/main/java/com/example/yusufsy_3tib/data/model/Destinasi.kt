package com.example.yusufsy_3tib.data.model

// Destinasi dari Supabase (disimpan di cache Room, foto dimuat dari link)
data class Destinasi(
    val slug: String,
    val nama: String,
    val daerahSlug: String,
    val namaDaerah: String,
    val kategori: String,
    val deskripsi: String,
    val lokasi: String,
    val latitude: Double,
    val longitude: Double,
    val foto: List<String>
) {
    val fotoUtama: String? get() = foto.firstOrNull()
}
