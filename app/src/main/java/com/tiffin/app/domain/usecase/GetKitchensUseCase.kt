package com.tiffin.app.domain.usecase

import com.tiffin.app.domain.model.KitchenCatalogResult
import com.tiffin.app.domain.repository.KitchenRepository

class GetKitchensUseCase(
    private val kitchenRepository: KitchenRepository,
) {
    suspend operator fun invoke(): KitchenCatalogResult = kitchenRepository.getKitchens()
}
