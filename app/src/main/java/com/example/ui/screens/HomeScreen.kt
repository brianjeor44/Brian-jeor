package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Formatters
import com.example.data.Movie
import com.example.data.PaymentConstants
import com.example.ui.HubUiState
import com.example.ui.components.CinemaArtworkImage
import com.example.ui.components.MerchantNumberBanner
import com.example.ui.components.MoviePosterCard
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGoldBright
import com.example.ui.theme.CinemaGoldContainer
import com.example.ui.theme.ConfirmedGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceOutline

@Composable
fun HomeScreen(
    uiState: HubUiState,
    onMovieClick: (Movie) -> Unit,
    onPayOrPlayMovie: (Movie) -> Unit,
    onToggleWatchlist: (Movie) -> Unit,
    onCopyMerchantNumber: () -> Unit,
    onOpenPassCheckout: () -> Unit,
    onSeeAllClick: () -> Unit,
    contentPadding: PaddingValues,
) {
    val featured = uiState.movies.firstOrNull { it.isFeatured } ?: uiState.movies.first()
    val isFeaturedUnlocked = featured.id in uiState.unlockedMovieIds
    val trending = uiState.movies.filter { it.isTrending }
    val budgetPicks = uiState.movies.filter { it.priceUgx == PaymentConstants.MIN_PAYMENT_UGX }
    val actionAndThriller = uiState.movies.filter { it.genre == "Action" || it.genre == "Thriller" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Brand Header + Hero Banner
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CinemaGold,
                            ) {
                                Text(
                                    text = "BMH",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ObsidianBg,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                )
                            }
                            Text(
                                text = "Brian Movie Hub",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                            )
                        }
                        Text(
                            text = "Uganda Translated Movies • From UGX 1,000",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                    }
                    Surface(
                        onClick = onOpenPassCheckout,
                        shape = RoundedCornerShape(50.dp),
                        color = CinemaGoldContainer,
                        border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("header_vip_pass_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = CinemaGoldBright,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Passes",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CinemaGoldBright,
                            )
                        }
                    }
                }

                // Cinematic Hero Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .aspectRatio(16f / 11f),
                ) {
                    CinemaArtworkImage(
                        drawableRes = featured.bannerRes,
                        contentDescription = "${featured.title} banner",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianBg.copy(alpha = 0.25f),
                                        ObsidianBg.copy(alpha = 0.2f),
                                        ObsidianBg.copy(alpha = 0.88f),
                                        ObsidianBg.copy(alpha = 0.98f),
                                    )
                                )
                            )
                    )
                    // Top chips
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CinemaCrimson,
                        ) {
                            Text(
                                text = "FEATURED",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ObsidianBg.copy(alpha = 0.8f),
                        ) {
                            Text(
                                text = "FROM UGX 1,000",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaGoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    // Bottom title & actions
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    tint = CinemaGoldBright,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${featured.vjName} • ${featured.language}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkPrimary,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = CinemaGold,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${featured.rating}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkPrimary,
                                )
                            }
                        }
                        Text(
                            text = featured.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = featured.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onPayOrPlayMovie(featured) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isFeaturedUnlocked) ConfirmedGreen else CinemaGold,
                                    contentColor = ObsidianBg,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("hero_primary_cta"),
                            ) {
                                Icon(
                                    imageVector = if (isFeaturedUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFeaturedUnlocked) {
                                        "Watch Now"
                                    } else {
                                        "Pay UGX ${Formatters.formatUgx(featured.priceUgx)}"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                )
                            }
                            OutlinedButton(
                                onClick = { onMovieClick(featured) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, SurfaceOutline),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .testTag("hero_details_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = InkPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Details",
                                    color = InkPrimary,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Merchant Mobile Money Number Banner (0791008481)
        item {
            MerchantNumberBanner(
                onCopyClick = onCopyMerchantNumber,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Trending Rail
        item {
            MovieRailSection(
                title = "Trending Translated",
                subtitle = "Top VJ picks across Uganda",
                movies = trending,
                unlockedIds = uiState.unlockedMovieIds,
                watchlistIds = uiState.watchlistIds,
                onSeeAll = onSeeAllClick,
                onMovieClick = onMovieClick,
                onToggleSave = onToggleWatchlist,
            )
        }

        // Quick Picks UGX 1,000
        item {
            MovieRailSection(
                title = "Quick Picks • UGX 1,000",
                subtitle = "Instant Mobile Money unlock to 0791008481",
                movies = budgetPicks,
                unlockedIds = uiState.unlockedMovieIds,
                watchlistIds = uiState.watchlistIds,
                onSeeAll = onSeeAllClick,
                onMovieClick = onMovieClick,
                onToggleSave = onToggleWatchlist,
            )
        }

        // Action & Thriller Rail
        item {
            MovieRailSection(
                title = "Action & Suspense",
                subtitle = "Luganda, Lusoga & Runyankole",
                movies = actionAndThriller,
                unlockedIds = uiState.unlockedMovieIds,
                watchlistIds = uiState.watchlistIds,
                onSeeAll = onSeeAllClick,
                onMovieClick = onMovieClick,
                onToggleSave = onToggleWatchlist,
            )
        }
    }
}

@Composable
private fun MovieRailSection(
    title: String,
    subtitle: String,
    movies: List<Movie>,
    unlockedIds: Set<String>,
    watchlistIds: Set<String>,
    onSeeAll: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onToggleSave: (Movie) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }
            TextButton(onClick = onSeeAll) {
                Text(
                    text = "See All",
                    color = CinemaGoldBright,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(movies, key = { it.id }) { movie ->
                MoviePosterCard(
                    movie = movie,
                    isUnlocked = movie.id in unlockedIds,
                    isSaved = movie.id in watchlistIds,
                    onMovieClick = onMovieClick,
                    onToggleSave = onToggleSave,
                )
            }
        }
    }
}
