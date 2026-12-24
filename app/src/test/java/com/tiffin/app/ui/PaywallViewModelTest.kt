package com.tiffin.app.ui

import com.tiffin.app.analytics.AnalyticsEvent
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.PaywallTrigger
import com.tiffin.app.domain.model.TrialStartResult
import com.tiffin.app.domain.usecase.ObserveEntitlementUseCase
import com.tiffin.app.domain.usecase.StartTrialUseCase
import com.tiffin.app.ui.paywall.PaywallUiState
import com.tiffin.app.ui.paywall.PaywallViewModel
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaywallViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val indiaZone = ZoneId.of("Asia/Kolkata")
    private val indiaLocale = Locale.forLanguageTag("en-IN")
    private val openedAt = Instant.parse("2026-12-24T16:15:00Z")
    private val previewEndsAt = openedAt.plus(Duration.ofHours(24))
    private val expectedNamedDate = "Fri, 25 Dec 2026 at 9:45 PM IST"
    private val expectedDisclosure =
        "₹1 is charged now. ₹249 will be charged automatically on Fri, 25 Dec 2026 at 9:45 PM IST, " +
            "24 hours from now, then every month until you cancel."

    @Test
    fun `free user opens idle with exact disclosure named date and paywall shown event`() = runTest {
        val analytics = FakeAnalytics()
        val viewModel = createViewModel(
            entitlementRepository = FakeEntitlementRepository(Entitlement.Free),
            analytics = analytics,
            trigger = PaywallTrigger.SUBSCRIBE_TAP,
            kitchenId = "kerala-mess",
        )

        assertEquals(PaywallUiState.Checking, viewModel.state.value)
        advanceUntilIdle()

        val state = viewModel.state.value as PaywallUiState.Idle
        assertEquals(previewEndsAt, state.offer.previewEndsAt)
        assertEquals(expectedNamedDate, state.offer.namedDate)
        assertEquals(expectedDisclosure, state.offer.disclosure)
        assertEquals(
            listOf(
                AnalyticsEvent.PaywallShown(
                    trigger = PaywallTrigger.SUBSCRIBE_TAP,
                    trialEndsOn = "2026-12-25T16:15:00Z",
                ),
            ),
            analytics.events,
        )
    }

    @Test
    fun `launch gate trigger is recorded in paywall shown event`() = runTest {
        val analytics = FakeAnalytics()
        val viewModel = createViewModel(
            entitlementRepository = FakeEntitlementRepository(Entitlement.Free),
            analytics = analytics,
            trigger = PaywallTrigger.LAUNCH_GATE,
            kitchenId = null,
        )

        advanceUntilIdle()

        val event = analytics.events.single() as AnalyticsEvent.PaywallShown
        assertEquals(PaywallTrigger.LAUNCH_GATE, event.trigger)
        assertEquals("2026-12-25T16:15:00Z", event.trialEndsOn)
    }

    @Test
    fun `trial and paid users resolve to already entitled without paywall event`() = runTest {
        val trial = Entitlement.Trial(
            startedAt = openedAt,
            endsAt = previewEndsAt,
        )
        val paid = Entitlement.Paid(activatedAt = previewEndsAt)

        listOf<Entitlement>(trial, paid).forEach { entitlement ->
            val analytics = FakeAnalytics()
            val viewModel = createViewModel(
                entitlementRepository = FakeEntitlementRepository(entitlement),
                analytics = analytics,
            )

            advanceUntilIdle()

            assertEquals(PaywallUiState.AlreadyEntitled, viewModel.state.value)
            assertTrue(analytics.events.isEmpty())
        }
    }

    @Test
    fun `purchase moves idle to processing to success once and emits purchase event`() = runTest {
        val analytics = FakeAnalytics()
        val entitlementRepository = FakeEntitlementRepository(Entitlement.Free)
        val gate = CompletableDeferred<Unit>()
        val startedAt = openedAt.plusSeconds(300)
        val endsAt = startedAt.plus(Duration.ofHours(24))
        entitlementRepository.startTrialGate = gate
        entitlementRepository.startTrialHandler = {
            TrialStartResult.Success(trialStartedAt = startedAt, trialEndsAt = endsAt)
        }
        val viewModel = createViewModel(
            entitlementRepository = entitlementRepository,
            analytics = analytics,
            trigger = PaywallTrigger.SUBSCRIBE_TAP,
            kitchenId = "kerala-mess",
        )
        advanceUntilIdle()
        assertTrue(viewModel.state.value is PaywallUiState.Idle)

        viewModel.startTrialPurchase()
        runCurrent()
        assertTrue(viewModel.state.value is PaywallUiState.Processing)
        assertEquals(1, entitlementRepository.startTrialCalls)

        viewModel.startTrialPurchase()
        runCurrent()
        assertEquals(1, entitlementRepository.startTrialCalls)
        assertTrue(viewModel.state.value is PaywallUiState.Processing)
        assertEquals(1, analytics.events.size)

        gate.complete(Unit)
        advanceUntilIdle()

        val success = viewModel.state.value as PaywallUiState.Success
        assertEquals(endsAt, success.bindingEndsAt)
        assertEquals("Fri, 25 Dec 2026 at 9:50 PM IST", success.bindingNamedDate)
        assertEquals(1, entitlementRepository.startTrialCalls)
        assertEquals(
            listOf(
                AnalyticsEvent.PaywallShown(
                    trigger = PaywallTrigger.SUBSCRIBE_TAP,
                    trialEndsOn = "2026-12-25T16:15:00Z",
                ),
                AnalyticsEvent.PurchaseCompleted(
                    trigger = PaywallTrigger.SUBSCRIBE_TAP,
                    kitchenId = "kerala-mess",
                    trialEndsOn = "2026-12-25T16:20:00Z",
                ),
            ),
            analytics.events,
        )
    }

    @Test
    fun `purchase failure shows error and retry refreshes offer without second paywall event`() = runTest {
        val analytics = FakeAnalytics()
        val clock = MutableClock(openedAt, indiaZone)
        val entitlementRepository = FakeEntitlementRepository(Entitlement.Free).apply {
            startTrialHandler = { TrialStartResult.Failure }
        }
        val viewModel = createViewModel(
            entitlementRepository = entitlementRepository,
            analytics = analytics,
            clock = clock,
            trigger = PaywallTrigger.LAUNCH_GATE,
            kitchenId = null,
        )
        advanceUntilIdle()

        viewModel.startTrialPurchase()
        advanceUntilIdle()
        assertEquals(PaywallUiState.Error, viewModel.state.value)
        assertEquals(1, analytics.events.size)

        clock.current = openedAt.plus(Duration.ofHours(1))
        viewModel.retry()
        runCurrent()

        val refreshed = viewModel.state.value as PaywallUiState.Idle
        assertEquals(openedAt.plus(Duration.ofHours(25)), refreshed.offer.previewEndsAt)
        assertEquals("Fri, 25 Dec 2026 at 10:45 PM IST", refreshed.offer.namedDate)
        assertTrue(refreshed.offer.disclosure.contains("Fri, 25 Dec 2026 at 10:45 PM IST"))
        assertEquals(1, analytics.events.size)

        entitlementRepository.startTrialHandler = {
            TrialStartResult.Success(
                trialStartedAt = clock.current,
                trialEndsAt = clock.current.plus(Duration.ofHours(24)),
            )
        }
        viewModel.startTrialPurchase()
        advanceUntilIdle()
        assertTrue(viewModel.state.value is PaywallUiState.Success)
        assertEquals(
            listOf(
                AnalyticsEvent.PaywallShown(PaywallTrigger.LAUNCH_GATE, "2026-12-25T16:15:00Z"),
                AnalyticsEvent.PurchaseCompleted(
                    trigger = PaywallTrigger.LAUNCH_GATE,
                    kitchenId = null,
                    trialEndsOn = "2026-12-25T17:15:00Z",
                ),
            ),
            analytics.events,
        )
    }

    @Test
    fun `retry outside error state is ignored`() = runTest {
        val viewModel = createViewModel(
            entitlementRepository = FakeEntitlementRepository(Entitlement.Free),
        )
        advanceUntilIdle()
        val before = viewModel.state.value

        viewModel.retry()
        runCurrent()

        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun `analytics failure does not block idle or purchase success`() = runTest {
        val analytics = FakeAnalytics().apply { failOnTrack = true }
        val entitlementRepository = FakeEntitlementRepository(Entitlement.Free).apply {
            startTrialHandler = {
                TrialStartResult.Success(
                    trialStartedAt = openedAt,
                    trialEndsAt = previewEndsAt,
                )
            }
        }
        val viewModel = createViewModel(
            entitlementRepository = entitlementRepository,
            analytics = analytics,
        )
        advanceUntilIdle()
        assertTrue(viewModel.state.value is PaywallUiState.Idle)

        viewModel.startTrialPurchase()
        advanceUntilIdle()

        assertTrue(viewModel.state.value is PaywallUiState.Success)
    }

    private fun createViewModel(
        entitlementRepository: FakeEntitlementRepository,
        analytics: FakeAnalytics = FakeAnalytics(),
        clock: Clock = Clock.fixed(openedAt, indiaZone),
        trigger: PaywallTrigger = PaywallTrigger.SUBSCRIBE_TAP,
        kitchenId: String? = "madras-tiffin-room",
    ): PaywallViewModel = PaywallViewModel(
        trigger = trigger,
        kitchenId = kitchenId,
        observeEntitlement = ObserveEntitlementUseCase(entitlementRepository),
        startTrial = StartTrialUseCase(entitlementRepository),
        analytics = analytics,
        clock = clock,
        zoneId = indiaZone,
        locale = indiaLocale,
    )
}

private class MutableClock(
    var current: Instant,
    private val zone: ZoneId,
) : Clock() {
    override fun getZone(): ZoneId = zone

    override fun withZone(zone: ZoneId): Clock = MutableClock(current, zone)

    override fun instant(): Instant = current
}
