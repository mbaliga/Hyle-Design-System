package com.asystemofcells.hyle.cells

import com.asystemofcells.hyle.component.HyleFieldColorRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleButtonDecisionTest {
    private val all = buildList {
        for (s in HyleButtonStyle.values()) for (t in HyleButtonTone.values())
            for (e in listOf(true, false)) for (p in listOf(true, false)) for (f in listOf(true, false))
                add(Triple(s to t, e, p to f))
    }

    private fun d(s: HyleButtonStyle, t: HyleButtonTone, e: Boolean, p: Boolean, f: Boolean) =
        resolveHyleButton(s, t, e, p, f)

    @Test fun `matrix - FIELD disabled is always dashed with barred circle and no focus ring`() {
        for ((st, e, pf) in all) if (!e && st.first == HyleButtonStyle.FIELD) {
            val r = d(st.first, st.second, e, pf.first, pf.second)
            assertEquals(HyleButtonBorder.DASHED, r.borderStyle)
            assertEquals(HyleMark.UNAVAILABLE_BARRED_CIRCLE, r.glyph)
            assertEquals(HyleButtonLabelRole.MID, r.labelRole)
            assertFalse(r.focusRing)
        }
    }

    @Test fun `CLASSIC disabled keeps the pre-W1b look - inset, textDisabled, no glyph, no dash`() {
        for (t in HyleButtonTone.values()) for (p in listOf(true, false)) for (f in listOf(true, false)) {
            val r = d(HyleButtonStyle.CLASSIC, t, false, p, f)
            assertEquals(if (t == HyleButtonTone.TEXT) HyleButtonFill.NONE else HyleButtonFill.INSET, r.fill)
            assertEquals(HyleButtonLabelRole.DISABLED, r.labelRole)
            assertNull(r.glyph); assertNull(r.tickRole); assertFalse(r.focusRing)
            assertTrue(r.borderStyle != HyleButtonBorder.DASHED)
        }
        val prim = d(HyleButtonStyle.CLASSIC, HyleButtonTone.PRIMARY, false, false, false)
        assertEquals(HyleButtonBorder.NONE, prim.borderStyle); assertNull(prim.borderLine)
        val sec = d(HyleButtonStyle.CLASSIC, HyleButtonTone.SECONDARY, false, false, false)
        assertEquals(HyleButtonBorder.SOLID, sec.borderStyle); assertEquals(HyleButtonLine.HAIRLINE, sec.borderLine)
    }

    @Test fun `CLASSIC disabled opts in to the strong look explicitly`() {
        val r = resolveHyleButton(HyleButtonStyle.CLASSIC, HyleButtonTone.PRIMARY, false, false, false, null, strongDisabled = true)
        assertEquals(HyleButtonBorder.DASHED, r.borderStyle)
        assertEquals(HyleMark.UNAVAILABLE_BARRED_CIRCLE, r.glyph)
        assertEquals(HyleButtonLabelRole.MID, r.labelRole)
    }

    @Test fun `matrix - danger never fills`() {
        for ((st, e, pf) in all) if (st.second == HyleButtonTone.DANGER_OUTLINE) {
            val r = d(st.first, st.second, e, pf.first, pf.second)
            assertNotEquals(HyleButtonFill.ACCENT, r.fill)
            assertNotEquals(HyleButtonFill.ACCENT_PRESSED, r.fill)
            assertNotEquals(HyleButtonFill.RAISED, r.fill)
        }
    }

    @Test fun `matrix - watched always carries the ring glyph when enabled`() {
        for ((st, e, pf) in all) if (st.second == HyleButtonTone.WATCHED_OUTLINE && e) {
            val r = d(st.first, st.second, e, pf.first, pf.second)
            assertEquals(HyleMark.RING, r.glyph)
            assertEquals(HyleButtonBorder.SOLID, r.borderStyle)
            assertEquals(HyleButtonLine.WATCHED, r.borderLine)
        }
    }

    @Test fun `matrix - classic never has a tick, field always has one except text tone`() {
        for ((st, e, pf) in all) {
            val r = d(st.first, st.second, e, pf.first, pf.second)
            if (st.first == HyleButtonStyle.CLASSIC) assertNull(r.tickRole)
            else if (st.second != HyleButtonTone.TEXT || !e) { /* text enabled has none */ }
            if (st.first == HyleButtonStyle.FIELD && st.second != HyleButtonTone.TEXT) assertTrue(r.tickRole != null)
        }
    }

    @Test fun `matrix - every enabled non-text button has a non-hue channel`() {
        // border, fill or glyph differs from nothing: label word is always present; assert a visible edge or fill.
        for ((st, e, pf) in all) if (e && st.second != HyleButtonTone.TEXT) {
            val r = d(st.first, st.second, e, pf.first, pf.second)
            assertTrue(r.borderStyle != HyleButtonBorder.NONE || r.fill != HyleButtonFill.NONE)
        }
    }

    @Test fun `classic primary and secondary reproduce the shipped look`() {
        val p = d(HyleButtonStyle.CLASSIC, HyleButtonTone.PRIMARY, true, false, false)
        assertEquals(HyleButtonFill.ACCENT, p.fill); assertEquals(HyleButtonLabelRole.ON_ACCENT, p.labelRole)
        assertEquals(HyleButtonFill.ACCENT_PRESSED, d(HyleButtonStyle.CLASSIC, HyleButtonTone.PRIMARY, true, true, false).fill)
        val s = d(HyleButtonStyle.CLASSIC, HyleButtonTone.SECONDARY, true, false, false)
        assertEquals(HyleButtonFill.RAISED, s.fill); assertEquals(HyleButtonLine.HAIRLINE, s.borderLine)
        assertEquals(HyleButtonFill.INSET, d(HyleButtonStyle.CLASSIC, HyleButtonTone.SECONDARY, true, true, false).fill)
    }

    @Test fun `field tick roles by tone`() {
        fun tick(t: HyleButtonTone) = d(HyleButtonStyle.FIELD, t, true, false, false).tickRole
        assertEquals(HyleFieldColorRole.VIOLET, tick(HyleButtonTone.PRIMARY))
        assertEquals(HyleFieldColorRole.GREY, tick(HyleButtonTone.SECONDARY))
        assertEquals(HyleFieldColorRole.RED, tick(HyleButtonTone.DANGER_OUTLINE))
        assertEquals(HyleFieldColorRole.WATCHED, tick(HyleButtonTone.WATCHED_OUTLINE))
        assertNull(tick(HyleButtonTone.TEXT))
    }

    @Test fun `focus ring only when enabled and focused`() {
        assertTrue(d(HyleButtonStyle.FIELD, HyleButtonTone.PRIMARY, true, false, true).focusRing)
        assertFalse(d(HyleButtonStyle.FIELD, HyleButtonTone.PRIMARY, true, false, false).focusRing)
    }

    @Test fun `caller glyph kept when state forces none`() {
        val r = resolveHyleButton(HyleButtonStyle.FIELD, HyleButtonTone.DANGER_OUTLINE, true, false, false, HyleMark.CONFLICT_BOLT)
        assertEquals(HyleMark.CONFLICT_BOLT, r.glyph)
        val w = resolveHyleButton(HyleButtonStyle.FIELD, HyleButtonTone.WATCHED_OUTLINE, true, false, false, HyleMark.LOCK)
        assertEquals(HyleMark.RING, w.glyph)
    }

    @Test fun `label and state description use the disabled reason`() {
        assertEquals("Save", hyleButtonLabel("Save", true, "Nothing to save"))
        assertEquals("Nothing to save", hyleButtonLabel("Save", false, "Nothing to save"))
        assertEquals("Save", hyleButtonLabel("Save", false, " "))
        assertEquals("Save", hyleButtonLabel("Save", false, null))
        assertNull(hyleButtonStateDescription(true, "x"))
        assertEquals("Nothing to save", hyleButtonStateDescription(false, "Nothing to save"))
        assertNull(hyleButtonStateDescription(false, null))
    }

    @Test fun `default style and tone seed are source compatible`() {
        assertEquals(HyleButtonStyle.CLASSIC, HyleButtonStyle.values().first())
        assertEquals(5, HyleButtonTone.values().size)
    }
}
