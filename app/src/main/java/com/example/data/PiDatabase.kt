package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GameRecord::class,
        BlockMastery::class,
        DailyCompletion::class,
        AppPreferences::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PiDatabase : RoomDatabase() {
    abstract fun piDao(): PiDao

    companion object {
        @Volatile
        private var INSTANCE: PiDatabase? = null

        fun getInstance(context: Context): PiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PiDatabase::class.java,
                    "pi_meridian.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
