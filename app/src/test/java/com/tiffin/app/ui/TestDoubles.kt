package com.tiffin.app.ui

import com.tiffin.app.analytics.Analytics
import com.tiffin.app.analytics.AnalyticsEvent
import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.model.DietType
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.Kitchen
import com.tiffin.app.domain.model.KitchenCatalogResult
import com.tiffin.app.domain.model.KitchenDetailResult
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.domain.model.MenuDay
import com.tiffin.app.domain.model.TrialStartResult
import com.tiffin.app.domain.model.Weekday
import com.tiffin.app.domain.repository.DebugControls
import com.tiffin.app.domain.repository.DeliverySlotRepository
import com.tiffin.app.domain.repository.EntitlementRepository
import com.tiffin.app.domain.repository.KitchenRepository
import com.tiffin.app.domain.repository.LaunchRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

internal class FakeAnalytics : Analytics {
    val events: MutableList<AnalyticsEvent> = mutableListOf()
    var failOnTrack: Boolean = false

    override fun track(event: AnalyticsEvent) {
        if (failOnTrack) throw IllegalStateException("analytics sink failed")
        events += event
    }
}

internal class FakeDebugControls(initial: LoadScenario = LoadScenario.NORMAL) : DebugControls {
    private val _loadScenario = MutableStateFlow(initial)
    override val loadScenario: StateFlow<LoadScenario> = _loadScenario
    var resetResult: Boolean = true
    var resetCalls: Int = 0

    override fun setLoadScenario(scenario: LoadScenario) {
        _loadScenario.value = scenario
    }

    override suspend fun resetOnboarding(): Boolean {
        resetCalls += 1
        return resetResult
    }
}

internal class FakeKitchenRepository(
    var catalogResult: KitchenCatalogResult = KitchenCatalogResult.Loaded(emptyList()),
    var detailResult: KitchenDetailResult = KitchenDetailResult.NotFound,
) : KitchenRepository {
    var catalogCalls: Int = 0
    var detailCalls: Int = 0
    var catalogGate: CompletableDeferred<Unit>? = null

    override suspend fun getKitchens(): KitchenCatalogResult {
        catalogCalls += 1
        catalogGate?.await()
        return catalogResult
    }

    override suspend fun getKitchen(id: String): KitchenDetailResult {
        detailCalls += 1
        return detailResult
    }
}

internal class FakeLaunchRepository(initialCount: Int = 0) : LaunchRepository {
    var count: Int = initialCount
    var calls: Int = 0

    override suspend fun recordLaunch(): Int {
        calls += 1
        count += 1
        return count
    }
}

internal class FakeEntitlementRepository(
    initial: Entitlement = Entitlement.Free,
) : EntitlementRepository {
    val entitlementState: MutableStateFlow<Entitlement> = MutableStateFlow(initial)
    override val entitlement: Flow<Entitlement> = entitlementState

    var startTrialCalls: Int = 0
    var startTrialGate: CompletableDeferred<Unit>? = null
    var startTrialHandler: suspend () -> TrialStartResult = {
        TrialStartResult.Failure
    }

    override suspend fun startTrial(): TrialStartResult {
        startTrialCalls += 1
        startTrialGate?.await()
        return startTrialHandler()
    }
}

internal class FakeDeliverySlotRepository : DeliverySlotRepository {
    val selectedSlots = MutableStateFlow<Map<String, DeliverySlot>>(emptyMap())
    var selectCalls: Int = 0
    var selectResult: Boolean = true

    override fun observeSlot(kitchenId: String): Flow<DeliverySlot?> =
        selectedSlots.map { slots -> slots[kitchenId] }

    override suspend fun selectSlot(kitchenId: String, slot: DeliverySlot): Boolean {
        selectCalls += 1
        if (!selectResult) return false
        selectedSlots.value = selectedSlots.value + (kitchenId to slot)
        return true
    }
}

internal fun sampleKitchen(
    id: String = "madras-tiffin-room",
    name: String = "Madras Tiffin Room",
    pricePerTiffin: Int = 95,
    diet: DietType = DietType.VEG,
    rating: Double = 4.8,
): Kitchen = Kitchen(
    id = id,
    name = name,
    cuisine = "South Indian",
    pricePerTiffin = pricePerTiffin,
    diet = diet,
    rating = rating,
    area = "Indiranagar",
    distanceKm = 2.1,
    description = "Crisp dosas, fluffy idlis and homely sambar with coconut chutney.",
    weeklyMenu = Weekday.entries.map { day ->
        MenuDay(day = day, dishes = listOf("Dish one", "Dish two"))
    },
)

internal fun sampleKitchens(count: Int): List<Kitchen> =
    (1..count).map { index ->
        sampleKitchen(
            id = "kitchen-$index",
            name = "Kitchen $index",
            pricePerTiffin = 95 + index,
            diet = if (index % 2 == 0) DietType.NON_VEG else DietType.VEG,
            rating = 4.2 + (index % 7) * 0.1,
        )
    }
