package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UnlockedMovieEntity::class,
        WatchlistEntity::class,
        PaymentTransactionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HubDatabase : RoomDatabase() {
    abstract fun hubDao(): HubDao

    companion object {
        @Volatile
        private var INSTANCE: HubDatabase? = null

        fun getInstance(context: Context): HubDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HubDatabase::class.java,
                    "brian_movie_hub.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
