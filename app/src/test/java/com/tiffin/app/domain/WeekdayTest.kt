package com.tiffin.app.domain

import com.tiffin.app.domain.model.Weekday
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class WeekdayTest {

    @Test
    fun `maps monday through sunday in order`() {
        val start = LocalDate.of(2026, 12, 21)

        val mapped = (0L..6L).map { offset -> Weekday.from(start.plusDays(offset)) }

        assertEquals(
            listOf(
                Weekday.MONDAY,
                Weekday.TUESDAY,
                Weekday.WEDNESDAY,
                Weekday.THURSDAY,
                Weekday.FRIDAY,
                Weekday.SATURDAY,
                Weekday.SUNDAY,
            ),
            mapped,
        )
    }

    @Test
    fun `thursday maps correctly for the assignment date`() {
        assertEquals(Weekday.THURSDAY, Weekday.from(LocalDate.of(2026, 12, 24)))
    }
}
