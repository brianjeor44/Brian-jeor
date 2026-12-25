package com.example.data

import com.example.data.local.HubDao
import com.example.data.local.PaymentTransactionEntity
import com.example.data.local.UnlockedMovieEntity
import com.example.data.local.WatchlistEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class HubRepository(private val hubDao: HubDao) {
    val unlockedMovieIds: Flow<Set<String>> = hubDao.observeUnlockedMovies()
        .map { list -> list.map { it.movieId }.toSet() }

    val watchlistIds: Flow<Set<String>> = hubDao.observeWatchlist()
        .map { list -> list.map { it.movieId }.toSet() }

    val transactions: Flow<List<PaymentTransactionEntity>> = hubDao.observeTransactions()

    suspend fun toggleWatchlist(movieId: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            hubDao.removeFromWatchlist(movieId)
        } else {
            hubDao.addToWatchlist(
                WatchlistEntity(
                    movieId = movieId,
                    addedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun createPendingTransaction(
        movie: Movie?,
        plan: PaymentPlan,
        amountUgx: Int,
        provider: MobileMoneyProvider,
        payerPhone: String,
    ): PaymentTransactionEntity {
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val shortCode = "BMH-${(now % 1000000).toString().padStart(6, '0')}"
        val entity = PaymentTransactionEntity(
            id = id,
            movieId = movie?.id,
            movieTitle = movie?.title ?: plan.title,
            provider = provider.displayName,
            payerPhone = Formatters.normalizePhone(payerPhone),
            merchantPhone = PaymentConstants.MERCHANT_PHONE,
            amountUgx = amountUgx,
            planLabel = plan.title,
            referenceCode = shortCode,
            status = TransactionStatus.PENDING.name,
            createdAt = now,
            updatedAt = now,
        )
        hubDao.upsertTransaction(entity)
        return entity
    }

    suspend fun confirmTransaction(
        transaction: PaymentTransactionEntity,
        userReferenceCode: String,
        unlockAllMovies: Boolean,
    ) {
        val now = System.currentTimeMillis()
        val finalRef = userReferenceCode.trim().ifEmpty { transaction.referenceCode }
        hubDao.updateTransactionStatus(
            id = transaction.id,
            status = TransactionStatus.CONFIRMED.name,
            referenceCode = finalRef,
            updatedAt = now,
        )
        if (unlockAllMovies) {
            MovieCatalog.movies.forEach { movie ->
                hubDao.insertUnlockedMovie(
                    UnlockedMovieEntity(
                        movieId = movie.id,
                        unlockedAt = now,
                        planName = transaction.planLabel,
                        amountUgx = transaction.amountUgx,
                        transactionRef = finalRef,
                    )
                )
            }
        } else if (transaction.movieId != null) {
            hubDao.insertUnlockedMovie(
                UnlockedMovieEntity(
                    movieId = transaction.movieId,
                    unlockedAt = now,
                    planName = transaction.planLabel,
                    amountUgx = transaction.amountUgx,
                    transactionRef = finalRef,
                )
            )
        }
    }

    suspend fun updateTransactionState(
        transactionId: String,
        status: TransactionStatus,
        referenceCode: String,
    ) {
        hubDao.updateTransactionStatus(
            id = transactionId,
            status = status.name,
            referenceCode = referenceCode,
            updatedAt = System.currentTimeMillis(),
        )
    }
}
