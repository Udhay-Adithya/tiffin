package com.tiffin.app.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tiffin.app.domain.policy.PaywallCopy
import com.tiffin.app.ui.paywall.PaywallScreen
import com.tiffin.app.ui.paywall.PaywallUiState
import com.tiffin.app.ui.theme.TiffinTheme
import java.time.Instant
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PaywallScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val endsAt = Instant.parse("2026-12-25T16:15:00Z")
    private val namedDate = "Fri, 25 Dec 2026 at 9:45 PM IST"
    private val disclosure = PaywallCopy.disclosure(namedDate)
    private val offer = PaywallUiState.Offer(
        previewEndsAt = endsAt,
        namedDate = namedDate,
        disclosure = disclosure,
    )

    @Test
    fun idleShowsExactDisclosureAndStartsTrial() {
        var started = false
        setPaywallContent(PaywallUiState.Idle(offer), onStartTrial = { started = true })

        composeRule.onNodeWithTag("paywall_disclosure").assertTextEquals(disclosure)
        composeRule.onNodeWithText("₹1 is charged now.", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Start my ₹1 trial").performClick()
        assertTrue(started)
    }

    @Test
    fun processingShowsProgressLabelAndHidesClose() {
        setPaywallContent(PaywallUiState.Processing(offer))

        composeRule.onNodeWithText("Starting your trial...").assertIsDisplayed()
        composeRule.onNodeWithTag("paywall_disclosure").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Close").assertDoesNotExist()
    }

    @Test
    fun successShowsBindingDateAndContinueCloses() {
        var closed = false
        setPaywallContent(
            state = PaywallUiState.Success(bindingEndsAt = endsAt, bindingNamedDate = namedDate),
            onClose = { closed = true },
        )

        composeRule.onNodeWithText("You're in!").assertIsDisplayed()
        val dateNodes = composeRule.onAllNodesWithText(namedDate, substring = true)
        dateNodes.assertCountEquals(2)
        dateNodes[0].assertIsDisplayed()
        composeRule.onNodeWithText("Continue").performClick()
        assertTrue(closed)
    }

    @Test
    fun errorShowsExactMessageAndRetry() {
        var retried = false
        setPaywallContent(PaywallUiState.Error, onRetry = { retried = true })

        composeRule.onNodeWithText("Could not start your trial. Nothing was charged. Try again.").assertIsDisplayed()
        composeRule.onNodeWithText("Try again").performClick()
        assertTrue(retried)
    }

    @Test
    fun closingIdleShowsExitOfferSheetAndClaimStartsTrial() {
        var started = false
        var closed = false
        setPaywallContent(
            state = PaywallUiState.Idle(offer),
            onStartTrial = { started = true },
            onClose = { closed = true },
        )

        composeRule.onNodeWithContentDescription("Close").performClick()
        composeRule.onNodeWithText("Exclusive offer").assertIsDisplayed()
        composeRule.onNodeWithText("Flat ₹248 off").assertIsDisplayed()
        composeRule.onNodeWithText("Offer expires in", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Claim now").performClick()

        assertTrue(started)
        assertTrue(!closed)
    }

    @Test
    fun decliningExitOfferSheetClosesPaywall() {
        var closed = false
        setPaywallContent(
            state = PaywallUiState.Idle(offer),
            onClose = { closed = true },
        )

        composeRule.onNodeWithText("Not now").performClick()
        composeRule.onNodeWithText("I don't want it").performClick()

        assertTrue(closed)
    }

    private fun setPaywallContent(
        state: PaywallUiState,
        onStartTrial: () -> Unit = {},
        onRetry: () -> Unit = {},
        onClose: () -> Unit = {},
    ) {
        composeRule.setContent {
            TiffinTheme {
                PaywallScreen(
                    state = state,
                    onStartTrial = onStartTrial,
                    onRetry = onRetry,
                    onClose = onClose,
                )
            }
        }
    }
}
