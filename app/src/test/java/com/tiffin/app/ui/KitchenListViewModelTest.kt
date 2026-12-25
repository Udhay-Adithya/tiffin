package com.tiffin.app.ui

import app.cash.turbine.test
import com.tiffin.app.domain.model.KitchenCatalogResult
import com.tiffin.app.domain.model.KitchenLoadError
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.domain.usecase.GetKitchensUseCase
import com.tiffin.app.ui.list.KitchenListUiState
import com.tiffin.app.ui.list.KitchenListViewModel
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
class KitchenListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial load resolves to content with twelve kitchens`() = runTest {
        val kitchens = sampleKitchens(12)
        val repository = FakeKitchenRepository(catalogResult = KitchenCatalogResult.Loaded(kitchens))
        val viewModel = createViewModel(repository)

        assertEquals(KitchenListUiState.Loading, viewModel.state.value)

        advanceUntilIdle()

        assertEquals(KitchenListUiState.Content(kitchens), viewModel.state.value)
        assertEquals(1, repository.catalogCalls)
    }

    @Test
    fun `empty result resolves to empty state`() = runTest {
        val repository = FakeKitchenRepository(catalogResult = KitchenCatalogResult.Empty)
        val viewModel = createViewModel(repository)

        advanceUntilIdle()

        assertEquals(KitchenListUiState.Empty, viewModel.state.value)
    }

    @Test
    fun `failed result resolves to error state`() = runTest {
        val repository = FakeKitchenRepository(
            catalogResult = KitchenCatalogResult.Failed(KitchenLoadError.DATASET_MALFORMED),
        )
        val viewModel = createViewModel(repository)

        advanceUntilIdle()

        assertEquals(KitchenListUiState.Error, viewModel.state.value)
    }

    @Test
    fun `retry moves error through loading to content after recovery`() = runTest {
        val kitchens = sampleKitchens(3)
        val repository = FakeKitchenRepository(
            catalogResult = KitchenCatalogResult.Failed(KitchenLoadError.DATASET_MALFORMED),
        )
        val viewModel = createViewModel(repository)
        advanceUntilIdle()
        assertEquals(KitchenListUiState.Error, viewModel.state.value)

        repository.catalogResult = KitchenCatalogResult.Loaded(kitchens)
        viewModel.state.test {
            assertEquals(KitchenListUiState.Error, awaitItem())

            viewModel.retry()
            runCurrent()
            assertEquals(KitchenListUiState.Loading, awaitItem())

            advanceUntilIdle()
            assertEquals(KitchenListUiState.Content(kitchens), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(2, repository.catalogCalls)
    }

    @Test
    fun `retry tapped repeatedly while a load is running starts only one load`() = runTest {
        val kitchens = sampleKitchens(2)
        val gate = CompletableDeferred<Unit>()
        val repository = FakeKitchenRepository(
            catalogResult = KitchenCatalogResult.Loaded(kitchens),
        ).apply {
            catalogGate = gate
        }
        val viewModel = createViewModel(repository)
        advanceUntilIdle()
        assertEquals(KitchenListUiState.Loading, viewModel.state.value)
        assertEquals(1, repository.catalogCalls)

        viewModel.retry()
        viewModel.retry()
        viewModel.retry()
        advanceUntilIdle()

        assertEquals(1, repository.catalogCalls)
        assertEquals(KitchenListUiState.Loading, viewModel.state.value)

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(KitchenListUiState.Content(kitchens), viewModel.state.value)
        assertEquals(1, repository.catalogCalls)
    }

    @Test
    fun `changing debug scenario updates controls and reloads list`() = runTest {
        val repository = FakeKitchenRepository(
            catalogResult = KitchenCatalogResult.Loaded(sampleKitchens(2)),
        )
        val debugControls = FakeDebugControls()
        val viewModel = createViewModel(repository, debugControls)
        advanceUntilIdle()
        assertTrue(viewModel.state.value is KitchenListUiState.Content)

        repository.catalogResult = KitchenCatalogResult.Empty
        viewModel.setDebugScenario(LoadScenario.EMPTY)
        advanceUntilIdle()

        assertEquals(LoadScenario.EMPTY, debugControls.loadScenario.value)
        assertEquals(LoadScenario.EMPTY, viewModel.debugScenario.value)
        assertEquals(KitchenListUiState.Empty, viewModel.state.value)
        assertEquals(2, repository.catalogCalls)
    }

    @Test
    fun `search filters kitchens by name cuisine and area and clears back to full list`() = runTest {
        val south = sampleKitchens(1).first().copy(
            id = "madras-tiffin-room",
            name = "Madras Tiffin Room",
            cuisine = "South Indian",
            area = "Indiranagar",
        )
        val north = sampleKitchens(1).first().copy(
            id = "annapurna-rasoi",
            name = "Annapurna Rasoi",
            cuisine = "North Indian",
            area = "Koramangala",
        )
        val repository = FakeKitchenRepository(
            catalogResult = KitchenCatalogResult.Loaded(listOf(south, north)),
        )
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onSearchQueryChange("madras")
        assertEquals("madras", viewModel.searchQuery.value)
        assertEquals(KitchenListUiState.Content(listOf(south)), viewModel.state.value)

        viewModel.onSearchQueryChange("NORTH")
        assertEquals(KitchenListUiState.Content(listOf(north)), viewModel.state.value)

        viewModel.onSearchQueryChange("indiranagar")
        assertEquals(KitchenListUiState.Content(listOf(south)), viewModel.state.value)

        viewModel.onSearchQueryChange("nonexistent")
        assertEquals(KitchenListUiState.Content(emptyList()), viewModel.state.value)

        viewModel.onSearchQueryChange("")
        assertEquals(KitchenListUiState.Content(listOf(south, north)), viewModel.state.value)
    }

    @Test
    fun `reset onboarding delegates to debug controls`() = runTest {
        val debugControls = FakeDebugControls()
        val repository = FakeKitchenRepository(
            catalogResult = KitchenCatalogResult.Loaded(sampleKitchens(1)),
        )
        val viewModel = createViewModel(repository, debugControls)

        viewModel.resetOnboarding()
        advanceUntilIdle()

        assertEquals(1, debugControls.resetCalls)
    }

    private fun createViewModel(
        repository: FakeKitchenRepository,
        debugControls: FakeDebugControls = FakeDebugControls(),
    ): KitchenListViewModel = KitchenListViewModel(
        getKitchens = GetKitchensUseCase(repository),
        debugControls = debugControls,
    )
}
