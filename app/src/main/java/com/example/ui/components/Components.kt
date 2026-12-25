package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.Formatters
import com.example.data.Movie
import com.example.data.PaymentConstants
import com.example.data.TransactionStatus
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGoldBright
import com.example.ui.theme.CinemaGoldContainer
import com.example.ui.theme.ConfirmedGreen
import com.example.ui.theme.ConfirmedGreenContainer
import com.example.ui.theme.FailedRed
import com.example.ui.theme.FailedRedContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberContainer
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceOutline

@Composable
fun CinemaArtworkImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun MoviePosterCard(
    movie: Movie,
    isUnlocked: Boolean,
    isSaved: Boolean,
    onMovieClick: (Movie) -> Unit,
    onToggleSave: (Movie) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = Color(movie.accentHue)
    Surface(
        modifier = modifier
            .width(156.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onMovieClick(movie) }
            .testTag("movie_card_${movie.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, SurfaceOutline.copy(alpha = 0.65f)),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f),
            ) {
                CinemaArtworkImage(
                    drawableRes = movie.posterRes,
                    contentDescription = "${movie.title} poster",
                    modifier = Modifier.fillMaxSize(),
                )
                // Subtle genre tint + bottom scrim for crisp badge legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    accentColor.copy(alpha = 0.14f),
                                    ObsidianBg.copy(alpha = 0.92f),
                                )
                            )
                        )
                )
                // Top-left VJ badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianBg.copy(alpha = 0.78f),
                ) {
                    Text(
                        text = movie.vjName,
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaGoldBright,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    )
                }
                // Top-right bookmark button with 48.dp touch target
                IconButton(
                    onClick = { onToggleSave(movie) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("bookmark_btn_${movie.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(ObsidianBg.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove from watchlist" else "Save to watchlist",
                            tint = if (isSaved) CinemaGold else InkPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                // Bottom price / unlocked badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isUnlocked) ConfirmedGreenContainer else CinemaGoldContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isUnlocked) ConfirmedGreen.copy(alpha = 0.55f) else CinemaGold.copy(alpha = 0.55f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isUnlocked) ConfirmedGreen else CinemaGoldBright,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = if (isUnlocked) "UNLOCKED" else "UGX ${Formatters.formatUgx(movie.priceUgx)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUnlocked) ConfirmedGreen else CinemaGoldBright,
                            maxLines = 1,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = movie.language,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "${movie.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary,
                    )
                }
            }
        }
    }
}

@Composable
fun MovieListRowCard(
    movie: Movie,
    isUnlocked: Boolean,
    onClick: (Movie) -> Unit,
    onPayOrPlay: (Movie) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick(movie) }
            .testTag("movie_row_${movie.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, SurfaceOutline.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(74.dp)
                    .height(98.dp)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                CinemaArtworkImage(
                    drawableRes = movie.posterRes,
                    contentDescription = "${movie.title} poster",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${movie.vjName} • ${movie.language} • ${movie.genre}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${movie.rating}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary,
                        )
                    }
                    Text(
                        text = "${movie.durationMinutes} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted,
                    )
                    Text(
                        text = movie.quality,
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaGoldBright,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Surface(
                    onClick = { onPayOrPlay(movie) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isUnlocked) ConfirmedGreenContainer else CinemaGold,
                    modifier = Modifier.testTag("row_action_${movie.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isUnlocked) ConfirmedGreen else ObsidianBg,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (isUnlocked) "Watch Now" else "UGX ${Formatters.formatUgx(movie.priceUgx)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isUnlocked) ConfirmedGreen else ObsidianBg,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MerchantNumberBanner(
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            CinemaGoldContainer.copy(alpha = 0.55f),
                            SurfaceCard,
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MOBILE MONEY MERCHANT • FROM UGX 1,000",
                    style = MaterialTheme.typography.labelSmall,
                    color = CinemaGoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = PaymentConstants.MERCHANT_PHONE,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "${PaymentConstants.MERCHANT_NAME} • MTN MoMo & Airtel Money",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onCopyClick,
                modifier = Modifier.testTag("copy_merchant_number_btn"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = CinemaGold,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy 0791008481",
                        tint = ObsidianBg,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(statusRaw: String, modifier: Modifier = Modifier) {
    val status = runCatching { TransactionStatus.valueOf(statusRaw) }.getOrDefault(TransactionStatus.PENDING)
    val (bg, fg) = when (status) {
        TransactionStatus.CONFIRMED -> ConfirmedGreenContainer to ConfirmedGreen
        TransactionStatus.PENDING -> PendingAmberContainer to PendingAmber
        TransactionStatus.FAILED, TransactionStatus.CANCELLED -> FailedRedContainer to FailedRed
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.5f)),
    ) {
        Text(
            text = status.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}
