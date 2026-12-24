package com.tiffin.app.domain.policy

import com.tiffin.app.domain.model.Entitlement

object PaywallPolicy {
    const val PAYWALL_START_LAUNCH: Int = 3

    fun shouldShowLaunchPaywall(launchNumber: Int, entitlement: Entitlement): Boolean =
        launchNumber >= PAYWALL_START_LAUNCH && entitlement is Entitlement.Free
}
