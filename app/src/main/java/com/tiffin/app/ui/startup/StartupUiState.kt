package com.tiffin.app.ui.startup

import androidx.compose.runtime.Immutable
import com.tiffin.app.domain.model.Entitlement

@Immutable
sealed interface StartupUiState {
    data object Loading : StartupUiState

    @Immutable
    data class Ready(
        val launchNumber: Int,
        val entitlement: Entitlement,
        val openPaywallOnLaunch: Boolean,
    ) : StartupUiState
}
