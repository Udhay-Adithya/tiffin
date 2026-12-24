package com.tiffin.app.domain.usecase

import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.repository.DeliverySlotRepository

class SelectDeliverySlotUseCase(
    private val deliverySlotRepository: DeliverySlotRepository,
) {
    suspend operator fun invoke(kitchenId: String, slot: DeliverySlot): Boolean =
        deliverySlotRepository.selectSlot(kitchenId, slot)
}
