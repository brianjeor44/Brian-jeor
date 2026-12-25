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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.Movie
import com.example.data.MovieCatalog
import com.example.ui.HubUiState
import com.example.ui.components.MovieListRowCard
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGoldContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceOutline

@Composable
fun BrowseScreen(
    uiState: HubUiState,
    onSearchChange: (String) -> Unit,
    onSelectGenre: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onPayOrPlayMovie: (Movie) -> Unit,
    contentPadding: PaddingValues,
) {
    val filtered = uiState.filteredMovies

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("browse_screen"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
            start = 16.dp,
            end = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Browse Translated Catalog",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "Filter by Luganda, Runyankole, Lusoga, Ateso & VJ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }
        }

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = "Search movies, VJs, languages…",
                        color = InkMuted,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = CinemaGold,
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = InkSecondary,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedBorderColor = CinemaGold,
                    unfocusedBorderColor = SurfaceOutline,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                    cursorColor = CinemaGold,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("browse_search_input"),
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MovieCatalog.allLanguages) { lang ->
                        val selected = uiState.selectedLanguage == lang
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CinemaGold,
                                selectedLabelColor = ObsidianBg,
                                containerColor = SurfaceElevated,
                                labelColor = InkSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SurfaceOutline,
                                selectedBorderColor = CinemaGold,
                            ),
                            modifier = Modifier.testTag("lang_chip_$lang"),
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MovieCatalog.allGenres) { genre ->
                        val selected = uiState.selectedGenre == genre
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGenre(genre) },
                            label = { Text(genre) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CinemaGoldContainer,
                                selectedLabelColor = CinemaGold,
                                containerColor = SurfaceElevated,
                                labelColor = InkSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SurfaceOutline,
                                selectedBorderColor = CinemaGold,
                            ),
                            modifier = Modifier.testTag("genre_chip_$genre"),
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MovieFilter,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = "No matching movies found",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                    Text(
                        text = "Try another VJ name, genre, or translated language.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "${filtered.size} translated titles available",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted,
                )
            }
            items(filtered, key = { it.id }) { movie ->
                MovieListRowCard(
                    movie = movie,
                    isUnlocked = movie.id in uiState.unlockedMovieIds,
                    onClick = onMovieClick,
                    onPayOrPlay = onPayOrPlayMovie,
                )
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
