package com.mystiq.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    @Volatile
    private var INSTANCE: MystiqDatabase? = null

    private val MIGRATION_3_4 = object : Migration(3, 4) {

        override fun migrate(db: SupportSQLiteDatabase) {

            db.execSQL(
                "ALTER TABLE outfits ADD COLUMN status TEXT NOT NULL DEFAULT 'SAVED'"
            )
        }
    }

    private val MIGRATION_4_5 = object : Migration(4, 5) {

        override fun migrate(db: SupportSQLiteDatabase) {

            db.execSQL(
                """
                ALTER TABLE outfits
                ADD COLUMN userId INTEGER
                REFERENCES users(userId)
                ON DELETE CASCADE
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_outfits_userId
                ON outfits(userId)
                """.trimIndent()
            )
        }
    }

    fun getDatabase(context: Context): MystiqDatabase {

        return INSTANCE ?: synchronized(this) {

            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                MystiqDatabase::class.java,
                "mystiq_database"
            )
                .addMigrations(
                    MIGRATION_3_4,
                    MIGRATION_4_5
                )
                .build()
                .also { INSTANCE = it }
        }
    }
}