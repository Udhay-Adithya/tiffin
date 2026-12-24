package com.tiffin.app.domain

import com.tiffin.app.domain.policy.EntitlementResolver
import com.tiffin.app.domain.policy.NamedDateFormatter
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class NamedDateFormatterTest {

    private val indiaZone: ZoneId = ZoneId.of("Asia/Kolkata")
    private val indiaLocale: Locale = Locale.forLanguageTag("en-IN")

    @Test
    fun `formats paywall open at 9 45 pm as the next day at the same time`() {
        val openedAt = Instant.parse("2026-12-24T16:15:00Z")
        val namedInstant = openedAt.plus(EntitlementResolver.TRIAL_DURATION)

        val formatted = NamedDateFormatter.format(namedInstant, indiaZone, indiaLocale)

        assertEquals("Fri, 25 Dec 2026 at 9:45 PM IST", formatted)
    }

    @Test
    fun `adds twenty four hours across month end`() {
        val reference = Instant.parse("2026-10-31T16:15:00Z")

        val formatted = NamedDateFormatter.format(
            reference.plus(Duration.ofHours(24)),
            indiaZone,
            indiaLocale,
        )

        assertEquals("Sun, 1 Nov 2026 at 9:45 PM IST", formatted)
    }

    @Test
    fun `adds twenty four hours across year end`() {
        val reference = Instant.parse("2026-12-31T16:15:00Z")

        val formatted = NamedDateFormatter.format(
            reference.plus(Duration.ofHours(24)),
            indiaZone,
            indiaLocale,
        )

        assertEquals("Fri, 1 Jan 2027 at 9:45 PM IST", formatted)
    }

    @Test
    fun `adds twenty four hours onto a leap day`() {
        val reference = Instant.parse("2028-02-28T16:15:00Z")

        val formatted = NamedDateFormatter.format(
            reference.plus(Duration.ofHours(24)),
            indiaZone,
            indiaLocale,
        )

        assertEquals("Tue, 29 Feb 2028 at 9:45 PM IST", formatted)
    }

    @Test
    fun `same instant renders in the display zone with its own zone label`() {
        val instant = Instant.parse("2026-12-24T16:15:00Z")

        val india = NamedDateFormatter.format(instant, indiaZone, indiaLocale)
        val utc = NamedDateFormatter.format(instant, ZoneId.of("UTC"), Locale.US)

        assertEquals("Thu, 24 Dec 2026 at 9:45 PM IST", india)
        assertEquals("Thu, 24 Dec 2026 at 4:15 PM UTC", utc)
    }

    @Test
    fun `midnight and noon use twelve hour clock labels`() {
        val midnight = Instant.parse("2026-12-24T18:30:00Z")
        val noon = Instant.parse("2026-12-25T06:30:00Z")

        assertEquals("Fri, 25 Dec 2026 at 12:00 AM IST", NamedDateFormatter.format(midnight, indiaZone, indiaLocale))
        assertEquals("Fri, 25 Dec 2026 at 12:00 PM IST", NamedDateFormatter.format(noon, indiaZone, indiaLocale))
    }
}
