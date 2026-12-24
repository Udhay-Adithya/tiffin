package com.tiffin.app.domain

import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.policy.EntitlementResolver
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EntitlementResolverTest {

    private val trialStart: Instant = Instant.parse("2026-12-24T16:15:00Z")
    private val trialEnd: Instant = trialStart.plus(Duration.ofHours(24))

    @Test
    fun `trial duration is exactly twenty four hours`() {
        assertEquals(86_400_000L, EntitlementResolver.TRIAL_DURATION.toMillis())
    }

    @Test
    fun `no trial and no activation resolves to free`() {
        val resolution = EntitlementResolver.resolve(
            trialStartedAt = null,
            paidActivatedAt = null,
            now = trialStart,
        )

        assertEquals(Entitlement.Free, resolution.entitlement)
        assertFalse(resolution.shouldPersistActivation)
    }

    @Test
    fun `one millisecond before trial end stays trial`() {
        val resolution = EntitlementResolver.resolve(
            trialStartedAt = trialStart,
            paidActivatedAt = null,
            now = trialEnd.minusMillis(1),
        )

        assertEquals(Entitlement.Trial(startedAt = trialStart, endsAt = trialEnd), resolution.entitlement)
        assertFalse(resolution.shouldPersistActivation)
    }

    @Test
    fun `at trial end converts to paid and requests persistence`() {
        val resolution = EntitlementResolver.resolve(
            trialStartedAt = trialStart,
            paidActivatedAt = null,
            now = trialEnd,
        )

        assertEquals(Entitlement.Paid(activatedAt = trialEnd), resolution.entitlement)
        assertTrue(resolution.shouldPersistActivation)
    }

    @Test
    fun `after trial end converts to paid and requests persistence`() {
        val resolution = EntitlementResolver.resolve(
            trialStartedAt = trialStart,
            paidActivatedAt = null,
            now = trialEnd.plusMillis(1),
        )

        assertEquals(Entitlement.Paid(activatedAt = trialEnd), resolution.entitlement)
        assertTrue(resolution.shouldPersistActivation)
    }

    @Test
    fun `persisted paid activation wins even when clock moves backward`() {
        val paidAt = trialEnd.plusSeconds(90)
        val resolution = EntitlementResolver.resolve(
            trialStartedAt = trialStart,
            paidActivatedAt = paidAt,
            now = trialStart.plusSeconds(10),
        )

        assertEquals(Entitlement.Paid(activatedAt = paidAt), resolution.entitlement)
        assertFalse(resolution.shouldPersistActivation)
    }

    @Test
    fun `trial start with no activation and a far future clock resolves to paid at endsAt`() {
        val resolution = EntitlementResolver.resolve(
            trialStartedAt = trialStart,
            paidActivatedAt = null,
            now = Instant.parse("2030-01-01T00:00:00Z"),
        )

        assertEquals(Entitlement.Paid(activatedAt = trialEnd), resolution.entitlement)
        assertTrue(resolution.shouldPersistActivation)
    }
}
