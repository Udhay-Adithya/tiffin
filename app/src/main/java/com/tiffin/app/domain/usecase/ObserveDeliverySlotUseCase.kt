package com.tiffin.app.domain.usecase

import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.repository.DeliverySlotRepository
import kotlinx.coroutines.flow.Flow

class ObserveDeliverySlotUseCase(
    private val deliverySlotRepository: DeliverySlotRepository,
) {
    operator fun invoke(kitchenId: String): Flow<DeliverySlot?> =
        deliverySlotRepository.observeSlot(kitchenId)
}
