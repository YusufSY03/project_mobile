# Rencana Part

Status diperbarui di sini oleh Antigravity setelah sebuah Part lolos pembuktian. Detail kode tiap Part ada di file prompt master.

## Status

| Part | Isi | Butuh dari Aldo | Status |
|---|---|---|---|
| 1 | Merapikan struktur folder, hapus fitur viral, palet warna, aturan string | | Selesai |
| 1b | Menyeragamkan nama layout, class, ID view, konstanta, dialog | | Selesai |
| 2 | Bookmark Wishlist (Room) dan Destinasi Terdekat (GPS) | | Selesai |
| 3 | Fondasi tampilan: font, tema, ikon, bottom nav baru, warna dan animasi dasar | Ikon dan 4 font sudah masuk | Selesai |
| 4 | Splash, Onboarding, Login dan Register, 2 peran (user dan admin) | Tabel `pengguna` dan akun admin | Selesai |
| 5 | Lapisan data: Retrofit, cache Room versi 3, sinkronisasi, pemuat gambar | Data CSV sudah diimpor ke Supabase | Selesai |
| 6 | Beranda dan Daerah dengan 8 daerah dan 30 destinasi (tampilan baru) | | Selesai |
| 7 | Destinasi Terdekat untuk 30 destinasi | | Selesai |
| 8 | Detail (2 foto, Petunjuk Arah), Ulasan, bookmark slug (Room v4), Wishlist, hapus data dummy | | Selesai |
| 9 | Jelajah (cari dan filter), tab ke-5 | | Selesai |
| 10 | Catatan dengan foto (Room v5), Profil (Bantuan, Tentang, Kredit Foto) | | Selesai |
| 11 | Halaman Admin: kelola destinasi | | Selesai |
| 12 | Audit akhir, penyempurnaan, README (peta dalam aplikasi tidak disertakan) | | Selesai |

Part 3 tidak butuh data, jadi bisa jalan walau CSV belum diimpor. Part yang menampilkan data destinasi (6 sampai 11) baru bisa jalan setelah Part 5.

## Protokol setiap Part

1. Antigravity membaca `docs/` dan hanya mengerjakan Part yang sedang berjalan.
2. Setiap Part meninggalkan aplikasi dalam kondisi bisa dibuka.
3. Setelah selesai, Antigravity menjalankan `gradlew assembleDebug`.
4. Antigravity **berhenti** dan menampilkan:
   - ringkasan perubahan,
   - hasil build,
   - langkah pembuktian klik demi klik yang dilakukan Aldo di emulator,
   - kalimat: "Part N selesai. Kalau semua sesuai, commit dan push dulu, lalu ketik **lanjut** untuk Part N+1."
5. Antigravity menunggu kata "lanjut". Aldo yang commit dan push, Antigravity tidak.
6. Jika percakapan terasa panjang atau lambat: buka New Conversation, lalu tulis "Baca `docs/` lalu kerjakan Part N dari file prompt master."
