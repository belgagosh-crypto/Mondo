package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WorkerEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FazaaDatabase : RoomDatabase() {
    abstract fun workerDao(): WorkerDao

    companion object {
        @Volatile
        private var INSTANCE: FazaaDatabase? = null

        fun getInstance(context: Context): FazaaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FazaaDatabase::class.java,
                    "fazaa_workers.db"
                )
                    .setJournalMode(JournalMode.TRUNCATE)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
