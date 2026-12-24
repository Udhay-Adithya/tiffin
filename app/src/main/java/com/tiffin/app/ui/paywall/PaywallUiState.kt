package com.tiffin.app.ui.paywall

import androidx.compose.runtime.Immutable
import java.time.Instant

@Immutable
sealed interface PaywallUiState {
    @Immutable
    data class Offer(
        val previewEndsAt: Instant,
        val namedDate: String,
        val disclosure: String,
    )

    data object Checking : PaywallUiState

    data object AlreadyEntitled : PaywallUiState

    @Immutable
    data class Idle(val offer: Offer) : PaywallUiState

    @Immutable
    data class Processing(val offer: Offer) : PaywallUiState

    @Immutable
    data class Success(
        val bindingEndsAt: Instant,
        val bindingNamedDate: String,
    ) : PaywallUiState

    data object Error : PaywallUiState
}
