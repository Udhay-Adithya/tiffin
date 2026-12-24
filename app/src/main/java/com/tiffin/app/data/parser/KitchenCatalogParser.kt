package com.tiffin.app.data.parser

import com.tiffin.app.data.model.KitchenDto
import com.tiffin.app.data.model.MenuDayDto
import com.tiffin.app.domain.model.DietType
import com.tiffin.app.domain.model.Kitchen
import com.tiffin.app.domain.model.MenuDay
import com.tiffin.app.domain.model.Weekday
import java.util.Locale
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

internal sealed interface CatalogParseResult {
    data class Success(val kitchens: List<Kitchen>) : CatalogParseResult
    data object Invalid : CatalogParseResult
}

internal class KitchenCatalogParser(
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    fun parse(raw: String): CatalogParseResult {
        val dtos = try {
            json.decodeFromString<List<KitchenDto>>(raw)
        } catch (_: SerializationException) {
            return CatalogParseResult.Invalid
        } catch (_: IllegalArgumentException) {
            return CatalogParseResult.Invalid
        }

        if (dtos.map { it.id }.toSet().size != dtos.size) {
            return CatalogParseResult.Invalid
        }

        val kitchens = ArrayList<Kitchen>(dtos.size)
        for (dto in dtos) {
            val kitchen = dto.toDomain() ?: return CatalogParseResult.Invalid
            kitchens += kitchen
        }
        return CatalogParseResult.Success(kitchens)
    }
}

private fun KitchenDto.toDomain(): Kitchen? {
    if (id.isBlank() || name.isBlank() || cuisine.isBlank() || area.isBlank() || description.isBlank()) {
        return null
    }
    if (pricePerTiffin <= 0) return null
    if (!rating.isFinite() || rating !in 0.0..5.0) return null
    if (!distanceKm.isFinite() || distanceKm < 0.0) return null

    val parsedDiet = when (diet.trim().lowercase(Locale.ROOT)) {
        "veg" -> DietType.VEG
        "non-veg" -> DietType.NON_VEG
        else -> return null
    }

    if (weeklyMenu.size != Weekday.entries.size) return null

    val parsedMenu = ArrayList<MenuDay>(weeklyMenu.size)
    for ((index, dayDto) in weeklyMenu.withIndex()) {
        val parsedDay = dayDto.toDomain(index) ?: return null
        parsedMenu += parsedDay
    }

    return Kitchen(
        id = id,
        name = name.trim(),
        cuisine = cuisine.trim(),
        pricePerTiffin = pricePerTiffin,
        diet = parsedDiet,
        rating = rating,
        area = area.trim(),
        distanceKm = distanceKm,
        description = description.trim(),
        weeklyMenu = parsedMenu,
    )
}

private fun MenuDayDto.toDomain(expectedIndex: Int): MenuDay? {
    val parsedDay = when (day.trim().lowercase(Locale.ROOT)) {
        "monday" -> Weekday.MONDAY
        "tuesday" -> Weekday.TUESDAY
        "wednesday" -> Weekday.WEDNESDAY
        "thursday" -> Weekday.THURSDAY
        "friday" -> Weekday.FRIDAY
        "saturday" -> Weekday.SATURDAY
        "sunday" -> Weekday.SUNDAY
        else -> return null
    }
    if (parsedDay != Weekday.entries[expectedIndex]) return null
    if (dishes.size !in 2..4) return null
    if (dishes.any { it.isBlank() }) return null
    return MenuDay(day = parsedDay, dishes = dishes.map { it.trim() })
}
