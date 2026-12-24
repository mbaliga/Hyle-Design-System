package com.asystemofcells.hyle.cells

import androidx.compose.ui.graphics.Color
import com.asystemofcells.hyle.theme.HyleColors
import com.asystemofcells.hyle.theme.HyleSpecies
import com.asystemofcells.hyle.theme.HyleTheme
import com.asystemofcells.hyle.theme.HyleVerdict
import com.asystemofcells.hyle.theme.contrastRatio
import com.asystemofcells.hyle.theme.darkHyleColors
import com.asystemofcells.hyle.theme.darkHyleRoles
import com.asystemofcells.hyle.theme.lightHyleColors
import com.asystemofcells.hyle.theme.lightHyleRoles
import com.asystemofcells.hyle.theme.wear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleCellsTest {

    private val accents = listOf(0xFF8E7BFF, 0xFFCCEC75, 0xFFFF5C20, 0xFF3ED4FF, 0xFF111111, 0xFFFFFFFF, 0xFF7A0000, 0xFF808080, 0xFF0033FF).map { Color(it) }
    private fun each(check: (String, HyleColors, CellPaint) -> Unit) = accents.forEach { a ->
        darkHyleColors(a).let { check("dark $a", it, cellPaint(it, darkHyleRoles())) }
        lightHyleColors(a).let { check("light $a", it, cellPaint(it, lightHyleRoles())) }
    }

    @Test fun `the name in a chosen cell reads on any accent`() = each { who, _, p ->
        assertTrue("$who ${contrastRatio(p.ground, p.accentInk)}", contrastRatio(p.ground, p.accentInk) >= 4.5f)
    }

    @Test fun `the name on a primary button reads from its lit edge to its shaded one`() = each { who, _, p ->
        for (f in listOf(p.lit, p.accent, p.shade)) assertTrue("$who ${contrastRatio(p.onAccent, f)}", contrastRatio(p.onAccent, f) >= 4.5f)
    }

    @Test fun `a worn theme reads, and Hyle's own changes nothing`() {
        for (dark in listOf(true, false)) {
            val own = (HyleTheme.HYLE.grow() as HyleVerdict.Grown).wear(dark)
            assertEquals(if (dark) darkHyleColors() else lightHyleColors(), own.colors)
            assertEquals(cellPaint(own.colors, own.roles), cellPaint(own.colors, own.roles, own.body))
            for ((species, accent, matter) in listOf(Triple(HyleSpecies.INSTRUMENT, "#ffa500", "#2f8aa8"), Triple(HyleSpecies.PAPER, "#742253", "#b98a4e"), Triple(HyleSpecies.GLASS, "#ff5db5", "#7b2fa8"))) {
                val w = (HyleTheme("T", species, accent, matter).grow() as HyleVerdict.Grown).wear(dark)
                val p = cellPaint(w.colors, w.roles, w.body)
                for ((a, b) in listOf(p.ground to p.accentInk, p.onAccent to p.lit, p.onAccent to p.accent, p.onAccent to p.shade, w.colors.textHigh to p.ground, w.colors.textMid to p.ground, w.colors.onViolet to w.colors.violet)) {
                    assertTrue("$species dark=$dark $a on $b ${contrastRatio(a, b)}", contrastRatio(a, b) >= 4.4f)
                }
            }
        }
    }

    @Test fun `every act leaves room for its own shape`() {
        for (a in HyleAct.entries) for (light in listOf(true, false)) {
            val (start, end) = actPadding(a, light)
            assertTrue("$a", start >= 0.3f && end >= 0.3f)
        }
        // The name never runs into the disc, the hollow or the bite.
        for (a in listOf(HyleAct.JOIN, HyleAct.KEEP, HyleAct.REMOVE)) assertTrue(actPadding(a, false).second > 0.6f)
    }

    @Test fun `a press on the sky is always by hand and always the other one`() {
        for (m in HyleThemeMode.entries) for (sys in listOf(true, false)) {
            val next = m.pressed(sys)
            assertTrue(next != HyleThemeMode.AUTO)
            assertEquals(!m.isDark(sys), next.isDark(sys))
        }
    }

    @Test fun `letting go of Auto keeps what the phone chose`() {
        for (sys in listOf(true, false)) {
            assertEquals(sys, HyleThemeMode.AUTO.autoPressed(sys).isDark(sys))
            assertEquals(HyleThemeMode.AUTO, HyleThemeMode.LIGHT.autoPressed(sys))
        }
        assertFalse(HyleThemeMode.LIGHT.isDark(true))
    }
}
