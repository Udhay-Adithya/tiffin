package com.tiffin.app.data.repository

import com.tiffin.app.data.store.AppStateStore
import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.repository.DeliverySlotRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged

internal class DefaultDeliverySlotRepository(
    private val store: AppStateStore,
) : DeliverySlotRepository {
    override fun observeSlot(kitchenId: String): Flow<DeliverySlot?> = store.observeSlot(kitchenId)
        .catch { emit(null) }
        .distinctUntilChanged()

    override suspend fun selectSlot(kitchenId: String, slot: DeliverySlot): Boolean = try {
        store.saveSlot(kitchenId, slot)
        true
    } catch (exception: CancellationException) {
        throw exception
    } catch (_: Exception) {
        false
    }
}
