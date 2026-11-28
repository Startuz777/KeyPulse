package com.ridmark.keypulse.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ApiKeyEntity::class],
    version = 2,
    exportSchema = false
)
abstract class KeyPulseDatabase : RoomDatabase() {

    abstract fun apiKeyDao(): ApiKeyDao

    companion object {
        @Volatile
        private var INSTANCE: KeyPulseDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE api_keys ADD COLUMN http_code INTEGER")
                db.execSQL("ALTER TABLE api_keys ADD COLUMN balance_usd REAL")
            }
        }

        fun getInstance(context: Context): KeyPulseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context,
                    KeyPulseDatabase::class.java,
                    "keypulse-db"
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}