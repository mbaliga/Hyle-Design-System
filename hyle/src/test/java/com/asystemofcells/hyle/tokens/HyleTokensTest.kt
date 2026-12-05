package com.asystemofcells.hyle.tokens

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The generated Kotlin tokens must agree with the JSON source (fontSizeMicro was truncated 9.5 to 10). */
class HyleTokensTest {
    private fun source(): String {
        // Gradle runs unit tests with the module dir (hyle/) as the working directory.
        val f = listOf(File("../tokens/typography.json"), File("tokens/typography.json")).first { it.exists() }
        return f.readText()
    }

    private fun micro(): Float {
        val m = Regex("\"micro\"\\s*:\\s*\\{\\s*\"\\\$value\"\\s*:\\s*\"([0-9.]+)\"").find(source())
        return requireNotNull(m) { "micro not found in typography.json" }.groupValues[1].toFloat()
    }

    @Test fun `exact micro size equals typography json`() =
        assertEquals(micro(), HyleTokens.Dimension.fontSizeMicroExact, 0f)

    @Test fun `Int micro is the rounded exact and the public API is unchanged`() =
        assertEquals(Math.round(HyleTokens.Dimension.fontSizeMicroExact), HyleTokens.Dimension.fontSizeMicro)

    @Test fun `exact is fractional so the Int really was lossy`() =
        assertTrue(HyleTokens.Dimension.fontSizeMicroExact != HyleTokens.Dimension.fontSizeMicro.toFloat())
}
