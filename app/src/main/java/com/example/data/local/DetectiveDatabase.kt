package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CaseSaveEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DetectiveDatabase : RoomDatabase() {
    abstract fun caseSaveDao(): CaseSaveDao

    companion object {
        @Volatile
        private var INSTANCE: DetectiveDatabase? = null

        fun getInstance(context: Context): DetectiveDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DetectiveDatabase::class.java,
                    "noir_casebook.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
