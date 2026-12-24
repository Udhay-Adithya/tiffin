package com.tiffin.app.ui.paywall

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tiffin.app.R
import com.tiffin.app.ui.components.AccentIconBadge
import com.tiffin.app.ui.components.TiffinDabbaIllustration
import com.tiffin.app.ui.theme.TiffinCream
import com.tiffin.app.ui.theme.TiffinInk
import com.tiffin.app.ui.theme.TiffinRedBright
import com.tiffin.app.ui.theme.TiffinSaffron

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

    when (state) {
        PaywallUiState.Checking, PaywallUiState.AlreadyEntitled -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(TiffinInk)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center,
            ) {
                if (state is PaywallUiState.Checking) {
                    CircularProgressIndicator(
                        color = TiffinCream,
                        trackColor = TiffinCream.copy(alpha = 0.22f),
                        strokeWidth = 3.dp,
                    )
                }
            }
        }

        is PaywallUiState.Idle -> PaywallPoster(
            modifier = modifier,
            showClose = true,
            onClose = onClose,
            hero = { OfferHero() },
            sheet = { OfferBody(offer = state.offer) },
            bottomBar = {
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_start_cta),
                    onPrimary = onStartTrial,
                    primaryEnabled = true,
                    secondaryLabel = stringResource(R.string.paywall_not_now),
                    onSecondary = onClose,
                )
            },
        )

        is PaywallUiState.Processing -> PaywallPoster(
            modifier = modifier,
            showClose = false,
            onClose = onClose,
            hero = { OfferHero() },
            sheet = { OfferBody(offer = state.offer) },
            bottomBar = {
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_processing),
                    onPrimary = {},
                    primaryEnabled = false,
                    loading = true,
                )
            },
        )

        is PaywallUiState.Success -> PaywallPoster(
            modifier = modifier,
            showClose = true,
            onClose = onClose,
            hero = { SuccessHero() },
            sheet = { SuccessBody(bindingNamedDate = state.bindingNamedDate) },
            bottomBar = {
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_continue),
                    onPrimary = onClose,
                    primaryEnabled = true,
                )
            },
        )

        PaywallUiState.Error -> PaywallPoster(
            modifier = modifier,
            showClose = true,
            onClose = onClose,
            hero = { ErrorHero() },
            sheet = { ErrorBody() },
            bottomBar = {
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_try_again),
                    onPrimary = onRetry,
                    primaryEnabled = true,
                    secondaryLabel = stringResource(R.string.paywall_not_now),
                    onSecondary = onClose,
                )
            },
        )
    }
}

@Composable
private fun PaywallPoster(
    showClose: Boolean,
    onClose: () -> Unit,
    hero: @Composable () -> Unit,
    sheet: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TiffinInk),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .height(48.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (showClose) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = TiffinCream,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            hero()
            Spacer(modifier = Modifier.height(26.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                .background(MaterialTheme.colorScheme.background),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 22.dp, bottom = 24.dp),
            ) {
                sheet()
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            bottomBar()
        }
    }
}

@Composable
private fun OfferHero() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.paywall_title),
            style = MaterialTheme.typography.displaySmall,
            color = TiffinCream,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(12.dp))
        TiffinDabbaIllustration(
            modifier = Modifier.size(84.dp),
            bodyColor = TiffinCream,
            accentColor = TiffinSaffron,
            steamColor = TiffinCream.copy(alpha = 0.70f),
        )
    }
}

@Composable
private fun SuccessHero() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AccentIconBadge(
            icon = Icons.Default.Check,
            tint = TiffinInk,
            containerColor = TiffinSaffron,
            size = 64.dp,
            shape = RoundedCornerShape(20.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.paywall_success_title),
            style = MaterialTheme.typography.displaySmall,
            color = TiffinCream,
        )
    }
}

@Composable
private fun ErrorHero() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AccentIconBadge(
            icon = Icons.Default.Warning,
            tint = TiffinInk,
            containerColor = TiffinRedBright,
            size = 60.dp,
            shape = RoundedCornerShape(18.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.paywall_error_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TiffinCream,
        )
    }
}

@Composable
private fun OfferBody(offer: PaywallUiState.Offer) {
    Column {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BenefitRow(text = stringResource(R.string.paywall_benefit_menu))
            BenefitRow(text = stringResource(R.string.paywall_benefit_slot))
            BenefitRow(text = stringResource(R.string.paywall_benefit_cancel))
        }
        Spacer(modifier = Modifier.height(20.dp))
        PriceBreakdown(offer = offer)
        Spacer(modifier = Modifier.height(14.dp))
        DisclosureBlock(disclosure = offer.disclosure)
    }
}

@Composable
private fun BenefitRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(8.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun PriceBreakdown(offer: PaywallUiState.Offer) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            PriceRow(
                label = stringResource(R.string.paywall_step_today_label),
                amount = stringResource(R.string.paywall_step_today_title),
                caption = stringResource(R.string.paywall_step_today_caption),
                highlight = true,
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            PriceRow(
                label = stringResource(R.string.paywall_step_later_label, offer.namedDate),
                amount = stringResource(R.string.paywall_step_later_title),
                caption = stringResource(R.string.paywall_step_later_caption),
                highlight = false,
            )
        }
    }
}

@Composable
private fun PriceRow(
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
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DisclosureBlock(disclosure: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.inversePrimary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = disclosure,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier
                    .weight(1f)
                    .testTag("paywall_disclosure"),
            )
        }
    }
}

@Composable
private fun SuccessBody(bindingNamedDate: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = stringResource(R.string.paywall_success_body, bindingNamedDate),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        )
    }
}

@Composable
private fun ErrorBody() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = stringResource(R.string.paywall_error),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Button(
            onClick = onPrimary,
            enabled = primaryEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = LocalContentColor.current,
                    strokeWidth = 2.2.dp,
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
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
