package com.tiffin.app.domain.model

import java.time.Instant

enum class KitchenLoadError {
    DATASET_MISSING,
    DATASET_MALFORMED,
}

sealed interface KitchenCatalogResult {
    data class Loaded(val kitchens: List<Kitchen>) : KitchenCatalogResult
    data object Empty : KitchenCatalogResult
    data class Failed(val error: KitchenLoadError) : KitchenCatalogResult
}

sealed interface KitchenDetailResult {
    data class Found(val kitchen: Kitchen) : KitchenDetailResult
    data object NotFound : KitchenDetailResult
    data class Failed(val error: KitchenLoadError) : KitchenDetailResult
}

sealed interface TrialStartResult {
    data class Success(
        val trialStartedAt: Instant,
        val trialEndsAt: Instant,
    ) : TrialStartResult

    data object Failure : TrialStartResult
}
