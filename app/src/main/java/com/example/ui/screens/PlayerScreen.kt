package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Movie
import com.example.ui.components.CinemaArtworkImage
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ConfirmedGreen
import com.example.ui.theme.ConfirmedGreenContainer
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceOutline
import kotlinx.coroutines.delay

@Composable
fun MoviePlayerScreen(
    movie: Movie,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.12f) }
    var showAudioNote by remember { mutableStateOf(true) }

    LaunchedEffect(isPlaying) {
        while (isPlaying && progress < 1f) {
            delay(400)
            progress = (progress + 0.004f).coerceAtMost(1f)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .testTag("movie_player_screen"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("player_back_btn"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Close player",
                    tint = InkPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "${movie.vjName} • ${movie.language} Translation",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ConfirmedGreenContainer,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = ConfirmedGreen,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "PAID",
                        style = MaterialTheme.typography.labelSmall,
                        color = ConfirmedGreen,
                    )
                }
            }
        }

        // Cinema Player Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black),
        ) {
            CinemaArtworkImage(
                drawableRes = movie.bannerRes,
                contentDescription = "${movie.title} stream frame",
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.45f),
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.8f),
                            )
                        )
                    )
            )
            IconButton(
                onClick = { isPlaying = !isPlaying },
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag("player_play_pause_btn"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = CinemaGold,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = ObsidianBg,
                        modifier = Modifier
                            .padding(14.dp)
                            .size(32.dp),
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = CinemaGold,
                    trackColor = SurfaceOutline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val elapsedMin = (movie.durationMinutes * progress).toInt()
                    Text(
                        text = "${elapsedMin}m / ${movie.durationMinutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary,
                    )
                    Text(
                        text = if (isPlaying) "PLAYING • ${movie.quality}" else "PAUSED",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaGold,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (showAudioNote) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Subtitles,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "Preview playback stage: connect your hosted HLS/MP4 stream URLs to stream full ${movie.language} video translated by ${movie.vjName}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Unlocked Access Active",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
            )
            Text(
                text = movie.synopsis,
                style = MaterialTheme.typography.bodyLarge,
                color = InkSecondary,
            )
        }
    }
}
