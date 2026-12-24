package com.tiffin.app.data.source

import android.content.res.AssetManager
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal interface KitchenLocalDataSource {
    suspend fun readCatalog(): String?
}

internal class AssetKitchenLocalDataSource(
    private val assets: AssetManager,
    private val ioDispatcher: CoroutineDispatcher,
) : KitchenLocalDataSource {
    override suspend fun readCatalog(): String? = withContext(ioDispatcher) {
        try {
            assets.open(CATALOG_ASSET).bufferedReader().use { reader -> reader.readText() }
        } catch (_: IOException) {
            null
        }
    }

    private companion object {
        const val CATALOG_ASSET = "kitchens.json"
    }
}
