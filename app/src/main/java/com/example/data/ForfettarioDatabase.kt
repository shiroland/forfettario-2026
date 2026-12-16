package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SavedRecordEntity::class], version = 1, exportSchema = false)
abstract class ForfettarioDatabase : RoomDatabase() {
    abstract fun savedRecordDao(): SavedRecordDao

    companion object {
        @Volatile
        private var INSTANCE: ForfettarioDatabase? = null

        fun getInstance(context: Context): ForfettarioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ForfettarioDatabase::class.java,
                    "forfettario_2026_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
