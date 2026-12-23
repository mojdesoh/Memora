package com.mojdesoh.memora.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [WordSet::class, Card::class], version = 2, exportSchema = false)
abstract class MemoraDatabase : RoomDatabase() {

    abstract fun wordSetDao(): WordSetDao
    abstract fun cardDao(): CardDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cards ADD COLUMN note TEXT")
            }
        }

        @Volatile
        private var INSTANCE: MemoraDatabase? = null

        fun getInstance(context: Context): MemoraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MemoraDatabase::class.java,
                    "memora.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}
