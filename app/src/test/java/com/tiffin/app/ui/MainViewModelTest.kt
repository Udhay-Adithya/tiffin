package com.tiffin.app.ui

import androidx.lifecycle.SavedStateHandle
import com.tiffin.app.analytics.AnalyticsEvent
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.usecase.ObserveEntitlementUseCase
import com.tiffin.app.domain.usecase.RecordLaunchUseCase
import com.tiffin.app.ui.startup.MainViewModel
import com.tiffin.app.ui.startup.StartupUiState
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val start = Instant.parse("2026-12-24T16:15:00Z")
    private val end = Instant.parse("2026-12-25T16:15:00Z")

    @Test
    fun `fresh first and second launch stay free without launch paywall`() = runTest {
        val first = createAndAdvance(
            launchRepository = FakeLaunchRepository(initialCount = 0),
            entitlement = Entitlement.Free,
        )
        assertEquals(
            StartupUiState.Ready(launchNumber = 1, entitlement = Entitlement.Free, openPaywallOnLaunch = false),
            first.viewModel.state.value,
        )
        assertEquals(
            listOf(AnalyticsEvent.AppOpened(launchNumber = 1, entitlement = "free")),
            first.analytics.events,
        )

        val second = createAndAdvance(
            launchRepository = FakeLaunchRepository(initialCount = 1),
            entitlement = Entitlement.Free,
        )
        assertEquals(
            StartupUiState.Ready(launchNumber = 2, entitlement = Entitlement.Free, openPaywallOnLaunch = false),
            second.viewModel.state.value,
        )
        assertEquals(
            listOf(AnalyticsEvent.AppOpened(launchNumber = 2, entitlement = "free")),
            second.analytics.events,
        )
    }

    @Test
    fun `fresh third and fourth launch while free open the launch paywall`() = runTest {
        val third = createAndAdvance(
            launchRepository = FakeLaunchRepository(initialCount = 2),
            entitlement = Entitlement.Free,
        )
        assertEquals(
            StartupUiState.Ready(launchNumber = 3, entitlement = Entitlement.Free, openPaywallOnLaunch = true),
            third.viewModel.state.value,
        )
        assertEquals(
            listOf(AnalyticsEvent.AppOpened(launchNumber = 3, entitlement = "free")),
            third.analytics.events,
        )

        val fourth = createAndAdvance(
            launchRepository = FakeLaunchRepository(initialCount = 3),
            entitlement = Entitlement.Free,
        )
        assertEquals(
            StartupUiState.Ready(launchNumber = 4, entitlement = Entitlement.Free, openPaywallOnLaunch = true),
            fourth.viewModel.state.value,
        )
    }

    @Test
    fun `fresh third launch while trial or paid never opens the launch paywall`() = runTest {
        val trial = Entitlement.Trial(startedAt = start, endsAt = end)
        val trialResult = createAndAdvance(
            launchRepository = FakeLaunchRepository(initialCount = 2),
            entitlement = trial,
        )
        assertEquals(
            StartupUiState.Ready(launchNumber = 3, entitlement = trial, openPaywallOnLaunch = false),
            trialResult.viewModel.state.value,
        )
        assertEquals(
            listOf(AnalyticsEvent.AppOpened(launchNumber = 3, entitlement = "trial")),
            trialResult.analytics.events,
        )

        val paid = Entitlement.Paid(activatedAt = end)
        val paidResult = createAndAdvance(
            launchRepository = FakeLaunchRepository(initialCount = 2),
            entitlement = paid,
        )
        assertEquals(
            StartupUiState.Ready(launchNumber = 3, entitlement = paid, openPaywallOnLaunch = false),
            paidResult.viewModel.state.value,
        )
        assertEquals(
            listOf(AnalyticsEvent.AppOpened(launchNumber = 3, entitlement = "paid")),
            paidResult.analytics.events,
        )
    }

    @Test
    fun `restored saved state skips recording and app opened but keeps pending paywall`() = runTest {
        val savedState = SavedStateHandle(
            mapOf(
                "launch_recorded" to true,
                "launch_number" to 3,
                "open_paywall_pending" to true,
            ),
        )
        val launchRepository = FakeLaunchRepository(initialCount = 2)
        val analytics = FakeAnalytics()
        val viewModel = MainViewModel(
            recordLaunch = RecordLaunchUseCase(launchRepository),
            observeEntitlement = ObserveEntitlementUseCase(FakeEntitlementRepository(Entitlement.Free)),
            analytics = analytics,
            savedStateHandle = savedState,
        )

        advanceUntilIdle()

        assertEquals(
            StartupUiState.Ready(launchNumber = 3, entitlement = Entitlement.Free, openPaywallOnLaunch = true),
            viewModel.state.value,
        )
        assertEquals(0, launchRepository.calls)
        assertTrue(analytics.events.isEmpty())
    }

    @Test
    fun `restored saved state without pending paywall stays closed`() = runTest {
        val savedState = SavedStateHandle(
            mapOf(
                "launch_recorded" to true,
                "launch_number" to 2,
                "open_paywall_pending" to false,
            ),
        )
        val launchRepository = FakeLaunchRepository(initialCount = 1)
        val analytics = FakeAnalytics()
        val viewModel = MainViewModel(
            recordLaunch = RecordLaunchUseCase(launchRepository),
            observeEntitlement = ObserveEntitlementUseCase(FakeEntitlementRepository(Entitlement.Free)),
            analytics = analytics,
            savedStateHandle = savedState,
        )

        advanceUntilIdle()

        assertEquals(
            StartupUiState.Ready(launchNumber = 2, entitlement = Entitlement.Free, openPaywallOnLaunch = false),
            viewModel.state.value,
        )
        assertEquals(0, launchRepository.calls)
        assertTrue(analytics.events.isEmpty())
    }

    @Test
    fun `restored pending paywall clears when entitlement is no longer free`() = runTest {
        val savedState = SavedStateHandle(
            mapOf(
                "launch_recorded" to true,
                "launch_number" to 3,
                "open_paywall_pending" to true,
            ),
        )
        val analytics = FakeAnalytics()
        val viewModel = MainViewModel(
            recordLaunch = RecordLaunchUseCase(FakeLaunchRepository()),
            observeEntitlement = ObserveEntitlementUseCase(
                FakeEntitlementRepository(Entitlement.Trial(startedAt = start, endsAt = end)),
            ),
            analytics = analytics,
            savedStateHandle = savedState,
        )

        advanceUntilIdle()

        assertEquals(
            StartupUiState.Ready(
                launchNumber = 3,
                entitlement = Entitlement.Trial(startedAt = start, endsAt = end),
                openPaywallOnLaunch = false,
            ),
            viewModel.state.value,
        )
        assertEquals(false, savedState.get<Boolean>("open_paywall_pending"))
        assertTrue(analytics.events.isEmpty())
    }

    @Test
    fun `handling launch paywall clears pending flag and updates state without duplicate events`() = runTest {
        val savedState = SavedStateHandle()
        val analytics = FakeAnalytics()
        val viewModel = MainViewModel(
            recordLaunch = RecordLaunchUseCase(FakeLaunchRepository(initialCount = 2)),
            observeEntitlement = ObserveEntitlementUseCase(FakeEntitlementRepository(Entitlement.Free)),
            analytics = analytics,
            savedStateHandle = savedState,
        )
        advanceUntilIdle()
        assertTrue((viewModel.state.value as StartupUiState.Ready).openPaywallOnLaunch)

        viewModel.onLaunchPaywallHandled()

        val ready = viewModel.state.value as StartupUiState.Ready
        assertFalse(ready.openPaywallOnLaunch)
        assertEquals(3, ready.launchNumber)
        assertEquals(false, savedState.get<Boolean>("open_paywall_pending"))
        assertEquals(1, analytics.events.size)
    }

    @Test
    fun `fresh launch persists saved state for future restoration`() = runTest {
        val savedState = SavedStateHandle()
        val viewModel = MainViewModel(
            recordLaunch = RecordLaunchUseCase(FakeLaunchRepository(initialCount = 1)),
            observeEntitlement = ObserveEntitlementUseCase(FakeEntitlementRepository(Entitlement.Free)),
            analytics = FakeAnalytics(),
            savedStateHandle = savedState,
        )

        advanceUntilIdle()

        assertEquals(true, savedState.get<Boolean>("launch_recorded"))
        assertEquals(2, savedState.get<Int>("launch_number"))
        assertEquals(false, savedState.get<Boolean>("open_paywall_pending"))
        assertTrue(viewModel.state.value is StartupUiState.Ready)
    }

    @Test
    fun `analytics failure does not block startup`() = runTest {
        val result = createAndAdvance(
            launchRepository = FakeLaunchRepository(initialCount = 0),
            entitlement = Entitlement.Free,
            analytics = FakeAnalytics().apply { failOnTrack = true },
        )

        assertTrue(result.viewModel.state.value is StartupUiState.Ready)
    }

    private suspend fun TestScope.createAndAdvance(
        launchRepository: FakeLaunchRepository,
        entitlement: Entitlement,
        analytics: FakeAnalytics = FakeAnalytics(),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): StartupResult {
        val viewModel = MainViewModel(
            recordLaunch = RecordLaunchUseCase(launchRepository),
            observeEntitlement = ObserveEntitlementUseCase(FakeEntitlementRepository(entitlement)),
            analytics = analytics,
            savedStateHandle = savedStateHandle,
        )
        advanceUntilIdle()
        return StartupResult(viewModel = viewModel, analytics = analytics)
    }
}

private data class StartupResult(
    val viewModel: MainViewModel,
    val analytics: FakeAnalytics,
)
