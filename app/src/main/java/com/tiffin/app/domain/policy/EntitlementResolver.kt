package com.tiffin.app.domain.policy

import com.tiffin.app.domain.model.Entitlement
import java.time.Duration
import java.time.Instant

data class EntitlementResolution(
    val entitlement: Entitlement,
    val shouldPersistActivation: Boolean,
)

object EntitlementResolver {
    val TRIAL_DURATION: Duration = Duration.ofHours(24)

    fun resolve(
        trialStartedAt: Instant?,
        paidActivatedAt: Instant?,
        now: Instant,
    ): EntitlementResolution = when {
        paidActivatedAt != null -> EntitlementResolution(
            entitlement = Entitlement.Paid(activatedAt = paidActivatedAt),
            shouldPersistActivation = false,
        )

        trialStartedAt == null -> EntitlementResolution(
            entitlement = Entitlement.Free,
            shouldPersistActivation = false,
        )

        else -> {
            val endsAt = trialStartedAt.plus(TRIAL_DURATION)
            if (now.isBefore(endsAt)) {
                EntitlementResolution(
                    entitlement = Entitlement.Trial(startedAt = trialStartedAt, endsAt = endsAt),
                    shouldPersistActivation = false,
                )
            } else {
                EntitlementResolution(
                    entitlement = Entitlement.Paid(activatedAt = endsAt),
                    shouldPersistActivation = true,
                )
            }
        }
    }
}
