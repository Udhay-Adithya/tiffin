package com.tiffin.app.domain.model

import java.time.Instant

sealed interface Entitlement {
    val key: String
    val isEntitled: Boolean

    data object Free : Entitlement {
        override val key: String = "free"
        override val isEntitled: Boolean = false
    }

    data class Trial(
        val startedAt: Instant,
        val endsAt: Instant,
    ) : Entitlement {
        override val key: String = "trial"
        override val isEntitled: Boolean = true
    }

    data class Paid(
        val activatedAt: Instant,
    ) : Entitlement {
        override val key: String = "paid"
        override val isEntitled: Boolean = true
    }
}
