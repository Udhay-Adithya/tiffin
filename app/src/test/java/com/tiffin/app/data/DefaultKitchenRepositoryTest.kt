package com.tiffin.app.data

import com.tiffin.app.data.parser.KitchenCatalogParser
import com.tiffin.app.data.repository.DefaultKitchenRepository
import com.tiffin.app.data.source.KitchenLocalDataSource
import com.tiffin.app.domain.model.KitchenCatalogResult
import com.tiffin.app.domain.model.KitchenDetailResult
import com.tiffin.app.domain.model.KitchenLoadError
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.domain.repository.DebugControls
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultKitchenRepositoryTest {

    private val bundledJson: String = listOf(
        File("src/main/assets/kitchens.json"),
        File("app/src/main/assets/kitchens.json"),
    ).first { it.exists() }.readText()

    @Test
    fun `normal load waits four hundred milliseconds then returns twelve kitchens`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repository = createRepository(source = FakeLocalDataSource(bundledJson), dispatcher = dispatcher)

        val deferred = async { repository.getKitchens() }
        advanceTimeBy(399)
        runCurrent()
        assertFalse(deferred.isCompleted)

        advanceTimeBy(1)
        runCurrent()
        val result = deferred.await()
        assertTrue(result is KitchenCatalogResult.Loaded)
        assertEquals(12, (result as KitchenCatalogResult.Loaded).kitchens.size)
    }

    @Test
    fun `slow scenario waits two seconds before returning content`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val debug = FakeDebugControls(LoadScenario.SLOW)
        val repository = createRepository(source = FakeLocalDataSource(bundledJson), debug = debug, dispatcher = dispatcher)

        val deferred = async { repository.getKitchens() }
        advanceTimeBy(1_999)
        runCurrent()
        assertFalse(deferred.isCompleted)

        advanceTimeBy(1)
        runCurrent()
        assertTrue(deferred.await() is KitchenCatalogResult.Loaded)
    }

    @Test
    fun `empty scenario returns empty after normal latency`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repository = createRepository(
            source = FakeLocalDataSource(bundledJson),
            debug = FakeDebugControls(LoadScenario.EMPTY),
            dispatcher = dispatcher,
        )

        val deferred = async { repository.getKitchens() }
        advanceTimeBy(400)
        runCurrent()

        assertEquals(KitchenCatalogResult.Empty, deferred.await())
    }

    @Test
    fun `error scenario returns malformed failure`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repository = createRepository(
            source = FakeLocalDataSource(bundledJson),
            debug = FakeDebugControls(LoadScenario.ERROR),
            dispatcher = dispatcher,
        )

        val deferred = async { repository.getKitchens() }
        advanceTimeBy(400)
        runCurrent()

        assertEquals(
            KitchenCatalogResult.Failed(KitchenLoadError.DATASET_MALFORMED),
            deferred.await(),
        )
    }

    @Test
    fun `missing asset maps to missing failure`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repository = createRepository(source = FakeLocalDataSource(null), dispatcher = dispatcher)

        val deferred = async { repository.getKitchens() }
        advanceTimeBy(400)
        runCurrent()

        assertEquals(
            KitchenCatalogResult.Failed(KitchenLoadError.DATASET_MISSING),
            deferred.await(),
        )
    }

    @Test
    fun `malformed asset maps to malformed failure`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repository = createRepository(source = FakeLocalDataSource("{broken"), dispatcher = dispatcher)

        val deferred = async { repository.getKitchens() }
        advanceTimeBy(400)
        runCurrent()

        assertEquals(
            KitchenCatalogResult.Failed(KitchenLoadError.DATASET_MALFORMED),
            deferred.await(),
        )
    }

    @Test
    fun `empty asset array maps to empty result`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repository = createRepository(source = FakeLocalDataSource("[]"), dispatcher = dispatcher)

        val deferred = async { repository.getKitchens() }
        advanceTimeBy(400)
        runCurrent()

        assertEquals(KitchenCatalogResult.Empty, deferred.await())
    }

    @Test
    fun `getKitchen returns found for existing id and not found for unknown id`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repository = createRepository(source = FakeLocalDataSource(bundledJson), dispatcher = dispatcher)

        val found = repository.getKitchen("madras-tiffin-room")
        assertTrue(found is KitchenDetailResult.Found)
        assertEquals("Madras Tiffin Room", (found as KitchenDetailResult.Found).kitchen.name)

        assertEquals(KitchenDetailResult.NotFound, repository.getKitchen("missing-kitchen"))
    }

    @Test
    fun `getKitchen maps missing asset and debug error scenario to failures`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val missing = createRepository(source = FakeLocalDataSource(null), dispatcher = dispatcher)
        val errored = createRepository(
            source = FakeLocalDataSource(bundledJson),
            debug = FakeDebugControls(LoadScenario.ERROR),
            dispatcher = dispatcher,
        )
        val empty = createRepository(
            source = FakeLocalDataSource(bundledJson),
            debug = FakeDebugControls(LoadScenario.EMPTY),
            dispatcher = dispatcher,
        )

        assertEquals(
            KitchenDetailResult.Failed(KitchenLoadError.DATASET_MISSING),
            missing.getKitchen("madras-tiffin-room"),
        )
        assertEquals(
            KitchenDetailResult.Failed(KitchenLoadError.DATASET_MALFORMED),
            errored.getKitchen("madras-tiffin-room"),
        )
        assertEquals(KitchenDetailResult.NotFound, empty.getKitchen("madras-tiffin-room"))
    }

    private fun createRepository(
        source: KitchenLocalDataSource,
        dispatcher: kotlinx.coroutines.CoroutineDispatcher,
        debug: DebugControls = FakeDebugControls(),
    ): DefaultKitchenRepository = DefaultKitchenRepository(
        localDataSource = source,
        parser = KitchenCatalogParser(),
        debugControls = debug,
        ioDispatcher = dispatcher,
    )
}

private class FakeLocalDataSource(private val raw: String?) : KitchenLocalDataSource {
    override suspend fun readCatalog(): String? = raw
}

internal class FakeDebugControls(initial: LoadScenario = LoadScenario.NORMAL) : DebugControls {
    private val _loadScenario = MutableStateFlow(initial)
    override val loadScenario: StateFlow<LoadScenario> = _loadScenario
    var resetResult: Boolean = true

    override fun setLoadScenario(scenario: LoadScenario) {
        _loadScenario.value = scenario
    }

    override suspend fun resetOnboarding(): Boolean = resetResult
}
