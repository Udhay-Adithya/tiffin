package com.tiffin.app.domain.model

enum class PaywallTrigger(val key: String) {
    LAUNCH_GATE("launch_gate"),
    SUBSCRIBE_TAP("subscribe_tap");

    companion object {
        fun fromKey(key: String): PaywallTrigger? = entries.firstOrNull { it.key == key }
    }
}
