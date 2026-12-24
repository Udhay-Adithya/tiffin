package com.tiffin.app.ui.list

import androidx.compose.runtime.Immutable
import com.tiffin.app.domain.model.Kitchen

@Immutable
sealed interface KitchenListUiState {
    data object Loading : KitchenListUiState

    @Immutable
    data class Content(val kitchens: List<Kitchen>) : KitchenListUiState

    data object Empty : KitchenListUiState

    data object Error : KitchenListUiState
}
