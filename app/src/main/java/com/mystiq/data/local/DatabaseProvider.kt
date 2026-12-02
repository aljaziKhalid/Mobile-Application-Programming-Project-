package com.mystiq.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: MystiqDatabase? = null

    fun getDatabase(context: Context): MystiqDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                MystiqDatabase::class.java,
                "mystiq_database"
            )
                // The database version changes while the team adds tables;
                // during development, rebuild it instead of crashing.
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
        }
    }
}