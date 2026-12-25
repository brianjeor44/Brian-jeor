package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.HubRepository
import com.example.data.MobileMoneyProvider
import com.example.data.Movie
import com.example.data.PaymentConstants
import com.example.data.local.HubDatabase
import com.example.ui.BrianHubViewModel
import com.example.ui.components.MobileMoneyCheckoutSheet
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.MoviePlayerScreen
import com.example.ui.screens.MyHubScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BrianMovieHubTheme
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGoldContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceDark
import kotlinx.coroutines.launch

private enum class HubDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    BROWSE("Browse", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_browse"),
    MY_HUB("My Hub", Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_my_hub"),
    WALLET("Payments", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val database = HubDatabase.getInstance(applicationContext)
        val repository = HubRepository(database.hubDao())

        setContent {
            BrianMovieHubTheme {
                val hubViewModel: BrianHubViewModel = viewModel(
                    factory = BrianHubViewModel.Factory(repository)
                )
                BrianMovieHubApp(viewModel = hubViewModel)
            }
        }
    }
}

@Composable
private fun BrianMovieHubApp(viewModel: BrianHubViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val checkoutState by viewModel.checkoutState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentTab by remember { mutableStateOf(HubDestination.HOME) }
    var selectedMovieDetail by remember { mutableStateOf<Movie?>(null) }
    var playingMovie by remember { mutableStateOf<Movie?>(null) }

    val copyMerchantNumber: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText(
            "Brian Movie Hub Mobile Money",
            PaymentConstants.MERCHANT_PHONE,
        )
        clipboard?.setPrimaryClip(clip)
        scope.launch {
            snackbarHostState.showSnackbar("Copied ${PaymentConstants.MERCHANT_PHONE} (Brian Movie Hub)")
        }
    }

    val dialUssd: (MobileMoneyProvider) -> Unit = { provider ->
        val encodedUssd = provider.ussdCode.replace("#", Uri.encode("#"))
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$encodedUssd"))
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        if (!launched) {
            scope.launch {
                snackbarHostState.showSnackbar("Dial ${provider.ussdCode} and send to ${PaymentConstants.MERCHANT_PHONE}")
            }
        }
    }

    val handlePayOrPlay: (Movie) -> Unit = { movie ->
        if (movie.id in uiState.unlockedMovieIds) {
            playingMovie = movie
        } else {
            viewModel.openCheckoutForMovie(movie)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            playingMovie != null -> {
                val active = playingMovie!!
                MoviePlayerScreen(
                    movie = active,
                    onBack = { playingMovie = null },
                )
            }

            selectedMovieDetail != null -> {
                val movie = selectedMovieDetail!!
                MovieDetailScreen(
                    movie = movie,
                    isUnlocked = movie.id in uiState.unlockedMovieIds,
                    isSaved = movie.id in uiState.watchlistIds,
                    onBack = { selectedMovieDetail = null },
                    onToggleWatchlist = { viewModel.toggleWatchlist(movie.id) },
                    onPayClick = { viewModel.openCheckoutForMovie(movie) },
                    onWatchClick = { playingMovie = movie },
                    onCopyMerchantNumber = copyMerchantNumber,
                )
            }

            else -> {
                Scaffold(
                    containerColor = ObsidianBg,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.statusBars,
                    bottomBar = {
                        NavigationBar(
                            containerColor = SurfaceDark,
                            contentColor = InkPrimary,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            HubDestination.entries.forEach { destination ->
                                val selected = currentTab == destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = destination },
                                    icon = {
                                        val icon = if (selected) destination.selectedIcon else destination.unselectedIcon
                                        if (destination == HubDestination.WALLET && uiState.pendingCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = CinemaGold, contentColor = ObsidianBg) {
                                                        Text("${uiState.pendingCount}")
                                                    }
                                                }
                                            ) {
                                                Icon(icon, contentDescription = destination.label)
                                            }
                                        } else {
                                            Icon(icon, contentDescription = destination.label)
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = destination.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CinemaGold,
                                        selectedTextColor = CinemaGold,
                                        indicatorColor = CinemaGoldContainer,
                                        unselectedIconColor = InkMuted,
                                        unselectedTextColor = InkMuted,
                                    ),
                                    modifier = Modifier.testTag(destination.testTag),
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    when (currentTab) {
                        HubDestination.HOME -> HomeScreen(
                            uiState = uiState,
                            onMovieClick = { selectedMovieDetail = it },
                            onPayOrPlayMovie = handlePayOrPlay,
                            onToggleWatchlist = { viewModel.toggleWatchlist(it.id) },
                            onCopyMerchantNumber = copyMerchantNumber,
                            onOpenPassCheckout = { viewModel.openCheckoutForPass() },
                            onSeeAllClick = { currentTab = HubDestination.BROWSE },
                            contentPadding = innerPadding,
                        )

                        HubDestination.BROWSE -> BrowseScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearchQuery,
                            onSelectGenre = viewModel::selectGenre,
                            onSelectLanguage = viewModel::selectLanguage,
                            onMovieClick = { selectedMovieDetail = it },
                            onPayOrPlayMovie = handlePayOrPlay,
                            contentPadding = innerPadding,
                        )

                        HubDestination.MY_HUB -> MyHubScreen(
                            uiState = uiState,
                            onSelectTab = viewModel::selectMyHubTab,
                            onMovieClick = { selectedMovieDetail = it },
                            onPayOrPlayMovie = handlePayOrPlay,
                            onBrowseClick = { currentTab = HubDestination.BROWSE },
                            contentPadding = innerPadding,
                        )

                        HubDestination.WALLET -> WalletScreen(
                            uiState = uiState,
                            onCopyMerchantNumber = copyMerchantNumber,
                            onOpenPlanCheckout = { plan -> viewModel.openCheckoutForPass(plan) },
                            onDialUssd = dialUssd,
                            onResumePending = { tx -> viewModel.resumePendingTransaction(tx) },
                            contentPadding = innerPadding,
                        )
                    }
                }
            }
        }

        // Global Mobile Money Checkout Sheet available from Home, Browse, Detail & Payments
        MobileMoneyCheckoutSheet(
            state = checkoutState,
            onDismiss = viewModel::closeCheckout,
            onSelectProvider = viewModel::selectProvider,
            onSelectPlan = viewModel::selectPlan,
            onToggleCustomAmount = viewModel::toggleCustomAmount,
            onCustomAmountChange = viewModel::updateCustomAmount,
            onPayerPhoneChange = viewModel::updatePayerPhone,
            onTxReferenceChange = viewModel::updateTxReference,
            onInitiatePrompt = viewModel::initiatePaymentPrompt,
            onConfirmPayment = viewModel::confirmPaymentPrompt,
            onCancelTransaction = viewModel::cancelActiveTransaction,
            onRetry = viewModel::retryFromFailure,
            onCopyMerchantNumber = copyMerchantNumber,
            onDialUssd = dialUssd,
            onWatchUnlockedMovie = { movie ->
                viewModel.closeCheckout()
                playingMovie = movie
            },
        )
    }
}
