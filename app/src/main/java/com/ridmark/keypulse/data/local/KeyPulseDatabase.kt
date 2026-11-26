package com.ridmark.keypulse.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ridmark.keypulse.data.local.ApiKeyDao

/**
 * KeyPulse Room database.
 *
 * Version: 1 (increment when @Entity changes).
 * Schema export enabled via KSP in build.gradle.kts:
 *   ksp { arg("room.schemaLocation", "$projectDir/schemas") }
 * Fallback migrations are allowed during early active development:
 *   fallbackToDestructiveMigration() / fallbackToDestructiveMigrationOnDowngrade()
 * Never call allowMainThreadQueries().
 */
@Database(
    entities = [ApiKeyEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KeyPulseDatabase : RoomDatabase() {

    abstract fun apiKeyDao(): ApiKeyDao

    /** Singleton instance via getInstance() */
    companion object {
        @Volatile
        private var INSTANCE: KeyPulseDatabase? = null

        fun getInstance(context: java.io.File): KeyPulseDatabase {
            // Prefer File-based path when testing/storage paths available
            return INSTANCE ?: synchronized(this) {
                INSTANCE?.let { it }
                        ?: Room.databaseBuilder(
                        context,
                        KeyPulseDatabase::class.java,
                        "keypulse-db"
                ).fallbackToDestructiveMigration()
                        .build()
            }
        }

        /** Fallback: keep for tests / alternate contexts */
        fun getInstance(application: android.content.Context): KeyPulseDatabase {
            return getInstance(application.filesDir)
        }
    }
}