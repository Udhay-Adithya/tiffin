package com.tiffin.app.domain

import com.tiffin.app.domain.policy.KitchenFormatting
import org.junit.Assert.assertEquals
import org.junit.Test

class KitchenFormattingTest {

    @Test
    fun `rating formats with exactly one decimal`() {
        assertEquals("4.0", KitchenFormatting.formatOneDecimal(4.0))
        assertEquals("4.6", KitchenFormatting.formatOneDecimal(4.6))
        assertEquals("4.8", KitchenFormatting.formatOneDecimal(4.75))
        assertEquals("0.0", KitchenFormatting.formatOneDecimal(0.0))
        assertEquals("1.2", KitchenFormatting.formatOneDecimal(1.24))
        assertEquals("1.3", KitchenFormatting.formatOneDecimal(1.26))
    }

    @Test
    fun `negative values keep their sign`() {
        assertEquals("-1.5", KitchenFormatting.formatOneDecimal(-1.5))
    }

    @Test
    fun `rupees format with the rupee symbol and whole number`() {
        assertEquals("₹95", KitchenFormatting.formatRupees(95))
        assertEquals("₹170", KitchenFormatting.formatRupees(170))
    }
}
