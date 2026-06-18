package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Hymn::class], version = 2, exportSchema = false)
abstract class HymnDatabase : RoomDatabase() {
    abstract fun hymnDao(): HymnDao

    companion object {
        @Volatile
        private var INSTANCE: HymnDatabase? = null

        fun getDatabase(context: Context): HymnDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HymnDatabase::class.java,
                    "hymn_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
