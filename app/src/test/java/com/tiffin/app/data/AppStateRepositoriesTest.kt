package com.tiffin.app.data

import app.cash.turbine.test
import com.tiffin.app.data.repository.DefaultDebugControls
import com.tiffin.app.data.repository.DefaultDeliverySlotRepository
import com.tiffin.app.data.repository.DefaultEntitlementRepository
import com.tiffin.app.data.repository.DefaultLaunchRepository
import com.tiffin.app.data.store.AppStateStore
import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.domain.model.TrialStartResult
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppStateRepositoriesTest {

    private val start: Instant = Instant.parse("2026-12-24T16:15:00Z")
    private val end: Instant = start.plusSeconds(86_400L)

    @Test
    fun `recordLaunch increments across launches`() = runTest {
        val store = FakeAppStateStore()
        val repository = DefaultLaunchRepository(store)

        assertEquals(1, repository.recordLaunch())
        assertEquals(2, repository.recordLaunch())
        assertEquals(3, repository.recordLaunch())
        assertEquals(3, store.launchCount.value)
    }

    @Test
    fun `recordLaunch falls back to one when storage fails`() = runTest {
        val store = FakeAppStateStore().apply { failIncrement = true }
        val repository = DefaultLaunchRepository(store)

        assertEquals(1, repository.recordLaunch())
    }

    @Test
    fun `startTrial persists clock instant and returns exact twenty four hour end`() = runTest {
        val store = FakeAppStateStore()
        val clock = MutableClock(start, ZoneOffset.UTC)
        val repository = DefaultEntitlementRepository(store, clock, tickerIntervalMs = 30_000L)

        val result = repository.startTrial()

        assertEquals(TrialStartResult.Success(start, end), result)
        assertEquals(start, store.trialState.value)
    }

    @Test
    fun `startTrial is idempotent and keeps the first timestamp`() = runTest {
        val store = FakeAppStateStore()
        val clock = MutableClock(start, ZoneOffset.UTC)
        val repository = DefaultEntitlementRepository(store, clock)

        val first = repository.startTrial()
        clock.current = start.plusSeconds(600)
        val second = repository.startTrial()

        assertEquals(TrialStartResult.Success(start, end), first)
        assertEquals(TrialStartResult.Success(start, end), second)
        assertEquals(start, store.trialState.value)
    }

    @Test
    fun `startTrial maps storage failure to failure result`() = runTest {
        val store = FakeAppStateStore().apply { failStartTrial = true }
        val repository = DefaultEntitlementRepository(store, Clock.fixed(start, ZoneOffset.UTC))

        assertEquals(TrialStartResult.Failure, repository.startTrial())
    }

    @Test
    fun `entitlement flow resolves free then trial then paid and persists activation`() = runTest {
        val store = FakeAppStateStore()
        val clock = MutableClock(start, ZoneOffset.UTC)
        val repository = DefaultEntitlementRepository(store, clock, tickerIntervalMs = 30_000L)

        repository.entitlement.test {
            assertEquals(Entitlement.Free, awaitItem())

            store.trialState.value = start
            assertEquals(Entitlement.Trial(start, end), awaitItem())

            clock.current = end
            advanceTimeBy(30_000L)
            runCurrent()
            assertEquals(Entitlement.Paid(end), awaitItem())
            assertEquals(end, store.paidActivatedAt.value)

            clock.current = start
            advanceTimeBy(30_000L)
            runCurrent()
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `entitlement flow converts trial that is already past end on first observation`() = runTest {
        val store = FakeAppStateStore()
        store.trialState.value = start
        val repository = DefaultEntitlementRepository(
            store = store,
            clock = Clock.fixed(end.plusSeconds(5), ZoneOffset.UTC),
            tickerIntervalMs = 30_000L,
        )

        repository.entitlement.test {
            assertEquals(Entitlement.Paid(end), awaitItem())
            assertEquals(end, store.paidActivatedAt.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `entitlement flow falls back to free when storage flow throws`() = runTest {
        val store = FakeAppStateStore().apply { failTrialRead = true }
        val repository = DefaultEntitlementRepository(store, Clock.fixed(start, ZoneOffset.UTC))

        repository.entitlement.test {
            assertEquals(Entitlement.Free, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `slot selection persists per kitchen and overwrites the previous choice`() = runTest {
        val store = FakeAppStateStore()
        val repository = DefaultDeliverySlotRepository(store)

        repository.observeSlot("kitchen-a").test {
            assertEquals(null, awaitItem())

            assertTrue(repository.selectSlot("kitchen-a", DeliverySlot.LUNCH))
            assertEquals(DeliverySlot.LUNCH, awaitItem())

            assertTrue(repository.selectSlot("kitchen-a", DeliverySlot.DINNER))
            assertEquals(DeliverySlot.DINNER, awaitItem())

            assertTrue(repository.selectSlot("kitchen-b", DeliverySlot.LUNCH))
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(DeliverySlot.LUNCH, store.slots.value["kitchen-b"])
        assertEquals(DeliverySlot.DINNER, store.slots.value["kitchen-a"])
    }

    @Test
    fun `slot selection reports failure when storage write fails`() = runTest {
        val store = FakeAppStateStore().apply { failSaveSlot = true }
        val repository = DefaultDeliverySlotRepository(store)

        assertFalse(repository.selectSlot("kitchen-a", DeliverySlot.LUNCH))
    }

    @Test
    fun `debug controls default to normal and reset clears durable state`() = runTest {
        val store = FakeAppStateStore().apply {
            launchCount.value = 4
            trialState.value = start
            paidActivatedAt.value = end
            slots.value = mapOf("kitchen-a" to DeliverySlot.LUNCH)
        }
        val controls = DefaultDebugControls(store)

        assertEquals(LoadScenario.NORMAL, controls.loadScenario.value)
        controls.setLoadScenario(LoadScenario.SLOW)
        assertEquals(LoadScenario.SLOW, controls.loadScenario.value)

        assertTrue(controls.resetOnboarding())

        assertEquals(0, store.launchCount.value)
        assertEquals(null, store.trialState.value)
        assertEquals(null, store.paidActivatedAt.value)
        assertTrue(store.slots.value.isEmpty())
    }

    @Test
    fun `debug reset reports failure when storage clear fails`() = runTest {
        val store = FakeAppStateStore().apply { failClear = true }
        val controls = DefaultDebugControls(store)

        assertFalse(controls.resetOnboarding())
    }
}

private class MutableClock(
    var current: Instant,
    private val zone: ZoneId,
) : Clock() {
    override fun getZone(): ZoneId = zone

    override fun withZone(zone: ZoneId): Clock = MutableClock(current, zone)

    override fun instant(): Instant = current
}

internal class FakeAppStateStore : AppStateStore {
    override val launchCount = MutableStateFlow(0)
    val trialState = MutableStateFlow<Instant?>(null)
    override val trialStartedAt: Flow<Instant?>
        get() = if (failTrialRead) flow { throw IOException("read failed") } else trialState
    override val paidActivatedAt = MutableStateFlow<Instant?>(null)
    val slots = MutableStateFlow<Map<String, DeliverySlot>>(emptyMap())

    var failIncrement: Boolean = false
    var failStartTrial: Boolean = false
    var failSaveSlot: Boolean = false
    var failClear: Boolean = false
    var failTrialRead: Boolean = false

    override suspend fun incrementLaunchCount(): Int {
        if (failIncrement) throw IOException("increment failed")
        val next = launchCount.value + 1
        launchCount.value = next
        return next
    }

    override suspend fun startTrialIfAbsent(startedAt: Instant): Instant {
        if (failStartTrial) throw IOException("trial write failed")
        val existing = trialState.value
        if (existing != null) return existing
        trialState.value = startedAt
        return startedAt
    }

    override suspend fun markPaid(activatedAt: Instant) {
        if (paidActivatedAt.value == null) {
            paidActivatedAt.value = activatedAt
        }
    }

    override fun observeSlot(kitchenId: String): Flow<DeliverySlot?> = slots.map { map -> map[kitchenId] }

    override suspend fun saveSlot(kitchenId: String, slot: DeliverySlot) {
        if (failSaveSlot) throw IOException("slot write failed")
        slots.value = slots.value + (kitchenId to slot)
    }

    override suspend fun clearAll() {
        if (failClear) throw IOException("clear failed")
        launchCount.value = 0
        trialState.value = null
        paidActivatedAt.value = null
        slots.value = emptyMap()
    }
}
