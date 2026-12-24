package com.tiffin.app.data.repository

import com.tiffin.app.data.parser.CatalogParseResult
import com.tiffin.app.data.parser.KitchenCatalogParser
import com.tiffin.app.data.source.KitchenLocalDataSource
import com.tiffin.app.domain.model.KitchenCatalogResult
import com.tiffin.app.domain.model.KitchenDetailResult
import com.tiffin.app.domain.model.KitchenLoadError
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.domain.repository.DebugControls
import com.tiffin.app.domain.repository.KitchenRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

internal class DefaultKitchenRepository(
    private val localDataSource: KitchenLocalDataSource,
    private val parser: KitchenCatalogParser,
    private val debugControls: DebugControls,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val normalLoadDelayMs: Long = 400L,
    private val slowLoadDelayMs: Long = 2_000L,
) : KitchenRepository {

    override suspend fun getKitchens(): KitchenCatalogResult = withContext(ioDispatcher) {
        val scenario = debugControls.loadScenario.value
        delay(if (scenario == LoadScenario.SLOW) slowLoadDelayMs else normalLoadDelayMs)
        when (scenario) {
            LoadScenario.EMPTY -> KitchenCatalogResult.Empty
            LoadScenario.ERROR -> KitchenCatalogResult.Failed(KitchenLoadError.DATASET_MALFORMED)
            LoadScenario.NORMAL, LoadScenario.SLOW -> loadCatalogResult()
        }
    }

    override suspend fun getKitchen(id: String): KitchenDetailResult = withContext(ioDispatcher) {
        when (debugControls.loadScenario.value) {
            LoadScenario.EMPTY -> KitchenDetailResult.NotFound
            LoadScenario.ERROR -> KitchenDetailResult.Failed(KitchenLoadError.DATASET_MALFORMED)
            LoadScenario.NORMAL, LoadScenario.SLOW -> when (val catalog = loadCatalogResult()) {
                is KitchenCatalogResult.Loaded -> catalog.kitchens
                    .firstOrNull { kitchen -> kitchen.id == id }
                    ?.let { kitchen -> KitchenDetailResult.Found(kitchen) }
                    ?: KitchenDetailResult.NotFound

                KitchenCatalogResult.Empty -> KitchenDetailResult.NotFound
                is KitchenCatalogResult.Failed -> KitchenDetailResult.Failed(catalog.error)
            }
        }
    }

    private suspend fun loadCatalogResult(): KitchenCatalogResult {
        val raw = localDataSource.readCatalog()
            ?: return KitchenCatalogResult.Failed(KitchenLoadError.DATASET_MISSING)
        return when (val parsed = parser.parse(raw)) {
            CatalogParseResult.Invalid -> KitchenCatalogResult.Failed(KitchenLoadError.DATASET_MALFORMED)
            is CatalogParseResult.Success -> if (parsed.kitchens.isEmpty()) {
                KitchenCatalogResult.Empty
            } else {
                KitchenCatalogResult.Loaded(parsed.kitchens)
            }
        }
    }
}
