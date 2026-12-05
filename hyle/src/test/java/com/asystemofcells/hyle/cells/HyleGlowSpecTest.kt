package com.asystemofcells.hyle.cells

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleGlowSpecTest {
    @Test fun `alpha table from the designs`() {
        assertEquals(0.50f, HyleGlowSpec.alpha(HyleGlowKind.ACCENT, true), 0f)
        assertEquals(0.34f, HyleGlowSpec.alpha(HyleGlowKind.ACCENT, false), 0f)
        assertEquals(0.45f, HyleGlowSpec.alpha(HyleGlowKind.CLOUD, true), 0f)
        assertEquals(0.34f, HyleGlowSpec.alpha(HyleGlowKind.CLOUD, false), 0f)
        assertEquals(0.50f, HyleGlowSpec.alpha(HyleGlowKind.WARNING, true), 0f)
        assertEquals(0.32f, HyleGlowSpec.alpha(HyleGlowKind.WARNING, false), 0f)
    }

    @Test fun `light is never brighter than dark`() {
        for (k in HyleGlowKind.values())
            assertTrue(HyleGlowSpec.alpha(k, false) <= HyleGlowSpec.alpha(k, true))
    }

    @Test fun `radius is clamped to 0 to 16 dp`() {
        assertEquals(0f, HyleGlowSpec.clampRadius(-3f), 0f)
        assertEquals(5f, HyleGlowSpec.clampRadius(5f), 0f)
        assertEquals(16f, HyleGlowSpec.clampRadius(40f), 0f)
        assertEquals(0f, HyleGlowSpec.clampRadius(Float.NaN), 0f)
    }

    @Test fun `layer alphas fall off and never exceed the base`() {
        val a = HyleGlowSpec.layerAlphas(0.5f)
        assertEquals(HyleGlowSpec.LAYERS, a.size)
        for (i in 1 until a.size) assertTrue(a[i] < a[i - 1])
        assertTrue(a.all { it > 0f && it <= 0.5f })
        assertTrue(HyleGlowSpec.layerAlphas(0.5f, 0).isEmpty())
    }

    @Test fun `layer expansion reaches the radius at the outermost layer`() {
        val n = HyleGlowSpec.LAYERS
        assertEquals(12f, HyleGlowSpec.layerExpansion(12f, n - 1), 1e-5f)
        assertEquals(16f, HyleGlowSpec.layerExpansion(99f, n - 1), 1e-5f)
        assertTrue(HyleGlowSpec.layerExpansion(12f, 0) < HyleGlowSpec.layerExpansion(12f, 1))
    }

    @Test fun `status pulse is 0_72 to 1 over 2400 ms and static when reduced`() {
        assertEquals(0.72f, HyleStatusPulse.range(false).start, 0f)
        assertEquals(1.0f, HyleStatusPulse.range(false).endInclusive, 0f)
        assertEquals(2400, HyleStatusPulse.PERIOD_MS)
        val r = HyleStatusPulse.range(true)
        assertEquals(1.0f, r.start, 0f)
        assertEquals(1.0f, r.endInclusive, 0f)
    }
}
