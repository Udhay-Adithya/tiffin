package com.tiffin.app.domain.repository

import com.tiffin.app.domain.model.KitchenCatalogResult
import com.tiffin.app.domain.model.KitchenDetailResult

interface KitchenRepository {
    suspend fun getKitchens(): KitchenCatalogResult

    suspend fun getKitchen(id: String): KitchenDetailResult
}
