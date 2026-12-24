package com.tiffin.app.domain.policy

import kotlin.math.abs
import kotlin.math.round

object KitchenFormatting {
    fun formatOneDecimal(value: Double): String {
        val tenths = round(value * 10).toLong()
        val sign = if (tenths < 0L) "-" else ""
        val absolute = abs(tenths)
        return "$sign${absolute / 10}.${absolute % 10}"
    }

    fun formatRupees(amount: Int): String = "₹$amount"
}
