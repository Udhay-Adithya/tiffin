package com.tiffin.app.ui

import com.tiffin.app.analytics.AnalyticsEvent
import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.KitchenDetailResult
import com.tiffin.app.domain.model.Weekday
import com.tiffin.app.domain.usecase.GetKitchenUseCase
import com.tiffin.app.domain.usecase.ObserveDeliverySlotUseCase
import com.tiffin.app.domain.usecase.ObserveEntitlementUseCase
import com.tiffin.app.domain.usecase.SelectDeliverySlotUseCase
import com.tiffin.app.ui.detail.KitchenDetailUiState
import com.tiffin.app.ui.detail.KitchenDetailViewModel
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KitchenDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val indiaZone = ZoneId.of("Asia/Kolkata")
    private val indiaLocale = Locale.forLanguageTag("en-IN")
    private val start = Instant.parse("2026-12-24T16:15:00Z")
    private val end = Instant.parse("2026-12-25T16:15:00Z")
    private val clock = Clock.fixed(start, indiaZone)

    @Test
    fun `valid kitchen emits content for free user and tracks detail view once`() = runTest {
        val kitchen = sampleKitchen(id = "madras-tiffin-room")
        val kitchenRepository = FakeKitchenRepository(detailResult = KitchenDetailResult.Found(kitchen))
        val analytics = FakeAnalytics()
        val viewModel = createViewModel(
            kitchenRepository = kitchenRepository,
            analytics = analytics,
            kitchenId = kitchen.id,
        )

        assertEquals(KitchenDetailUiState.Loading, viewModel.state.value)
        advanceUntilIdle()

        val content = viewModel.state.value as KitchenDetailUiState.Content
        assertEquals(kitchen, content.kitchen)
        assertEquals(Entitlement.Free, content.entitlement)
        assertNull(content.namedPlanDate)
        assertNull(content.selectedSlot)
        assertEquals(Weekday.THURSDAY, content.today)
        assertEquals(
            listOf(AnalyticsEvent.KitchenDetailViewed(kitchenId = "madras-tiffin-room", entitlement = "free")),
            analytics.events,
        )
    }

    @Test
    fun `unknown kitchen emits error and no detail event`() = runTest {
        val kitchenRepository = FakeKitchenRepository(detailResult = KitchenDetailResult.NotFound)
        val analytics = FakeAnalytics()
        val viewModel = createViewModel(kitchenRepository = kitchenRepository, analytics = analytics)

        advanceUntilIdle()

        assertEquals(KitchenDetailUiState.Error, viewModel.state.value)
        assertTrue(analytics.events.isEmpty())
    }

    @Test
    fun `entitlement change unlocks detail and formats trial date without duplicate event`() = runTest {
        val kitchen = sampleKitchen()
        val kitchenRepository = FakeKitchenRepository(detailResult = KitchenDetailResult.Found(kitchen))
        val entitlementRepository = FakeEntitlementRepository(Entitlement.Free)
        val analytics = FakeAnalytics()
        val viewModel = createViewModel(
            kitchenRepository = kitchenRepository,
            entitlementRepository = entitlementRepository,
            analytics = analytics,
        )
        advanceUntilIdle()

        entitlementRepository.entitlementState.value = Entitlement.Trial(startedAt = start, endsAt = end)
        advanceUntilIdle()

        val trialContent = viewModel.state.value as KitchenDetailUiState.Content
        assertEquals(Entitlement.Trial(startedAt = start, endsAt = end), trialContent.entitlement)
        assertEquals("Fri, 25 Dec 2026 at 9:45 PM IST", trialContent.namedPlanDate)
        assertEquals(1, analytics.events.size)
        assertEquals("free", (analytics.events.single() as AnalyticsEvent.KitchenDetailViewed).entitlement)

        entitlementRepository.entitlementState.value = Entitlement.Paid(activatedAt = end)
        advanceUntilIdle()

        val paidContent = viewModel.state.value as KitchenDetailUiState.Content
        assertEquals(Entitlement.Paid(activatedAt = end), paidContent.entitlement)
        assertNull(paidContent.namedPlanDate)
        assertEquals(1, analytics.events.size)
    }

    @Test
    fun `selected slot is observed and new slot selection is delegated`() = runTest {
        val kitchen = sampleKitchen(id = "kerala-mess")
        val kitchenRepository = FakeKitchenRepository(detailResult = KitchenDetailResult.Found(kitchen))
        val entitlementRepository = FakeEntitlementRepository(
            Entitlement.Trial(startedAt = start, endsAt = end),
        )
        val slotRepository = FakeDeliverySlotRepository().apply {
            selectedSlots.value = mapOf("kerala-mess" to DeliverySlot.LUNCH)
        }
        val viewModel = createViewModel(
            kitchenRepository = kitchenRepository,
            entitlementRepository = entitlementRepository,
            slotRepository = slotRepository,
            kitchenId = "kerala-mess",
        )
        advanceUntilIdle()
        assertEquals(
            DeliverySlot.LUNCH,
            (viewModel.state.value as KitchenDetailUiState.Content).selectedSlot,
        )

        viewModel.selectDeliverySlot(DeliverySlot.DINNER)
        advanceUntilIdle()

        assertEquals(1, slotRepository.selectCalls)
        assertEquals(
            DeliverySlot.DINNER,
            (viewModel.state.value as KitchenDetailUiState.Content).selectedSlot,
        )
    }

    @Test
    fun `analytics failure does not prevent content from rendering`() = runTest {
        val kitchen = sampleKitchen()
        val kitchenRepository = FakeKitchenRepository(detailResult = KitchenDetailResult.Found(kitchen))
        val analytics = FakeAnalytics().apply { failOnTrack = true }
        val viewModel = createViewModel(kitchenRepository = kitchenRepository, analytics = analytics)

        advanceUntilIdle()

        assertTrue(viewModel.state.value is KitchenDetailUiState.Content)
    }

    private fun createViewModel(
        kitchenRepository: FakeKitchenRepository,
        entitlementRepository: FakeEntitlementRepository = FakeEntitlementRepository(),
        slotRepository: FakeDeliverySlotRepository = FakeDeliverySlotRepository(),
        analytics: FakeAnalytics = FakeAnalytics(),
        kitchenId: String = "madras-tiffin-room",
    ): KitchenDetailViewModel = KitchenDetailViewModel(
        kitchenId = kitchenId,
        getKitchen = GetKitchenUseCase(kitchenRepository),
        observeEntitlement = ObserveEntitlementUseCase(entitlementRepository),
        observeSlot = ObserveDeliverySlotUseCase(slotRepository),
        selectSlot = SelectDeliverySlotUseCase(slotRepository),
        analytics = analytics,
        clock = clock,
        zoneId = indiaZone,
        locale = indiaLocale,
    )
}
