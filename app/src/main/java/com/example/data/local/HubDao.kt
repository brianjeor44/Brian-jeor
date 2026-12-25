package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HubDao {
    @Query("SELECT * FROM unlocked_movies ORDER BY unlockedAt DESC")
    fun observeUnlockedMovies(): Flow<List<UnlockedMovieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnlockedMovie(entity: UnlockedMovieEntity)

    @Query("SELECT * FROM watchlist ORDER BY addedAt DESC")
    fun observeWatchlist(): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWatchlist(entity: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE movieId = :movieId")
    suspend fun removeFromWatchlist(movieId: String)

    @Query("SELECT * FROM payment_transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<PaymentTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(entity: PaymentTransactionEntity)

    @Query("UPDATE payment_transactions SET status = :status, referenceCode = :referenceCode, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTransactionStatus(
        id: String,
        status: String,
        referenceCode: String,
        updatedAt: Long,
    )
}
