package com.tiffin.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tiffin.app.domain.model.DietType
import com.tiffin.app.domain.model.Kitchen
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.domain.model.MenuDay
import com.tiffin.app.domain.model.Weekday
import com.tiffin.app.ui.list.KitchenListScreen
import com.tiffin.app.ui.list.KitchenListUiState
import com.tiffin.app.ui.theme.TiffinTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KitchenListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loadingShowsProgressMessage() {
        setListContent(KitchenListUiState.Loading)

        composeRule.onNodeWithText("Finding kitchens near you...").assertIsDisplayed()
    }

    @Test
    fun emptyShowsExactMessageAndRetry() {
        var retried = false
        setListContent(KitchenListUiState.Empty) { retried = true }

        composeRule.onNodeWithText("No kitchens are available right now.").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()
        assertTrue(retried)
    }

    @Test
    fun errorShowsExactMessageAndRetry() {
        var retried = false
        setListContent(KitchenListUiState.Error) { retried = true }

        composeRule.onNodeWithText("We couldn't load kitchens.").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()
        assertTrue(retried)
    }

    @Test
    fun contentShowsRequiredFieldsAndOpensKitchen() {
        var openedId: String? = null
        val kitchen = testKitchen()
        composeRule.setContent {
            TiffinTheme {
                KitchenListScreen(
                    state = KitchenListUiState.Content(listOf(kitchen)),
                    onRetry = {},
                    onKitchenClick = { id -> openedId = id },
                    isDebugBuild = false,
                    debugScenario = LoadScenario.NORMAL,
                    onDebugScenarioChange = {},
                    onResetOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithText("Madras Tiffin Room").assertIsDisplayed()
        composeRule.onNodeWithText("South Indian · Indiranagar").assertIsDisplayed()
        composeRule.onNodeWithText("₹95 / tiffin").assertIsDisplayed()
        composeRule.onNodeWithText("Veg").assertIsDisplayed()
        composeRule.onNodeWithText("4.8").assertIsDisplayed()
        composeRule.onNodeWithText("Madras Tiffin Room").performClick()

        assertEquals("madras-tiffin-room", openedId)
    }

    private fun setListContent(
        state: KitchenListUiState,
        onRetry: () -> Unit = {},
    ) {
        composeRule.setContent {
            TiffinTheme {
                KitchenListScreen(
                    state = state,
                    onRetry = onRetry,
                    onKitchenClick = {},
                    isDebugBuild = false,
                    debugScenario = LoadScenario.NORMAL,
                    onDebugScenarioChange = {},
                    onResetOnboarding = {},
                )
            }
        }
    }

    private fun testKitchen(): Kitchen = Kitchen(
        id = "madras-tiffin-room",
        name = "Madras Tiffin Room",
        cuisine = "South Indian",
        pricePerTiffin = 95,
        diet = DietType.VEG,
        rating = 4.8,
        area = "Indiranagar",
        distanceKm = 2.1,
        description = "Crisp dosas and homely sambar.",
        weeklyMenu = Weekday.entries.map { day -> MenuDay(day, listOf("Dish one", "Dish two")) },
    )
}
