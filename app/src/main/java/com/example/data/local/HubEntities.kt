package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "unlocked_movies")
data class UnlockedMovieEntity(
    @PrimaryKey val movieId: String,
    val unlockedAt: Long,
    val planName: String,
    val amountUgx: Int,
    val transactionRef: String,
)

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val movieId: String,
    val addedAt: Long,
)

@Entity(tableName = "payment_transactions")
data class PaymentTransactionEntity(
    @PrimaryKey val id: String,
    val movieId: String?,
    val movieTitle: String,
    val provider: String,
    val payerPhone: String,
    val merchantPhone: String,
    val amountUgx: Int,
    val planLabel: String,
    val referenceCode: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
)
