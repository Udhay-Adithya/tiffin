package com.tiffin.app.data.model

import kotlinx.serialization.Serializable

@Serializable
internal data class KitchenDto(
    val id: String,
    val name: String,
    val cuisine: String,
    val pricePerTiffin: Int,
    val diet: String,
    val rating: Double,
    val area: String,
    val distanceKm: Double,
    val description: String,
    val weeklyMenu: List<MenuDayDto>,
)

@Serializable
internal data class MenuDayDto(
    val day: String,
    val dishes: List<String>,
)
