package com.tiffin.app.analytics

import android.util.Log
import com.tiffin.app.domain.model.PaywallTrigger

interface Analytics {
    fun track(event: AnalyticsEvent)
}

fun Analytics.trackSafely(event: AnalyticsEvent) {
    try {
        track(event)
    } catch (_: Exception) {
        // Analytics must never change user-facing behavior.
    }
}

sealed class AnalyticsEvent {
    abstract val name: String
    abstract val params: Map<String, String>

    data class AppOpened(
        val launchNumber: Int,
        val entitlement: String,
    ) : AnalyticsEvent() {
        override val name: String = "app_opened"

        override val params: Map<String, String> = mapOf(
            "launchNumber" to launchNumber.toString(),
            "entitlement" to entitlement,
        )
    }

    data class KitchenDetailViewed(
        val kitchenId: String,
        val entitlement: String,
    ) : AnalyticsEvent() {
        override val name: String = "kitchen_detail_viewed"

        override val params: Map<String, String> = mapOf(
            "kitchenId" to kitchenId,
            "entitlement" to entitlement,
        )
    }

    data class PaywallShown(
        val trigger: PaywallTrigger,
        val trialEndsOn: String,
    ) : AnalyticsEvent() {
        override val name: String = "paywall_shown"

        override val params: Map<String, String> = mapOf(
            "trigger" to trigger.key,
            "trialEndsOn" to trialEndsOn,
        )
    }

    data class PurchaseCompleted(
        val trigger: PaywallTrigger,
        val kitchenId: String?,
        val trialEndsOn: String,
    ) : AnalyticsEvent() {
        override val name: String = "purchase_completed"

        override val params: Map<String, String> = buildMap {
            put("trigger", trigger.key)
            if (kitchenId != null) {
                put("kitchenId", kitchenId)
            }
            put("trialEndsOn", trialEndsOn)
        }
    }
}

class LogcatAnalytics internal constructor(
    private val logger: (tag: String, message: String) -> Unit,
) : Analytics {
    constructor() : this(logger = { tag, message -> Log.i(tag, message) })

    override fun track(event: AnalyticsEvent) {
        logger(TAG, format(event))
    }

    companion object {
        const val TAG: String = "TiffinAnalytics"

        internal fun format(event: AnalyticsEvent): String {
            val params = event.params.entries.joinToString(separator = " ") { (key, value) ->
                "$key=$value"
            }
            return if (params.isEmpty()) event.name else "${event.name} $params"
        }
    }
}
