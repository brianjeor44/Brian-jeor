package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Formatters
import com.example.data.HubRepository
import com.example.data.MobileMoneyProvider
import com.example.data.Movie
import com.example.data.MovieCatalog
import com.example.data.PaymentConstants
import com.example.data.PaymentPlan
import com.example.data.TransactionStatus
import com.example.data.local.PaymentTransactionEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CheckoutStep {
    data object Closed : CheckoutStep
    data object Form : CheckoutStep
    data class AwaitingConfirmation(
        val transaction: PaymentTransactionEntity,
        val unlocksAll: Boolean,
    ) : CheckoutStep
    data class Verifying(
        val transaction: PaymentTransactionEntity,
    ) : CheckoutStep
    data class Confirmed(
        val transaction: PaymentTransactionEntity,
        val movie: Movie?,
        val unlocksAll: Boolean,
    ) : CheckoutStep
    data class Failed(
        val transaction: PaymentTransactionEntity?,
        val message: String,
    ) : CheckoutStep
}

data class CheckoutUiState(
    val step: CheckoutStep = CheckoutStep.Closed,
    val targetMovie: Movie? = null,
    val selectedProvider: MobileMoneyProvider = MobileMoneyProvider.MTN,
    val selectedPlan: PaymentPlan = MovieCatalog.paymentPlans.first(),
    val customAmountText: String = "",
    val useCustomAmount: Boolean = false,
    val payerPhone: String = "",
    val txReferenceInput: String = "",
    val phoneError: String? = null,
    val amountError: String? = null,
    val txRefError: String? = null,
) {
    val effectiveAmountUgx: Int
        get() = if (useCustomAmount) {
            customAmountText.filter { it.isDigit() }.toIntOrNull() ?: 0
        } else {
            val moviePrice = targetMovie?.priceUgx ?: PaymentConstants.MIN_PAYMENT_UGX
            if (selectedPlan.id == "single_rent") {
                maxOf(moviePrice, selectedPlan.amountUgx)
            } else {
                selectedPlan.amountUgx
            }
        }
}

