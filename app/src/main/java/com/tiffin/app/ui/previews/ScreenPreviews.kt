package com.tiffin.app.ui.previews

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.domain.model.Weekday
import com.tiffin.app.domain.policy.PaywallCopy
import com.tiffin.app.ui.detail.KitchenDetailScreen
import com.tiffin.app.ui.detail.KitchenDetailUiState
import com.tiffin.app.ui.list.KitchenListScreen
import com.tiffin.app.ui.list.KitchenListUiState
import com.tiffin.app.ui.paywall.ExitOfferSheetContent
import com.tiffin.app.ui.paywall.PaywallScreen
import com.tiffin.app.ui.paywall.PaywallUiState
import com.tiffin.app.ui.startup.StartupGateScreen
import com.tiffin.app.ui.theme.TiffinTheme
import java.time.Instant

private val previewNamedDate = "Fri, 25 Dec 2026 at 9:45 PM IST"
private val previewStart = Instant.parse("2026-12-24T16:15:00Z")
private val previewEnd = Instant.parse("2026-12-25T16:15:00Z")

@Preview(name = "Startup Gate", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun StartupGatePreview() {
    TiffinTheme {
        StartupGateScreen()
    }
}

@Preview(name = "List Loading", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ListLoadingPreview() {
    TiffinTheme {
        KitchenListScreen(
            state = KitchenListUiState.Loading,
            onRetry = {},
            onKitchenClick = {},
            isDebugBuild = false,
            debugScenario = LoadScenario.NORMAL,
            onDebugScenarioChange = {},
            onResetOnboarding = {},
        )
    }
}

@Preview(name = "List Content", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "List Content Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ListContentPreview() {
    TiffinTheme {
        KitchenListScreen(
            state = KitchenListUiState.Content(previewKitchens),
            onRetry = {},
            onKitchenClick = {},
            isDebugBuild = true,
            debugScenario = LoadScenario.NORMAL,
            onDebugScenarioChange = {},
            onResetOnboarding = {},
        )
    }
}

@Preview(name = "List Search Empty", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ListSearchEmptyPreview() {
    TiffinTheme {
        KitchenListScreen(
            state = KitchenListUiState.Content(emptyList()),
            onRetry = {},
            onKitchenClick = {},
            isDebugBuild = false,
            debugScenario = LoadScenario.NORMAL,
            onDebugScenarioChange = {},
            onResetOnboarding = {},
            searchQuery = "pizza",
        )
    }
}

@Preview(name = "List Empty", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ListEmptyPreview() {
    TiffinTheme {
        KitchenListScreen(
            state = KitchenListUiState.Empty,
            onRetry = {},
            onKitchenClick = {},
            isDebugBuild = false,
            debugScenario = LoadScenario.EMPTY,
            onDebugScenarioChange = {},
            onResetOnboarding = {},
        )
    }
}

@Preview(name = "List Error", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ListErrorPreview() {
    TiffinTheme {
        KitchenListScreen(
            state = KitchenListUiState.Error,
            onRetry = {},
            onKitchenClick = {},
            isDebugBuild = false,
            debugScenario = LoadScenario.ERROR,
            onDebugScenarioChange = {},
            onResetOnboarding = {},
        )
    }
}

@Preview(name = "Detail Loading", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DetailLoadingPreview() {
    TiffinTheme {
        KitchenDetailScreen(
            state = KitchenDetailUiState.Loading,
            onBack = {},
            onSubscribe = {},
            onSelectSlot = {},
        )
    }
}

@Preview(name = "Detail Free", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DetailFreePreview() {
    TiffinTheme {
        KitchenDetailScreen(
            state = KitchenDetailUiState.Content(
                kitchen = previewKitchens.first(),
                entitlement = Entitlement.Free,
                namedPlanDate = null,
                selectedSlot = null,
                today = Weekday.THURSDAY,
            ),
            onBack = {},
            onSubscribe = {},
            onSelectSlot = {},
        )
    }
}

@Preview(name = "Detail Trial", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DetailTrialPreview() {
    TiffinTheme {
        KitchenDetailScreen(
            state = KitchenDetailUiState.Content(
                kitchen = previewKitchens.first(),
                entitlement = Entitlement.Trial(startedAt = previewStart, endsAt = previewEnd),
                namedPlanDate = previewNamedDate,
                selectedSlot = DeliverySlot.LUNCH,
                today = Weekday.THURSDAY,
            ),
            onBack = {},
            onSubscribe = {},
            onSelectSlot = {},
        )
    }
}

@Preview(name = "Detail Paid", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DetailPaidPreview() {
    TiffinTheme {
        KitchenDetailScreen(
            state = KitchenDetailUiState.Content(
                kitchen = previewKitchens[1],
                entitlement = Entitlement.Paid(activatedAt = previewEnd),
                namedPlanDate = null,
                selectedSlot = DeliverySlot.DINNER,
                today = Weekday.THURSDAY,
            ),
            onBack = {},
            onSubscribe = {},
            onSelectSlot = {},
        )
    }
}

@Preview(name = "Detail Error", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DetailErrorPreview() {
    TiffinTheme {
        KitchenDetailScreen(
            state = KitchenDetailUiState.Error,
            onBack = {},
            onSubscribe = {},
            onSelectSlot = {},
        )
    }
}

private val previewOffer = PaywallUiState.Offer(
    previewEndsAt = previewEnd,
    namedDate = previewNamedDate,
    disclosure = PaywallCopy.disclosure(previewNamedDate),
)

@Preview(name = "Paywall Idle", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "Paywall Idle Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PaywallIdlePreview() {
    TiffinTheme {
        PaywallScreen(
            state = PaywallUiState.Idle(previewOffer),
            onStartTrial = {},
            onRetry = {},
            onClose = {},
        )
    }
}

@Preview(name = "Paywall Processing", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PaywallProcessingPreview() {
    TiffinTheme {
        PaywallScreen(
            state = PaywallUiState.Processing(previewOffer),
            onStartTrial = {},
            onRetry = {},
            onClose = {},
        )
    }
}

@Preview(name = "Paywall Success", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "Paywall Success Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PaywallSuccessPreview() {
    TiffinTheme {
        PaywallScreen(
            state = PaywallUiState.Success(
                bindingEndsAt = previewEnd,
                bindingNamedDate = previewNamedDate,
            ),
            onStartTrial = {},
            onRetry = {},
            onClose = {},
        )
    }
}

@Preview(name = "Paywall Exit Offer", showBackground = true, widthDp = 390)
@Preview(
    name = "Paywall Exit Offer Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PaywallExitOfferPreview() {
    TiffinTheme {
        ExitOfferSheetContent(
            remainingSeconds = 179,
            onClaim = {},
            onDecline = {},
        )
    }
}

@Preview(name = "Paywall Error", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PaywallErrorPreview() {
    TiffinTheme {
        PaywallScreen(
            state = PaywallUiState.Error,
            onStartTrial = {},
            onRetry = {},
            onClose = {},
        )
    }
}
