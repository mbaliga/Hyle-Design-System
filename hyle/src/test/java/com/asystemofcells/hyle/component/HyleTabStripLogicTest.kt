package com.asystemofcells.hyle.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleTabStripLogicTest {
    @Test fun `max visible is 1 from font scale 1_5`() {
        assertEquals(3, maxVisibleFor(1.0f)); assertEquals(3, maxVisibleFor(1.49f))
        assertEquals(1, maxVisibleFor(1.5f)); assertEquals(1, maxVisibleFor(2.0f))
        assertEquals(2, effectiveMaxVisible(2, 1.0f)); assertEquals(1, effectiveMaxVisible(5, 2f))
        assertEquals(1, effectiveMaxVisible(0, 1f))
    }
    @Test fun `window follows active and is sticky`() {
        val w = planTabWindow(8, 5, 3, previousFirst = 0)
        assertEquals(3, w.first); assertEquals(5, w.last); assertEquals(3, w.hiddenBefore); assertEquals(2, w.hiddenAfter)
        val back = planTabWindow(8, 4, 3, previousFirst = 3)
        assertEquals(3, back.first) // still visible: no jump
    }
    @Test fun `chevron side from hidden counts`() {
        assertNull(overflowSide(planTabWindow(3, 1, 3)))
        assertEquals(HyleSide.END, overflowSide(planTabWindow(8, 0, 3)))
        assertEquals(HyleSide.START, overflowSide(planTabWindow(8, 7, 3)))
        assertEquals(HyleSide.END, overflowSide(planTabWindow(8, 4, 3, 3)))
        assertNull(overflowSide(planTabWindow(0, 0, 3)))
    }
    @Test fun `design tab widths`() {
        assertEquals(98, HyleTabMetrics.tabWidthDp(true)); assertEquals(121, HyleTabMetrics.tabWidthDp(false))
    }
    @Test fun `rail rows that fit matches the 412 dp design`() {
        // 4 sessions x 54 + pinned 192 = 408 within 412
        assertEquals(4, rowsThatFit(412f, 54f, 192f))
        assertEquals(0, rowsThatFit(100f, 54f, 192f))
        assertEquals(0, rowsThatFit(100f, 0f))
        assertEquals(3, rowsThatFit(162f, 54f))
    }
    @Test fun `cell height never below 48 and four rows is 54`() {
        assertEquals(48, tabCellMinHeightDp(1)); assertEquals(48, tabCellMinHeightDp(2))
        assertEquals(54, tabCellMinHeightDp(4)); assertTrue(tabCellMinHeightDp(0) >= 48)
    }
    @Test fun `overflow spoken text`() {
        assertEquals("3 more sessions", tabOverflowSpoken(3, "sessions", emptySet()))
        assertEquals("1 more session, includes bell", tabOverflowSpoken(1, "sessions", setOf("bell")))
        assertEquals("2 more files, includes bell, unsaved", tabOverflowSpoken(2, "files", setOf("unsaved", "bell")))
        assertEquals("99+", tabOverflowCountText(120)); assertEquals("7", tabOverflowCountText(7))
    }
    @Test fun `marker priority helper still picks active over bell over new`() {
        assertEquals("ACTIVE", pickMarker(listOf(1 to "NEW", 3 to "ACTIVE", 2 to "BELL")))
    }
    @Test fun `rail pinned height and fit`() {
        assertEquals(0, railPinnedDp(false, false)); assertEquals(48, railPinnedDp(true, false))
        assertEquals(48, railPinnedDp(false, true)); assertEquals(96, railPinnedDp(true, true))
        assertEquals(5, railRowsFit(412f, true, true)) // (412-96)/54 = 5.85, whole rows only
        assertEquals(1, railRowsFit(60f, true, true)) // never zero: the active tab must show
    }
}
