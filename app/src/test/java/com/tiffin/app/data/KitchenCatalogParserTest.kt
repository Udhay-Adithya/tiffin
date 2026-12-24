package com.tiffin.app.data

import com.tiffin.app.data.model.KitchenDto
import com.tiffin.app.data.model.MenuDayDto
import com.tiffin.app.data.parser.CatalogParseResult
import com.tiffin.app.data.parser.KitchenCatalogParser
import com.tiffin.app.domain.model.DietType
import com.tiffin.app.domain.model.Weekday
import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KitchenCatalogParserTest {

    private val parser = KitchenCatalogParser()
    private val json = Json { encodeDefaults = true }

    @Test
    fun `bundled asset parses into twelve complete kitchens`() {
        val result = parser.parse(bundledAsset())

        assertTrue(result is CatalogParseResult.Success)
        val kitchens = (result as CatalogParseResult.Success).kitchens
        assertEquals(12, kitchens.size)
        assertEquals(12, kitchens.map { it.id }.toSet().size)

        for (kitchen in kitchens) {
            assertTrue(kitchen.id.isNotBlank())
            assertTrue(kitchen.name.isNotBlank())
            assertTrue(kitchen.cuisine.isNotBlank())
            assertTrue(kitchen.description.isNotBlank())
            assertTrue(kitchen.area.isNotBlank())
            assertTrue(kitchen.pricePerTiffin > 0)
            assertTrue(kitchen.rating in 0.0..5.0)
            assertTrue(kitchen.distanceKm >= 0.0)
            assertEquals(Weekday.entries, kitchen.weeklyMenu.map { it.day })
            for (day in kitchen.weeklyMenu) {
                assertTrue(day.dishes.size in 2..4)
                assertTrue(day.dishes.all { it.isNotBlank() })
            }
        }
    }

    @Test
    fun `bundled asset contains both diet types and values in range`() {
        val kitchens = (parser.parse(bundledAsset()) as CatalogParseResult.Success).kitchens

        assertTrue(kitchens.any { it.diet == DietType.VEG })
        assertTrue(kitchens.any { it.diet == DietType.NON_VEG })
        assertTrue(kitchens.all { it.pricePerTiffin in 95..170 })
        assertTrue(kitchens.all { it.rating in 4.2..4.8 })
    }

    @Test
    fun `empty array parses as success with no kitchens`() {
        val result = parser.parse("[]")

        assertEquals(CatalogParseResult.Success(emptyList()), result)
    }

    @Test
    fun `malformed json is invalid`() {
        assertEquals(CatalogParseResult.Invalid, parser.parse("""[{"id": "broken""""))
        assertEquals(CatalogParseResult.Invalid, parser.parse("not json at all"))
    }

    @Test
    fun `missing required field is invalid`() {
        val raw = json.encodeToString(validDto())
            .replace("\"cuisine\":\"North Indian\",", "")

        assertEquals(CatalogParseResult.Invalid, parser.parse(raw))
    }

    @Test
    fun `blank fields are invalid`() {
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(validDto().copy(name = " "))))
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(validDto().copy(id = ""))))
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(validDto().copy(description = ""))))
    }

    @Test
    fun `invalid numeric ranges are invalid`() {
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(validDto().copy(pricePerTiffin = 0))))
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(validDto().copy(rating = 5.1))))
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(validDto().copy(rating = -0.1))))
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(validDto().copy(distanceKm = -1.0))))
    }

    @Test
    fun `unknown diet value is invalid`() {
        val raw = json.encodeToString(validDto().copy(diet = "vegan"))

        assertEquals(CatalogParseResult.Invalid, parser.parse(raw))
    }

    @Test
    fun `menu must have seven days in monday to sunday order`() {
        val dto = validDto()
        val swapped = dto.copy(weeklyMenu = listOf(dto.weeklyMenu[1], dto.weeklyMenu[0]) + dto.weeklyMenu.drop(2))
        val sixDays = dto.copy(weeklyMenu = dto.weeklyMenu.dropLast(1))

        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(swapped)))
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(sixDays)))
    }

    @Test
    fun `each day needs two to four non blank dishes`() {
        val dto = validDto()
        val oneDish = dto.copy(weeklyMenu = dto.weeklyMenu.map { it.copy(dishes = listOf("Dal")) })
        val fiveDishes = dto.copy(
            weeklyMenu = dto.weeklyMenu.map { it.copy(dishes = listOf("A", "B", "C", "D", "E")) },
        )
        val blankDish = dto.copy(
            weeklyMenu = dto.weeklyMenu.map { it.copy(dishes = listOf("Dal", " ")) },
        )

        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(oneDish)))
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(fiveDishes)))
        assertEquals(CatalogParseResult.Invalid, parser.parse(json.encodeToString(blankDish)))
    }

    @Test
    fun `duplicate ids are invalid`() {
        val dto = validDto()
        val raw = json.encodeToString(listOf(dto, dto))

        assertEquals(CatalogParseResult.Invalid, parser.parse(raw))
    }

    private fun validDto(): KitchenDto = KitchenDto(
        id = "test-kitchen",
        name = "Test Kitchen",
        cuisine = "North Indian",
        pricePerTiffin = 120,
        diet = "veg",
        rating = 4.5,
        area = "Koramangala",
        distanceKm = 1.2,
        description = "A test kitchen description.",
        weeklyMenu = Weekday.entries.map { day ->
            MenuDayDto(day = day.name.lowercase(), dishes = listOf("Dish one", "Dish two"))
        },
    )

    private fun bundledAsset(): String =
        listOf(File("src/main/assets/kitchens.json"), File("app/src/main/assets/kitchens.json"))
            .first { it.exists() }
            .readText()
}
