package com.asystemofcells.hyle.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.asystemofcells.hyle.cells.HyleGlowKind
import com.asystemofcells.hyle.cells.HyleGlowSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

/**
 * Contrast of the role set (WCAG 2.x, the formula in AccentRamp.kt). Light values are
 * PROPOSALS: these tests are what lets the owner see which proposals hold.
 */
class HyleRolesTest {
    private val dark = darkHyleRoles()
    private val light = lightHyleRoles()

    private val darkGrounds = listOf(Color(0xFF16161A), Color(0xFF212128))
    private val lightGrounds = listOf(LInk, LSurface1, LSurface2, LSurface3Proposed)

    private fun ratio(fg: Color, bg: Color) = contrastRatio(fg.compositeOver(bg), bg)

    private fun assertAll(label: String, fg: Color, grounds: List<Color>, min: Float) =
        grounds.forEach { g ->
            val r = ratio(fg, g)
            assertTrue("$label on #${java.lang.Long.toHexString(g.value.toLong() ushr 32)}: $r < $min", r >= min)
        }

    @Test fun `dark text roles reach 4_5 on both control surfaces`() {
        assertAll("dangerText", dark.dangerText, darkGrounds, 4.5f)
        assertAll("warningText", dark.warningText, darkGrounds, 4.5f)
        assertAll("successText", dark.successText, darkGrounds, 4.5f)
        assertAll("nativeText", dark.nativeText, darkGrounds, 4.5f)
        assertAll("cloudText", dark.cloudText, darkGrounds, 4.5f)
        assertAll("inkMid", dark.inkMid, darkGrounds, 4.5f)
        assertAll("syntaxString", dark.syntaxString, darkGrounds, 4.5f)
    }

    @Test fun `dark control edge reaches 3 to 1 as a boundary`() =
        assertAll("controlEdge", dark.controlEdge, darkGrounds, 3f)

    @Test fun `dark selection ink on selection fill`() {
        val r = contrastRatio(dark.selectionInk, dark.selectionFill)
        assertTrue("selection $r < 7", r >= 7f) // design states 7.81
    }

    @Test fun `light proposed text roles reach 4_5 on all four light grounds`() {
        assertAll("dangerText", light.dangerText, lightGrounds, 4.5f)
        assertAll("warningText", light.warningText, lightGrounds, 4.5f)
        assertAll("successText", light.successText, lightGrounds, 4.5f)
        assertAll("nativeText", light.nativeText, lightGrounds, 4.5f)
        assertAll("syntaxString", light.syntaxString, lightGrounds, 4.5f)
    }

    @Test fun `light proposed control edge reaches 3 to 1 on all four light grounds`() =
        assertAll("controlEdge", light.controlEdge, lightGrounds, 3f)

    @Test fun `light cloud text passes on the three shipped grounds`() =
        assertAll("cloudText", light.cloudText, lightGrounds.take(3), 4.5f)

    /** Documented gap: LCyan on the proposed surface3 is below 4.5. Rule: never cloudText on surface3. */
    @Test fun `light cloud text on surface3 is a known gap`() {
        val r = ratio(light.cloudText, light.surface3)
        assertTrue("expected the documented sub-4.5 gap, got $r", r < 4.5f && r > 4.0f)
    }

    @Ignore("PROPOSAL FAILS: LCyan #00786A is 4.35:1 on #E4E7EC. Desired state, kept so the gap stays visible.")
    @Test fun `light cloud text on surface3 reaches 4_5`() =
        assertAll("cloudText", light.cloudText, listOf(light.surface3), 4.5f)

    @Test fun `terminal ground is dark in both themes`() {
        assertEquals(dark.terminalGround, light.terminalGround)
    }

    @Test fun `glow roles carry the spec alpha`() {
        for (k in HyleGlowKind.values()) {
            assertEquals(HyleGlowSpec.alpha(k, true), dark.glow(k).alpha, 1f / 255f)
            assertEquals(HyleGlowSpec.alpha(k, false), light.glow(k).alpha, 1f / 255f)
        }
    }

    @Test fun `existing Color kt palette is untouched by roles`() {
        assertEquals(Color(0xFF0E0F12), Ink)
        assertEquals(Color(0xFFEE322C), ErrorRed)
    }
}
