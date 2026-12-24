package com.tiffin.app.ui.paywall

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tiffin.app.R
import com.tiffin.app.ui.components.AccentIconBadge
import com.tiffin.app.ui.components.TiffinBowlMark

@Composable
internal fun PaywallScreen(
    state: PaywallUiState,
    onStartTrial: () -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state) {
        if (state is PaywallUiState.AlreadyEntitled) {
            onClose()
        }
    }

    val backAllowed = state is PaywallUiState.Idle ||
        state is PaywallUiState.Error ||
        state is PaywallUiState.Success
    BackHandler(enabled = true) {
        if (backAllowed) {
            onClose()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        val showClose = state is PaywallUiState.Idle ||
            state is PaywallUiState.Error ||
            state is PaywallUiState.Success
        PaywallTopBar(showClose = showClose, onClose = onClose)

        when (state) {
            PaywallUiState.Checking, PaywallUiState.AlreadyEntitled -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state is PaywallUiState.Checking) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer,
                            strokeWidth = 3.dp,
                        )
                    }
                }
            }

            is PaywallUiState.Idle -> {
                PaywallScrollContent {
                    PaywallHero()
                    Spacer(modifier = Modifier.height(22.dp))
                    PaywallBenefits()
                    Spacer(modifier = Modifier.height(20.dp))
                    PaywallPriceCard(offer = state.offer)
                    Spacer(modifier = Modifier.height(14.dp))
                    PaywallDisclosure(disclosure = state.offer.disclosure)
                }
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_start_cta),
                    onPrimary = onStartTrial,
                    primaryEnabled = true,
                    secondaryLabel = stringResource(R.string.paywall_not_now),
                    onSecondary = onClose,
                )
            }

            is PaywallUiState.Processing -> {
                PaywallScrollContent {
                    PaywallHero()
                    Spacer(modifier = Modifier.height(22.dp))
                    PaywallBenefits()
                    Spacer(modifier = Modifier.height(20.dp))
                    PaywallPriceCard(offer = state.offer)
                    Spacer(modifier = Modifier.height(14.dp))
                    PaywallDisclosure(disclosure = state.offer.disclosure)
                }
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_processing),
                    onPrimary = {},
                    primaryEnabled = false,
                    loading = true,
                )
            }

            is PaywallUiState.Success -> {
                PaywallScrollContent {
                    PaywallSuccessContent(bindingNamedDate = state.bindingNamedDate)
                }
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_continue),
                    onPrimary = onClose,
                    primaryEnabled = true,
                )
            }

            PaywallUiState.Error -> {
                PaywallScrollContent {
                    PaywallErrorContent()
                }
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_try_again),
                    onPrimary = onRetry,
                    primaryEnabled = true,
                    secondaryLabel = stringResource(R.string.paywall_not_now),
                    onSecondary = onClose,
                )
            }
        }
    }
}

@Composable
private fun PaywallTopBar(
    showClose: Boolean,
    onClose: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .height(48.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (showClose) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.close),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.PaywallScrollContent(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        content()
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun PaywallHero() {
    Column {
        TiffinBowlMark(size = 56.dp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.paywall_eyebrow),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.paywall_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.paywall_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PaywallBenefits() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BenefitRow(text = stringResource(R.string.paywall_benefit_menu))
        BenefitRow(text = stringResource(R.string.paywall_benefit_slot))
        BenefitRow(text = stringResource(R.string.paywall_benefit_cancel))
    }
}

@Composable
private fun BenefitRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun PaywallPriceCard(offer: PaywallUiState.Offer) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            PriceStep(
                label = stringResource(R.string.paywall_step_today_label),
                amount = stringResource(R.string.paywall_step_today_title),
                caption = stringResource(R.string.paywall_step_today_caption),
                highlight = true,
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
            )
            PriceStep(
                label = stringResource(R.string.paywall_step_later_label, offer.namedDate),
                amount = stringResource(R.string.paywall_step_later_title),
                caption = stringResource(R.string.paywall_step_later_caption),
                highlight = false,
            )
        }
    }
}

@Composable
private fun PriceStep(
    label: String,
    amount: String,
    caption: String,
    highlight: Boolean,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.headlineMedium,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PaywallDisclosure(disclosure: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = disclosure,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .testTag("paywall_disclosure"),
            )
        }
    }
}

@Composable
private fun PaywallSuccessContent(bindingNamedDate: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AccentIconBadge(
            icon = Icons.Default.Check,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.paywall_success_badge),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.paywall_success_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Text(
                text = stringResource(R.string.paywall_success_body, bindingNamedDate),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(18.dp),
            )
        }
    }
}

@Composable
private fun PaywallErrorContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AccentIconBadge(
            icon = Icons.Default.Warning,
            tint = MaterialTheme.colorScheme.onErrorContainer,
            containerColor = MaterialTheme.colorScheme.errorContainer,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.paywall_error_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.paywall_error),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PaywallBottomBar(
    primaryLabel: String,
    onPrimary: () -> Unit,
    primaryEnabled: Boolean,
    loading: Boolean = false,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                Button(
                    onClick = onPrimary,
                    enabled = primaryEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = LocalContentColor.current,
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                if (secondaryLabel != null && onSecondary != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onSecondary,
                        enabled = primaryEnabled,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = secondaryLabel,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
