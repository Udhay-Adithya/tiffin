package com.tiffin.app.domain

import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.policy.PaywallPolicy
import java.time.Instant
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaywallPolicyTest {

    private val startedAt = Instant.parse("2026-12-24T16:15:00Z")
    private val endsAt = Instant.parse("2026-12-25T16:15:00Z")

    @Test
    fun `free user sees no launch paywall on first and second launch`() {
        assertFalse(PaywallPolicy.shouldShowLaunchPaywall(launchNumber = 1, entitlement = Entitlement.Free))
        assertFalse(PaywallPolicy.shouldShowLaunchPaywall(launchNumber = 2, entitlement = Entitlement.Free))
    }

    @Test
    fun `free user sees launch paywall on third and fourth launch`() {
        assertTrue(PaywallPolicy.shouldShowLaunchPaywall(launchNumber = 3, entitlement = Entitlement.Free))
        assertTrue(PaywallPolicy.shouldShowLaunchPaywall(launchNumber = 4, entitlement = Entitlement.Free))
    }

    @Test
    fun `trial user never sees launch paywall`() {
        val trial = Entitlement.Trial(startedAt = startedAt, endsAt = endsAt)

        assertFalse(PaywallPolicy.shouldShowLaunchPaywall(launchNumber = 3, entitlement = trial))
        assertFalse(PaywallPolicy.shouldShowLaunchPaywall(launchNumber = 9, entitlement = trial))
    }

    @Test
    fun `paid user never sees launch paywall`() {
        val paid = Entitlement.Paid(activatedAt = endsAt)

        assertFalse(PaywallPolicy.shouldShowLaunchPaywall(launchNumber = 3, entitlement = paid))
        assertFalse(PaywallPolicy.shouldShowLaunchPaywall(launchNumber = 9, entitlement = paid))
    }
}
