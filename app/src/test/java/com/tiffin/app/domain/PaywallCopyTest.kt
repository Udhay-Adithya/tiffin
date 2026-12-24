package com.tiffin.app.domain

import com.tiffin.app.domain.policy.PaywallCopy
import org.junit.Assert.assertEquals
import org.junit.Test

class PaywallCopyTest {

    @Test
    fun `disclosure states one rupee now and named date for 249 rupees`() {
        val namedDate = "Fri, 25 Dec 2026 at 9:45 PM IST"

        val disclosure = PaywallCopy.disclosure(namedDate)

        assertEquals(
            "₹1 is charged now. ₹249 will be charged automatically on Fri, 25 Dec 2026 at 9:45 PM IST, " +
                "24 hours from now, then every month until you cancel.",
            disclosure,
        )
    }

    @Test
    fun `disclosure includes the supplied named date verbatim`() {
        val namedDate = "Sun, 1 Nov 2026 at 9:45 PM IST"

        assertEquals(
            "₹1 is charged now. ₹249 will be charged automatically on Sun, 1 Nov 2026 at 9:45 PM IST, " +
                "24 hours from now, then every month until you cancel.",
            PaywallCopy.disclosure(namedDate),
        )
    }
}
