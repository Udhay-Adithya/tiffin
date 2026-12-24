package com.tiffin.app.data.store

import com.tiffin.app.domain.model.DeliverySlot
import java.time.Instant
import kotlinx.coroutines.flow.Flow

internal interface AppStateStore {
    val launchCount: Flow<Int>
    val trialStartedAt: Flow<Instant?>
    val paidActivatedAt: Flow<Instant?>

    suspend fun incrementLaunchCount(): Int

    suspend fun startTrialIfAbsent(startedAt: Instant): Instant

    suspend fun markPaid(activatedAt: Instant)

    fun observeSlot(kitchenId: String): Flow<DeliverySlot?>

    suspend fun saveSlot(kitchenId: String, slot: DeliverySlot)

    suspend fun clearAll()
}
