package com.tiffin.app.domain.policy

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatterBuilder
import java.time.format.TextStyle
import java.time.temporal.ChronoField
import java.util.Locale

object NamedDateFormatter {
    private val AM_PM_LABELS: Map<Long, String> = mapOf(0L to "AM", 1L to "PM")

    fun format(instant: Instant, zone: ZoneId, locale: Locale): String {
        val formatter = DateTimeFormatterBuilder()
            .appendPattern("EEE, d MMM yyyy 'at' h:mm ")
            .appendText(ChronoField.AMPM_OF_DAY, AM_PM_LABELS)
            .appendLiteral(' ')
            .appendZoneText(TextStyle.SHORT)
            .toFormatter(locale)
            .withZone(zone)
        return formatter.format(instant)
    }
}
