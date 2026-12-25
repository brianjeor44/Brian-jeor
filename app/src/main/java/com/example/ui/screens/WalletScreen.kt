package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.Formatters
import com.example.data.MobileMoneyProvider
import com.example.data.MovieCatalog
import com.example.data.PaymentConstants
import com.example.data.PaymentPlan
import com.example.data.TransactionStatus
import com.example.data.local.PaymentTransactionEntity
import com.example.ui.HubUiState
import com.example.ui.components.MerchantNumberBanner
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirtelOnRed
import com.example.ui.theme.AirtelRed
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGoldBright
import com.example.ui.theme.CinemaGoldContainer
import com.example.ui.theme.ConfirmedGreen
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MtnOnYellow
import com.example.ui.theme.MtnYellow
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceOutline
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    uiState: HubUiState,
    onCopyMerchantNumber: () -> Unit,
    onOpenPlanCheckout: (PaymentPlan) -> Unit,
    onDialUssd: (MobileMoneyProvider) -> Unit,
    onResumePending: (PaymentTransactionEntity) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("wallet_screen"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Mobile Money Hub",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "Pay directly to ${PaymentConstants.MERCHANT_PHONE} starting from UGX 1,000",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }
        }

        // Official Merchant Card
        item {
            MerchantNumberBanner(onCopyClick = onCopyMerchantNumber)
        }

        // Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, SurfaceOutline),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Confirmed Total",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                        Text(
                            text = "UGX ${Formatters.formatUgx(uiState.totalConfirmedUgx)}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = ConfirmedGreen,
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, SurfaceOutline),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Pending Prompts",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                        Text(
                            text = "${uiState.pendingCount}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = CinemaGoldBright,
                        )
                    }
                }
            }
        }

        // Quick Dial USSD Shortcuts
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick USSD Dialers",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { onDialUssd(MobileMoneyProvider.MTN) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MtnYellow,
                            contentColor = MtnOnYellow,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("wallet_dial_mtn_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "MTN *165*3#",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                    }
                    Button(
                        onClick = { onDialUssd(MobileMoneyProvider.AIRTEL) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AirtelRed,
                            contentColor = AirtelOnRed,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("wallet_dial_airtel_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Airtel *185*9#",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Plans starting from UGX 1,000
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pay for a Pass or Top-Up",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                MovieCatalog.paymentPlans.forEach { plan ->
                    Surface(
                        onClick = { onOpenPlanCheckout(plan) },
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceCard,
                        border = BorderStroke(
                            1.dp,
                            if (plan.unlocksAll) CinemaGold.copy(alpha = 0.55f) else SurfaceOutline,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wallet_plan_${plan.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddCard,
                                contentDescription = null,
                                tint = CinemaGoldBright,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = plan.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                    )
                                    if (plan.badge != null) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = CinemaGoldContainer,
                                        ) {
                                            Text(
                                                text = plan.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CinemaGoldBright,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = plan.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "UGX ${Formatters.formatUgx(plan.amountUgx)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CinemaGoldBright,
                            )
                        }
                    }
                }
            }
        }

        // Transaction History Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = CinemaGold,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Transaction History (${uiState.transactions.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                )
            }
        }

        if (uiState.transactions.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, SurfaceOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = "No transactions yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                        Text(
                            text = "Select any movie or pass starting from UGX 1,000 to initiate a Mobile Money prompt to 0791008481.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(uiState.transactions, key = { it.id }) { tx ->
                TransactionHistoryCard(
                    tx = tx,
                    onResumeClick = { onResumePending(tx) },
                )
            }
        }
    }
}

@Composable
private fun TransactionHistoryCard(
    tx: PaymentTransactionEntity,
    onResumeClick: () -> Unit,
) {
    val isPending = tx.status == TransactionStatus.PENDING.name
    val dateStr = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(tx.createdAt))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isPending) Modifier.clickable { onResumeClick() } else Modifier)
            .testTag("tx_card_${tx.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, if (isPending) CinemaGold.copy(alpha = 0.5f) else SurfaceOutline),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tx.movieTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                    )
                    Text(
                        text = "${tx.provider} • From ${tx.payerPhone} → ${tx.merchantPhone}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(statusRaw = tx.status)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Ref: ${tx.referenceCode} • $dateStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                )
                Text(
                    text = "UGX ${Formatters.formatUgx(tx.amountUgx)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CinemaGoldBright,
                )
            }
            if (isPending) {
                OutlinedButton(
                    onClick = onResumeClick,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CinemaGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("resume_pending_btn_${tx.id}"),
                ) {
                    Text(
                        text = "Enter Transaction ID & Confirm",
                        color = CinemaGoldBright,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
