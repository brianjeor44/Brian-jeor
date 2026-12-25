package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.Movie
import com.example.ui.HubUiState
import com.example.ui.components.MovieListRowCard
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyHubScreen(
    uiState: HubUiState,
    onSelectTab: (Int) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onPayOrPlayMovie: (Movie) -> Unit,
    onBrowseClick: () -> Unit,
    contentPadding: PaddingValues,
) {
    val unlockedMovies = uiState.movies.filter { it.id in uiState.unlockedMovieIds }
    val savedMovies = uiState.movies.filter { it.id in uiState.watchlistIds }
    val activeList = if (uiState.myHubTab == 0) unlockedMovies else savedMovies

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(top = contentPadding.calculateTopPadding())
            .testTag("my_hub_screen"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "My Hub",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
            )
            Text(
                text = "${unlockedMovies.size} unlocked • ${savedMovies.size} saved to watchlist",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
            )
        }

        PrimaryTabRow(
            selectedTabIndex = uiState.myHubTab,
            containerColor = SurfaceDark,
            contentColor = CinemaGold,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(uiState.myHubTab, matchContentSize = false),
                    color = CinemaGold,
                )
            },
        ) {
            Tab(
                selected = uiState.myHubTab == 0,
                onClick = { onSelectTab(0) },
                text = {
                    Text(
                        text = "Unlocked (${unlockedMovies.size})",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                selectedContentColor = CinemaGold,
                unselectedContentColor = InkSecondary,
                modifier = Modifier.testTag("tab_unlocked"),
            )
            Tab(
                selected = uiState.myHubTab == 1,
                onClick = { onSelectTab(1) },
                text = {
                    Text(
                        text = "Watchlist (${savedMovies.size})",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                selectedContentColor = CinemaGold,
                unselectedContentColor = InkSecondary,
                modifier = Modifier.testTag("tab_watchlist"),
            )
        }

        if (activeList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = contentPadding.calculateBottomPadding()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = if (uiState.myHubTab == 0) Icons.Rounded.VideoLibrary else Icons.Rounded.BookmarkBorder,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(56.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (uiState.myHubTab == 0) "No unlocked movies yet" else "Your watchlist is empty",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (uiState.myHubTab == 0) {
                        "Unlock any translated movie starting from UGX 1,000 via Mobile Money to 0791008481."
                    } else {
                        "Bookmark translated movies while browsing to watch them later."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onBrowseClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaGold,
                        contentColor = ObsidianBg,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("my_hub_browse_cta"),
                ) {
                    Text(
                        text = "Browse Movies",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(activeList, key = { it.id }) { movie ->
                    MovieListRowCard(
                        movie = movie,
                        isUnlocked = movie.id in uiState.unlockedMovieIds,
                        onClick = onMovieClick,
                        onPayOrPlay = onPayOrPlayMovie,
                    )
                }
            }
        }
    }
}