data class HubUiState(
    val movies: List<Movie> = MovieCatalog.movies,
    val unlockedMovieIds: Set<String> = emptySet(),
    val watchlistIds: Set<String> = emptySet(),
    val transactions: List<PaymentTransactionEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedGenre: String = "All",
    val selectedLanguage: String = "All",
    val myHubTab: Int = 0,
) {
    val filteredMovies: List<Movie>
        get() = movies.filter { movie ->
            val matchesGenre = selectedGenre == "All" || movie.genre.equals(selectedGenre, ignoreCase = true)
            val matchesLanguage = selectedLanguage == "All" || movie.language.equals(selectedLanguage, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                movie.title.contains(q, ignoreCase = true) ||
                movie.vjName.contains(q, ignoreCase = true) ||
                movie.language.contains(q, ignoreCase = true) ||
                movie.genre.contains(q, ignoreCase = true)
            matchesGenre && matchesLanguage && matchesQuery
        }

    val totalConfirmedUgx: Int
        get() = transactions
            .filter { it.status == TransactionStatus.CONFIRMED.name }
            .sumOf { it.amountUgx }

    val pendingCount: Int
        get() = transactions.count { it.status == TransactionStatus.PENDING.name }
}

private data class FilterState(
    val searchQuery: String = "",
    val selectedGenre: String = "All",
    val selectedLanguage: String = "All",
    val myHubTab: Int = 0,
)

class BrianHubViewModel(
    private val repository: HubRepository,
) : ViewModel() {

    private val _filters = MutableStateFlow(FilterState())
    private val _checkout = MutableStateFlow(CheckoutUiState())
    val checkoutState: StateFlow<CheckoutUiState> = _checkout.asStateFlow()

    val uiState: StateFlow<HubUiState> = combine(
        repository.unlockedMovieIds,
        repository.watchlistIds,
        repository.transactions,
        _filters,
    ) { unlocked, watchlist, transactions, filters ->
        HubUiState(
            movies = MovieCatalog.movies,
            unlockedMovieIds = unlocked,
            watchlistIds = watchlist,
            transactions = transactions,
            searchQuery = filters.searchQuery,
            selectedGenre = filters.selectedGenre,
            selectedLanguage = filters.selectedLanguage,
            myHubTab = filters.myHubTab,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HubUiState(),
    )

    fun updateSearchQuery(query: String) {
        _filters.update { it.copy(searchQuery = query) }
    }

    fun selectGenre(genre: String) {
        _filters.update { it.copy(selectedGenre = genre) }
    }

    fun selectLanguage(language: String) {
        _filters.update { it.copy(selectedLanguage = language) }
    }

    fun selectMyHubTab(tabIndex: Int) {
        _filters.update { it.copy(myHubTab = tabIndex) }
    }

    fun toggleWatchlist(movieId: String) {
        val currentlySaved = movieId in uiState.value.watchlistIds
        viewModelScope.launch {
            repository.toggleWatchlist(movieId, currentlySaved)
        }
    }

    fun openCheckoutForMovie(movie: Movie) {
        val defaultPlan = MovieCatalog.paymentPlans.first()
        _checkout.value = CheckoutUiState(
            step = CheckoutStep.Form,
            targetMovie = movie,
            selectedProvider = MobileMoneyProvider.MTN,
            selectedPlan = defaultPlan,
            customAmountText = movie.priceUgx.toString(),
            useCustomAmount = false,
            payerPhone = _checkout.value.payerPhone,
        )
    }

    fun openCheckoutForPass(plan: PaymentPlan = MovieCatalog.paymentPlans[2]) {
        _checkout.value = CheckoutUiState(
            step = CheckoutStep.Form,
            targetMovie = null,
            selectedProvider = MobileMoneyProvider.MTN,
            selectedPlan = plan,
            customAmountText = plan.amountUgx.toString(),
            useCustomAmount = false,
            payerPhone = _checkout.value.payerPhone,
        )
    }

    fun resumePendingTransaction(tx: PaymentTransactionEntity) {
        val movie = tx.movieId?.let { MovieCatalog.findById(it) }
        val unlocksAll = tx.movieId == null || tx.amountUgx >= 5000
        val provider = if (tx.provider.contains("Airtel", ignoreCase = true)) {
            MobileMoneyProvider.AIRTEL
        } else {
            MobileMoneyProvider.MTN
        }
        _checkout.value = CheckoutUiState(
            step = CheckoutStep.AwaitingConfirmation(transaction = tx, unlocksAll = unlocksAll),
            targetMovie = movie,
            selectedProvider = provider,
            payerPhone = tx.payerPhone,
            txReferenceInput = tx.referenceCode,
        )
    }

    fun closeCheckout() {
        _checkout.update { it.copy(step = CheckoutStep.Closed, phoneError = null, amountError = null, txRefError = null) }
    }

    fun selectProvider(provider: MobileMoneyProvider) {
        _checkout.update { it.copy(selectedProvider = provider, phoneError = null) }
    }

    fun selectPlan(plan: PaymentPlan) {
        _checkout.update {
            it.copy(
                selectedPlan = plan,
                useCustomAmount = false,
                amountError = null,
            )
        }
    }

    fun toggleCustomAmount(enabled: Boolean) {
        _checkout.update {
            it.copy(
                useCustomAmount = enabled,
                customAmountText = if (enabled && it.customAmountText.isBlank()) "1000" else it.customAmountText,
                amountError = null,
            )
        }
    }

    fun updateCustomAmount(value: String) {
        val digits = value.filter { it.isDigit() }.take(7)
        _checkout.update {
            it.copy(
                useCustomAmount = true,
                customAmountText = digits,
                amountError = null,
            )
        }
    }

    fun updatePayerPhone(raw: String) {
        val filtered = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(13)
        val suggested = Formatters.suggestProvider(filtered)
        _checkout.update {
            it.copy(
                payerPhone = filtered,
                selectedProvider = suggested ?: it.selectedProvider,
                phoneError = null,
            )
        }
    }

    fun updateTxReference(raw: String) {
        _checkout.update { it.copy(txReferenceInput = raw.take(32), txRefError = null) }
    }

    fun initiatePaymentPrompt() {
        val current = _checkout.value
        val normalizedPhone = Formatters.normalizePhone(current.payerPhone)
        val amount = current.effectiveAmountUgx

        val phoneErr = if (!Formatters.isValidUgandaPhone(normalizedPhone)) {
            "Enter a valid Uganda number (e.g. 0772123456)"
        } else null

        val amountErr = if (amount < PaymentConstants.MIN_PAYMENT_UGX) {
            "Minimum payment is UGX ${Formatters.formatUgx(PaymentConstants.MIN_PAYMENT_UGX)}"
        } else null

        if (phoneErr != null || amountErr != null) {
            _checkout.update { it.copy(phoneError = phoneErr, amountError = amountErr) }
            return
        }

        val unlocksAll = current.targetMovie == null || (!current.useCustomAmount && current.selectedPlan.unlocksAll)
        val planForTx = if (current.useCustomAmount) {
            PaymentPlan(
                id = "custom_ugx",
                title = "Custom Mobile Money Payment",
                subtitle = "Direct payment to ${PaymentConstants.MERCHANT_PHONE}",
                amountUgx = amount,
                unlocksAll = amount >= 5000,
            )
        } else {
            current.selectedPlan
        }

        viewModelScope.launch {
            val tx = repository.createPendingTransaction(
                movie = current.targetMovie,
                plan = planForTx,
                amountUgx = amount,
                provider = current.selectedProvider,
                payerPhone = normalizedPhone,
            )
            _checkout.update {
                it.copy(
                    step = CheckoutStep.AwaitingConfirmation(
                        transaction = tx,
                        unlocksAll = unlocksAll || amount >= 5000,
                    ),
                    txReferenceInput = tx.referenceCode,
                    phoneError = null,
                    amountError = null,
                    txRefError = null,
                )
            }
        }
    }

    fun confirmPaymentPrompt() {
        val current = _checkout.value
        val awaiting = current.step as? CheckoutStep.AwaitingConfirmation ?: return
        val ref = current.txReferenceInput.trim()

        if (ref.length < 4) {
            _checkout.update {
                it.copy(txRefError = "Enter at least 4 characters from your SMS transaction ID")
            }
            return
        }

        _checkout.update { it.copy(step = CheckoutStep.Verifying(awaiting.transaction), txRefError = null) }

        viewModelScope.launch {
            delay(900)
            repository.confirmTransaction(
                transaction = awaiting.transaction,
                userReferenceCode = ref,
                unlockAllMovies = awaiting.unlocksAll,
            )
            val confirmedEntity = awaiting.transaction.copy(
                status = TransactionStatus.CONFIRMED.name,
                referenceCode = ref,
                updatedAt = System.currentTimeMillis(),
            )
            _checkout.update {
                it.copy(
                    step = CheckoutStep.Confirmed(
                        transaction = confirmedEntity,
                        movie = current.targetMovie,
                        unlocksAll = awaiting.unlocksAll,
                    )
                )
            }
        }
    }

    fun cancelActiveTransaction() {
        val current = _checkout.value
        val awaiting = current.step as? CheckoutStep.AwaitingConfirmation ?: return
        viewModelScope.launch {
            repository.updateTransactionState(
                transactionId = awaiting.transaction.id,
                status = TransactionStatus.CANCELLED,
                referenceCode = awaiting.transaction.referenceCode,
            )
            _checkout.update {
                it.copy(
                    step = CheckoutStep.Failed(
                        transaction = awaiting.transaction.copy(status = TransactionStatus.CANCELLED.name),
                        message = "Payment prompt was cancelled before confirmation. No movie was unlocked.",
                    )
                )
            }
        }
    }

    fun retryFromFailure() {
        _checkout.update {
            it.copy(
                step = CheckoutStep.Form,
                phoneError = null,
                amountError = null,
                txRefError = null,
            )
        }
    }

    class Factory(private val repository: HubRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BrianHubViewModel(repository) as T
        }
    }
}
