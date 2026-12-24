package com.tiffin.app.domain.policy

object PaywallCopy {
    fun disclosure(namedDate: String): String =
        "₹1 is charged now. ₹249 will be charged automatically on $namedDate, " +
            "24 hours from now, then every month until you cancel."
}
