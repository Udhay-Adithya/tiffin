package com.tiffin.app.architecture

import java.io.File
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

    private fun sourceDir(relativePath: String): File {
        val fromModule = File(relativePath)
        return if (fromModule.exists()) fromModule else File("app/$relativePath")
    }
}
