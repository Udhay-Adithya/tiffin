package com.tiffin.app.domain.usecase

import com.tiffin.app.domain.model.KitchenDetailResult
import com.tiffin.app.domain.repository.KitchenRepository

class GetKitchenUseCase(
    private val kitchenRepository: KitchenRepository,
) {
    suspend operator fun invoke(kitchenId: String): KitchenDetailResult =
        kitchenRepository.getKitchen(kitchenId)
}
