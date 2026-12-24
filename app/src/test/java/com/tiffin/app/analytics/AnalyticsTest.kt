package com.tiffin.app.analytics

import com.tiffin.app.domain.model.PaywallTrigger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsTest {

    @Test
    fun `app opened formats launch number and entitlement`() {
        val event = AnalyticsEvent.AppOpened(launchNumber = 3, entitlement = "free")

        assertEquals("app_opened launchNumber=3 entitlement=free", LogcatAnalytics.format(event))
    }

    @Test
    fun `kitchen detail viewed formats kitchen id and entitlement`() {
        val event = AnalyticsEvent.KitchenDetailViewed(
            kitchenId = "madras-tiffin-room",
            entitlement = "trial",
        )

        assertEquals(
            "kitchen_detail_viewed kitchenId=madras-tiffin-room entitlement=trial",
            LogcatAnalytics.format(event),
        )
    }

    @Test
    fun `paywall shown formats trigger key and trial end instant`() {
        val event = AnalyticsEvent.PaywallShown(
            trigger = PaywallTrigger.LAUNCH_GATE,
            trialEndsOn = "2026-12-25T16:15:00Z",
        )

        assertEquals(
            "paywall_shown trigger=launch_gate trialEndsOn=2026-12-25T16:15:00Z",
            LogcatAnalytics.format(event),
        )
    }

    @Test
    fun `purchase completed includes kitchen id only when triggered from subscribe`() {
        val fromSubscribe = AnalyticsEvent.PurchaseCompleted(
            trigger = PaywallTrigger.SUBSCRIBE_TAP,
            kitchenId = "kerala-mess",
            trialEndsOn = "2026-12-25T16:15:00Z",
        )
        val fromLaunch = AnalyticsEvent.PurchaseCompleted(
            trigger = PaywallTrigger.LAUNCH_GATE,
            kitchenId = null,
            trialEndsOn = "2026-12-25T16:15:00Z",
        )

        assertEquals(
            "purchase_completed trigger=subscribe_tap kitchenId=kerala-mess trialEndsOn=2026-12-25T16:15:00Z",
            LogcatAnalytics.format(fromSubscribe),
        )
        assertEquals(
            "purchase_completed trigger=launch_gate trialEndsOn=2026-12-25T16:15:00Z",
            LogcatAnalytics.format(fromLaunch),
        )
    }

    @Test
    fun `logcat analytics logs every event under the tiffin analytics tag`() {
        val logged = mutableListOf<Pair<String, String>>()
        val analytics = LogcatAnalytics { tag, message -> logged += tag to message }

        analytics.track(AnalyticsEvent.AppOpened(launchNumber = 1, entitlement = "free"))

        assertEquals(1, logged.size)
        assertEquals("TiffinAnalytics", logged.single().first)
        assertTrue(logged.single().second.startsWith("app_opened "))
    }

    @Test
    fun `trackSafely swallows sink failures`() {
        val failing = object : Analytics {
            override fun track(event: AnalyticsEvent) {
                throw IllegalStateException("sink offline")
            }
        }

        failing.trackSafely(AnalyticsEvent.AppOpened(launchNumber = 1, entitlement = "free"))
    }
}
