package com.tiffin.app.ui.detail

import androidx.compose.runtime.Immutable
import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.Kitchen
import com.tiffin.app.domain.model.Weekday

@Immutable
sealed interface KitchenDetailUiState {
    data object Loading : KitchenDetailUiState

    @Immutable
    data class Content(
        val kitchen: Kitchen,
        val entitlement: Entitlement,
        val namedPlanDate: String?,
        val selectedSlot: DeliverySlot?,
        val today: Weekday,
    ) : KitchenDetailUiState

    data object Error : KitchenDetailUiState
}
