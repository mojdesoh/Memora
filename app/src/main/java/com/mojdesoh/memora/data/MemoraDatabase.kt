package com.mojdesoh.memora.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [WordSet::class, Card::class], version = 1, exportSchema = false)
abstract class MemoraDatabase : RoomDatabase() {

    abstract fun wordSetDao(): WordSetDao
    abstract fun cardDao(): CardDao

    companion object {
        @Volatile
        private var INSTANCE: MemoraDatabase? = null

        fun getInstance(context: Context): MemoraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MemoraDatabase::class.java,
                    "memora.db"
                ).build().also { INSTANCE = it }
            }
    }
}
