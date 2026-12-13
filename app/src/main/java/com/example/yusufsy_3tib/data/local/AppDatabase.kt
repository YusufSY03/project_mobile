package com.example.yusufsy_3tib.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.yusufsy_3tib.data.local.dao.BookmarkDao
import com.example.yusufsy_3tib.data.local.dao.CatatanDao
import com.example.yusufsy_3tib.data.local.entity.BookmarkEntity
import com.example.yusufsy_3tib.data.local.entity.CatatanEntity

@Database(
    entities = [CatatanEntity::class, BookmarkEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun catatanDao(): CatatanDao
    abstract fun bookmarkDao(): BookmarkDao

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

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jelajah_ranah_db"
                ).addMigrations(MIGRASI_1_2).build().also { INSTANCE = it }
            }
    }
}
