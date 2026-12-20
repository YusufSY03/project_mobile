package com.example.yusufsy_3tib.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.yusufsy_3tib.data.local.dao.BookmarkDao
import com.example.yusufsy_3tib.data.local.dao.CatatanDao
import com.example.yusufsy_3tib.data.local.dao.WisataDao
import com.example.yusufsy_3tib.data.local.entity.BookmarkEntity
import com.example.yusufsy_3tib.data.local.entity.CatatanEntity
import com.example.yusufsy_3tib.data.local.entity.DaerahEntity
import com.example.yusufsy_3tib.data.local.entity.DestinasiEntity
import com.example.yusufsy_3tib.data.local.entity.FotoEntity
import java.io.File

@Database(
    entities = [
        CatatanEntity::class,
        BookmarkEntity::class,
        DaerahEntity::class,
        DestinasiEntity::class,
        FotoEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun catatanDao(): CatatanDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun wisataDao(): WisataDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migrasi 1 ke 2: tambah tabel bookmark tanpa menghapus catatan yang sudah ada
        private val MIGRASI_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bookmark_destinasi` " +
                        "(`namaDestinasi` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`namaDestinasi`))"
                )
            }
        }

        // Migrasi 2 ke 3: tambah tabel cache data wisata dari Supabase
        private val MIGRASI_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `cache_daerah` " +
                        "(`slug` TEXT NOT NULL, `nama` TEXT NOT NULL, `jenis` TEXT NOT NULL, " +
                        "`deskripsiSingkat` TEXT NOT NULL, `sumber` TEXT NOT NULL, " +
                        "PRIMARY KEY(`slug`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `cache_destinasi` " +
                        "(`slug` TEXT NOT NULL, `nama` TEXT NOT NULL, `daerahSlug` TEXT NOT NULL, " +
                        "`kategori` TEXT NOT NULL, `deskripsi` TEXT NOT NULL, `lokasi` TEXT NOT NULL, " +
                        "`latitude` REAL NOT NULL, `longitude` REAL NOT NULL, PRIMARY KEY(`slug`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `cache_foto` " +
                        "(`id` INTEGER NOT NULL, `slug` TEXT NOT NULL, `nomor` INTEGER NOT NULL, " +
                        "`urlFoto` TEXT NOT NULL, `linkSumber` TEXT NOT NULL, " +
                        "`fotografer` TEXT NOT NULL, `lisensi` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        // Migrasi 3 ke 4: bookmark berkunci slug. Bookmark lama (kunci nama) ikut dipindahkan.
        private val MIGRASI_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bookmark_baru` " +
                        "(`slug` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`slug`))"
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO `bookmark_baru` (`slug`, `createdAt`) " +
                        "SELECT CASE `namaDestinasi` " +
                        "WHEN 'Jam Gadang' THEN 'jam_gadang' " +
                        "WHEN 'Ngarai Sianok' THEN 'ngarai_sianok' " +
                        "WHEN 'Lobang Jepang' THEN 'lobang_jepang' " +
                        "WHEN 'Lembah Harau' THEN 'lembah_harau' " +
                        "WHEN 'Kelok 9' THEN 'kelok_9' " +
                        "WHEN 'Kawasan Wisata Mandeh' THEN 'puncak_mandeh' " +
                        "WHEN 'Istano Basa Pagaruyuang' THEN 'istano_basa_pagaruyuang' END, " +
                        "`createdAt` FROM `bookmark_destinasi` " +
                        "WHERE `namaDestinasi` IN ('Jam Gadang', 'Ngarai Sianok', 'Lobang Jepang', " +
                        "'Lembah Harau', 'Kelok 9', 'Kawasan Wisata Mandeh', 'Istano Basa Pagaruyuang')"
                )
                db.execSQL("DROP TABLE `bookmark_destinasi`")
                db.execSQL("ALTER TABLE `bookmark_baru` RENAME TO `bookmark_destinasi`")
            }
        }

        // Migrasi 4 ke 5: catatan boleh punya foto (lokasi file di penyimpanan aplikasi)
        private val MIGRASI_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `catatan_perjalanan` ADD COLUMN `fotoPath` TEXT")
            }
        }

        // Migrasi 5 ke 6: wishlist dan catatan jadi per-pengguna (kolom userId).
        // Data lama sengaja DIBUANG (tidak dipindah ke akun mana pun): tabel bookmark dibuat ulang
        // dengan kunci (userId, slug), dan semua catatan lama dihapus beserta file fotonya.
        private val MIGRASI_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1) Tabel bookmark baru berkunci gabungan
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bookmark_baru` " +
                        "(`userId` INTEGER NOT NULL, `slug` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`userId`, `slug`))"
                )
                // 2) Buang tabel lama, 3) ganti nama tabel baru
                db.execSQL("DROP TABLE `bookmark_destinasi`")
                db.execSQL("ALTER TABLE `bookmark_baru` RENAME TO `bookmark_destinasi`")
                // 4) Hapus file foto catatan lama supaya tidak jadi sampah, lalu kosongkan catatan
                db.query("SELECT `fotoPath` FROM `catatan_perjalanan` WHERE `fotoPath` IS NOT NULL").use { c ->
                    while (c.moveToNext()) {
                        try {
                            File(c.getString(0)).delete()
                        } catch (e: Exception) {
                            // Diabaikan: file yang gagal dihapus tidak menghentikan migrasi
                        }
                    }
                }
                db.execSQL("DELETE FROM `catatan_perjalanan`")
                // 5) Kolom pemilik catatan
                db.execSQL("ALTER TABLE `catatan_perjalanan` ADD COLUMN `userId` INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jelajah_ranah_db"
                ).addMigrations(MIGRASI_1_2, MIGRASI_2_3, MIGRASI_3_4, MIGRASI_4_5, MIGRASI_5_6).build().also { INSTANCE = it }
            }
    }
}
