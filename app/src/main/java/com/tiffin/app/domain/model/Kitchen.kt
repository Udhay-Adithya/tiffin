package com.tiffin.app.domain.model

data class Kitchen(
    val id: String,
    val name: String,
    val cuisine: String,
    val pricePerTiffin: Int,
    val diet: DietType,
    val rating: Double,
    val area: String,
    val distanceKm: Double,
    val description: String,
    val weeklyMenu: List<MenuDay>,
)
