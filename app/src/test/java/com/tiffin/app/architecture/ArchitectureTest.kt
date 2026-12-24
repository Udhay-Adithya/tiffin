package com.tiffin.app.architecture

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchitectureTest {

    @Test
    fun `domain layer has zero android or androidx imports`() {
        val domainDir = sourceDir("src/main/java/com/tiffin/app/domain")
        val files = domainDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

        assertTrue("expected domain Kotlin files", files.isNotEmpty())

        val forbidden = Regex("""^\s*import\s+(android|androidx)\.""", RegexOption.MULTILINE)
        val offenders = files.mapNotNull { file ->
            val match = forbidden.find(file.readText())
            if (match == null) null else "${file.name}: ${match.value.trim()}"
        }

        assertTrue("domain must stay pure Kotlin/JVM but found: $offenders", offenders.isEmpty())
    }

    @Test
    fun `analytics file declares one interface a sealed event class and a logcat implementation`() {
        val analyticsFile = sourceDir("src/main/java/com/tiffin/app/analytics/Analytics.kt")
        val source = analyticsFile.readText()

        val interfaceCount = Regex("""^\s*(?:internal\s+|public\s+)?interface\s+\w+""", RegexOption.MULTILINE)
            .findAll(source)
            .count()
        assertEquals(1, interfaceCount)
        assertTrue(source.contains("sealed class AnalyticsEvent"))
        assertTrue(source.contains("class LogcatAnalytics"))
        assertTrue(source.contains("\"app_opened\""))
        assertTrue(source.contains("\"kitchen_detail_viewed\""))
        assertTrue(source.contains("\"paywall_shown\""))
        assertTrue(source.contains("\"purchase_completed\""))
    }

    private fun sourceDir(relativePath: String): File {
        val fromModule = File(relativePath)
        return if (fromModule.exists()) fromModule else File("app/$relativePath")
    }
}
