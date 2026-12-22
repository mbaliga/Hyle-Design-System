package com.asystemofcells.hyle.cells

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.PathParser
import com.asystemofcells.hyle.theme.contrastRatio
import com.asystemofcells.hyle.theme.darkHyleColors
import com.asystemofcells.hyle.theme.lightHyleColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleActionsTest {

    private fun paint(tone: HylePillTone, dark: Boolean, enabled: Boolean = true, pressed: Boolean = false): HylePillPaint {
        val c = if (dark) darkHyleColors() else lightHyleColors()
        return resolveHylePill(tone, enabled, pressed, c.violet, c.violetPressed, c.raised, c.inset, c.textHigh, c.textDisabled, c.error)
    }

    @Test fun `a filled pill's label always reads on its fill`() {
        for (dark in listOf(true, false)) for (pressed in listOf(true, false)) {
            val p = paint(HylePillTone.PRIMARY, dark, pressed = pressed)
            assertTrue("dark=$dark pressed=$pressed ${contrastRatio(p.label, p.fill)}", contrastRatio(p.label, p.fill) >= 4.5f)
        }
    }

    @Test fun `a disabled pill never keeps the accent`() {
        for (tone in HylePillTone.entries) {
            val p = paint(tone, dark = true, enabled = false)
            assertEquals(darkHyleColors().textDisabled, p.label)
            assertTrue(p.fill != darkHyleColors().violet)
        }
    }

    @Test fun `text tones have no fill until pressed`() {
        assertEquals(Color.Transparent, paint(HylePillTone.TEXT, true).fill)
        assertEquals(Color.Transparent, paint(HylePillTone.DANGER, true).fill)
        assertTrue(paint(HylePillTone.TEXT, true, pressed = true).fill != Color.Transparent)
    }

    @Test fun `every glyph parses into a drawable path`() {
        for (g in HyleGlyph.entries) assertTrue(g.name, PathParser().parsePathString(g.path).toNodes().size >= 2)
    }
}
