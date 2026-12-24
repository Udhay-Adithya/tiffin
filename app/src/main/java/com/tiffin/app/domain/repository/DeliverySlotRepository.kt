package com.tiffin.app.domain.repository

import com.tiffin.app.domain.model.DeliverySlot
import kotlinx.coroutines.flow.Flow

interface DeliverySlotRepository {
    fun observeSlot(kitchenId: String): Flow<DeliverySlot?>

    suspend fun selectSlot(kitchenId: String, slot: DeliverySlot): Boolean
}
