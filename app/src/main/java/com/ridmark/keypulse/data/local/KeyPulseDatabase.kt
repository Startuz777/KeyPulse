package com.ridmark.keypulse.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ApiKeyEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KeyPulseDatabase : RoomDatabase() {

    abstract fun apiKeyDao(): ApiKeyDao

    companion object {
        @Volatile
        private var INSTANCE: KeyPulseDatabase? = null

        fun getInstance(context: Context): KeyPulseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context,
                    KeyPulseDatabase::class.java,
                    "keypulse-db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}