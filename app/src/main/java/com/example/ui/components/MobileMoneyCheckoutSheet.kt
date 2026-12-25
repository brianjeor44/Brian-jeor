package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.Formatters
import com.example.data.MobileMoneyProvider
import com.example.data.Movie
import com.example.data.MovieCatalog
import com.example.data.PaymentConstants
import com.example.data.PaymentPlan
import com.example.ui.CheckoutStep
import com.example.ui.CheckoutUiState
import com.example.ui.theme.AirtelOnRed
import com.example.ui.theme.AirtelRed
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
import com.example.ui.theme.MtnOnYellow
import com.example.ui.theme.MtnYellow
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberContainer
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceOutline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileMoneyCheckoutSheet(
    state: CheckoutUiState,
    onDismiss: () -> Unit,
    onSelectProvider: (MobileMoneyProvider) -> Unit,
    onSelectPlan: (PaymentPlan) -> Unit,
    onToggleCustomAmount: (Boolean) -> Unit,
    onCustomAmountChange: (String) -> Unit,
    onPayerPhoneChange: (String) -> Unit,
    onTxReferenceChange: (String) -> Unit,
    onInitiatePrompt: () -> Unit,
    onConfirmPayment: () -> Unit,
    onCancelTransaction: () -> Unit,
    onRetry: () -> Unit,
    onCopyMerchantNumber: () -> Unit,
    onDialUssd: (MobileMoneyProvider) -> Unit,
    onWatchUnlockedMovie: (Movie) -> Unit,
) {
    if (state.step is CheckoutStep.Closed) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = InkPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .testTag("momo_checkout_sheet"),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (state.step) {
                            is CheckoutStep.Form -> "Mobile Money Checkout"
                            is CheckoutStep.AwaitingConfirmation -> "Confirm Payment Prompt"
                            is CheckoutStep.Verifying -> "Verifying Payment"
                            is CheckoutStep.Confirmed -> "Payment Confirmed"
                            is CheckoutStep.Failed -> "Payment Incomplete"
                            CheckoutStep.Closed -> ""
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                    )
                    Text(
                        text = state.targetMovie?.title ?: state.selectedPlan.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaGoldBright,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("momo_close_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close checkout",
                        tint = InkSecondary,
                    )
                }
            }

            when (val step = state.step) {
                is CheckoutStep.Form -> {
                    CheckoutFormContent(
                        state = state,
                        onSelectProvider = onSelectProvider,
                        onSelectPlan = onSelectPlan,
                        onToggleCustomAmount = onToggleCustomAmount,
                        onCustomAmountChange = onCustomAmountChange,
                        onPayerPhoneChange = onPayerPhoneChange,
                        onCopyMerchantNumber = onCopyMerchantNumber,
                        onInitiatePrompt = onInitiatePrompt,
                    )
                }

                is CheckoutStep.AwaitingConfirmation -> {
                    AwaitingConfirmationContent(
                        state = state,
                        step = step,
                        onTxReferenceChange = onTxReferenceChange,
                        onCopyMerchantNumber = onCopyMerchantNumber,
                        onDialUssd = { onDialUssd(state.selectedProvider) },
                        onConfirmPayment = onConfirmPayment,
                        onCancelTransaction = onCancelTransaction,
                    )
                }

                is CheckoutStep.Verifying -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        CircularProgressIndicator(
                            color = CinemaGold,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = "Confirming ${step.transaction.provider} transaction…",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                        Text(
                            text = "UGX ${Formatters.formatUgx(step.transaction.amountUgx)} to ${PaymentConstants.MERCHANT_PHONE}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    }
                }

                is CheckoutStep.Confirmed -> {
                    ConfirmedReceiptContent(
                        step = step,
                        onDone = onDismiss,
                        onWatchMovie = { step.movie?.let(onWatchUnlockedMovie) },
                    )
                }

                is CheckoutStep.Failed -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(FailedRedContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = FailedRed,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                        Text(
                            text = step.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, SurfaceOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Text("Close", color = InkPrimary)
                            }
                            Button(
                                onClick = onRetry,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CinemaGold,
                                    contentColor = ObsidianBg,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("momo_retry_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Try Again", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                CheckoutStep.Closed -> Unit
            }
        }
    }
}

@Composable
private fun CheckoutFormContent(
    state: CheckoutUiState,
    onSelectProvider: (MobileMoneyProvider) -> Unit,
    onSelectPlan: (PaymentPlan) -> Unit,
    onToggleCustomAmount: (Boolean) -> Unit,
    onCustomAmountChange: (String) -> Unit,
    onPayerPhoneChange: (String) -> Unit,
    onCopyMerchantNumber: () -> Unit,
    onInitiatePrompt: () -> Unit,
) {
    // Merchant recipient card
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SEND PAYMENT TO",
                    style = MaterialTheme.typography.labelSmall,
                    color = CinemaGoldBright,
                )
                Text(
                    text = "${PaymentConstants.MERCHANT_PHONE} • ${PaymentConstants.MERCHANT_NAME}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                )
            }
            IconButton(
                onClick = onCopyMerchantNumber,
                modifier = Modifier.testTag("momo_form_copy_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy 0791008481",
                    tint = CinemaGoldBright,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }

    // Network Selector (MTN MoMo & Airtel Money)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Mobile Money Network",
            style = MaterialTheme.typography.labelLarge,
            color = InkPrimary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MobileMoneyProvider.entries.forEach { provider ->
                val selected = state.selectedProvider == provider
                val activeBg = if (provider == MobileMoneyProvider.MTN) MtnYellow else AirtelRed
                val activeFg = if (provider == MobileMoneyProvider.MTN) MtnOnYellow else AirtelOnRed
                Surface(
                    onClick = { onSelectProvider(provider) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) activeBg else SurfaceElevated,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) activeBg else SurfaceOutline,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("provider_${provider.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = provider.displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) activeFg else InkPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }

    // Plan Options starting at UGX 1,000
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Select Amount (From UGX 1,000)",
                style = MaterialTheme.typography.labelLarge,
                color = InkPrimary,
            )
            TextButton(onClick = { onToggleCustomAmount(!state.useCustomAmount) }) {
                Text(
                    text = if (state.useCustomAmount) "Use Presets" else "Custom Amount",
                    color = CinemaGoldBright,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        if (state.useCustomAmount) {
            OutlinedTextField(
                value = state.customAmountText,
                onValueChange = onCustomAmountChange,
                label = { Text("Amount in UGX (min 1,000)") },
                prefix = { Text("UGX ", color = CinemaGoldBright) },
                isError = state.amountError != null,
                supportingText = state.amountError?.let { { Text(it, color = FailedRed) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CinemaGold,
                    unfocusedBorderColor = SurfaceOutline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("momo_custom_amount_input"),
            )
        } else {
            val movieBasePrice = state.targetMovie?.priceUgx ?: PaymentConstants.MIN_PAYMENT_UGX
            val plans = MovieCatalog.paymentPlans
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                plans.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { plan ->
                            val selected = !state.useCustomAmount && state.selectedPlan.id == plan.id
                            val displayedAmount = if (plan.id == "single_rent" && state.targetMovie != null) {
                                maxOf(movieBasePrice, plan.amountUgx)
                            } else {
                                plan.amountUgx
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectPlan(plan) }
                                    .testTag("momo_plan_${plan.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) CinemaGoldContainer else SurfaceElevated,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) CinemaGold else SurfaceOutline,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = "UGX ${Formatters.formatUgx(displayedAmount)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) CinemaGoldBright else InkPrimary,
                                    )
                                    Text(
                                        text = plan.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkSecondary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Payer Phone Number Input
    OutlinedTextField(
        value = state.payerPhone,
        onValueChange = onPayerPhoneChange,
        label = { Text("Your Mobile Money Number") },
        placeholder = { Text("0772123456 or 0752123456", color = InkMuted) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.PhoneAndroid,
                contentDescription = null,
                tint = CinemaGold,
            )
        },
        isError = state.phoneError != null,
        supportingText = {
            if (state.phoneError != null) {
                Text(state.phoneError, color = FailedRed)
            } else {
                Text(
                    "MTN (077/078/076) or Airtel (075/070/074)",
                    color = InkMuted,
                )
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CinemaGold,
            unfocusedBorderColor = SurfaceOutline,
            focusedContainerColor = SurfaceElevated,
            unfocusedContainerColor = SurfaceElevated,
            focusedTextColor = InkPrimary,
            unfocusedTextColor = InkPrimary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("momo_payer_phone_input"),
    )

    // Primary CTA
    Button(
        onClick = onInitiatePrompt,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CinemaGold,
            contentColor = ObsidianBg,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("momo_initiate_prompt_btn"),
    ) {
        Text(
            text = "Initiate Prompt • UGX ${Formatters.formatUgx(state.effectiveAmountUgx)}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun AwaitingConfirmationContent(
    state: CheckoutUiState,
    step: CheckoutStep.AwaitingConfirmation,
    onTxReferenceChange: (String) -> Unit,
    onCopyMerchantNumber: () -> Unit,
    onDialUssd: () -> Unit,
    onConfirmPayment: () -> Unit,
    onCancelTransaction: () -> Unit,
) {
    val tx = step.transaction

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PendingAmberContainer,
        border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.HourglassTop,
                    contentDescription = null,
                    tint = PendingAmber,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "PROMPT PENDING CONFIRMATION",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PendingAmber,
                )
            }
            Text(
                text = "Send UGX ${Formatters.formatUgx(tx.amountUgx)} from ${tx.payerPhone} to Brian Movie Hub (${tx.merchantPhone}) via ${tx.provider}.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary,
            )
        }
    }

    // Quick Real Actions: Copy 0791008481 & Launch USSD Dialer
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onCopyMerchantNumber,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CinemaGold),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("momo_confirm_copy_btn"),
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                tint = CinemaGoldBright,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("0791008481", color = CinemaGoldBright, maxLines = 1)
        }
        OutlinedButton(
            onClick = onDialUssd,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SurfaceOutline),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("momo_dial_ussd_btn"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = null,
                tint = InkPrimary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Dial ${state.selectedProvider.ussdCode}",
                color = InkPrimary,
                maxLines = 1,
            )
        }
    }

    // Transaction Reference Input
    OutlinedTextField(
        value = state.txReferenceInput,
        onValueChange = onTxReferenceChange,
        label = { Text("Transaction Reference ID") },
        placeholder = { Text("e.g. MP261224.8481", color = InkMuted) },
        isError = state.txRefError != null,
        supportingText = {
            if (state.txRefError != null) {
                Text(state.txRefError, color = FailedRed)
            } else {
                Text("From your ${tx.provider} confirmation SMS", color = InkMuted)
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ConfirmedGreen,
            unfocusedBorderColor = SurfaceOutline,
            focusedContainerColor = SurfaceElevated,
            unfocusedContainerColor = SurfaceElevated,
            focusedTextColor = InkPrimary,
            unfocusedTextColor = InkPrimary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("momo_tx_ref_input"),
    )

    // Transparent Integration Disclosure
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCard,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = InkMuted,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "Direct carrier auto-prompt requires a live merchant API gateway. Transfer to 0791008481 or use the dialer above, then confirm your reference ID to unlock on this device.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onCancelTransaction,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SurfaceOutline),
            modifier = Modifier
                .weight(0.8f)
                .height(50.dp)
                .testTag("momo_cancel_tx_btn"),
        ) {
            Text("Cancel", color = InkSecondary)
        }
        Button(
            onClick = onConfirmPayment,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ConfirmedGreen,
                contentColor = ObsidianBg,
            ),
            modifier = Modifier
                .weight(1.4f)
                .height(50.dp)
                .testTag("momo_confirm_paid_btn"),
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Confirm Payment",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun ConfirmedReceiptContent(
    step: CheckoutStep.Confirmed,
    onDone: () -> Unit,
    onWatchMovie: () -> Unit,
) {
    val tx = step.transaction
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .background(ConfirmedGreenContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = ConfirmedGreen,
                modifier = Modifier.size(40.dp),
            )
        }
        Text(
            text = if (step.unlocksAll) "Full Hub Pass Unlocked!" else "Movie Unlocked!",
            style = MaterialTheme.typography.headlineMedium,
            color = InkPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Transaction confirmed and saved to your Payments history.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center,
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, ConfirmedGreen.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReceiptRow("Item", tx.movieTitle)
                ReceiptRow("Amount", "UGX ${Formatters.formatUgx(tx.amountUgx)}")
                ReceiptRow("Paid To", "${tx.merchantPhone} (Brian Movie Hub)")
                ReceiptRow("From", "${tx.payerPhone} • ${tx.provider}")
                ReceiptRow("Reference", tx.referenceCode)
                ReceiptRow("Status", "CONFIRMED", valueColor = ConfirmedGreen)
            }
        }
        if (step.movie != null) {
            Button(
                onClick = onWatchMovie,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CinemaGold,
                    contentColor = ObsidianBg,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("momo_watch_now_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Watch ${step.movie.title}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
        TextButton(
            onClick = onDone,
            modifier = Modifier.testTag("momo_receipt_done_btn"),
        ) {
            Text("Done", color = InkSecondary)
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = InkPrimary,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor,
            textAlign = TextAlign.End,
        )
    }
}
