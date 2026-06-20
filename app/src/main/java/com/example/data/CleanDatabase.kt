package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ReportEntity::class, ConfigEntity::class], version = 2, exportSchema = false)
abstract class CleanDatabase : RoomDatabase() {
    abstract fun cleanDao(): CleanDao

    companion object {
        @Volatile
        private var INSTANCE: CleanDatabase? = null

        fun getDatabase(context: Context): CleanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CleanDatabase::class.java,
                    "clean_optimizer_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
