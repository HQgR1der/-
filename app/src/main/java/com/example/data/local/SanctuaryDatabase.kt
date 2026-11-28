package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChakraPracticeSessionEntity::class,
        DownloadedArticleEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class SanctuaryDatabase : RoomDatabase() {
    abstract fun chakraPracticeDao(): ChakraPracticeDao

    companion object {
        @Volatile
        private var INSTANCE: SanctuaryDatabase? = null

        fun getInstance(context: Context): SanctuaryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SanctuaryDatabase::class.java,
                    "sanctuary_database.db",
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
