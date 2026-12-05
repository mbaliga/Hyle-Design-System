package com.asystemofcells.hyle.component

import com.asystemofcells.hyle.tokens.HyleTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleCodeTextSizeTest {
    @Test fun `ladder is the type scale Xs to Xl`() {
        assertEquals(listOf(12, 14, 16, 18, 20), HyleCodeTextSize.LADDER)
        assertEquals(
            listOf(HyleTokens.Dimension.fontSizeXs, HyleTokens.Dimension.fontSizeSm, HyleTokens.Dimension.fontSizeMd,
                HyleTokens.Dimension.fontSizeLg, HyleTokens.Dimension.fontSizeXl),
            HyleCodeTextSize.LADDER,
        )
        assertTrue(HyleCodeTextSize.DEFAULT in HyleCodeTextSize.LADDER)
    }

    @Test fun `step moves one rung and clamps`() {
        assertEquals(16, HyleCodeTextSize.step(14, 1))
        assertEquals(12, HyleCodeTextSize.step(14, -1))
        assertEquals(12, HyleCodeTextSize.step(12, -1))
        assertEquals(20, HyleCodeTextSize.step(20, 1))
        assertEquals(20, HyleCodeTextSize.step(12, 99))
        assertEquals(12, HyleCodeTextSize.step(20, -99))
        assertEquals(14, HyleCodeTextSize.step(14, 0))
    }

    @Test fun `step from an off-ladder size snaps to the nearest rung first`() {
        assertEquals(14, HyleCodeTextSize.step(11, 1))   // 11 snaps to 12, then up one rung
        assertEquals(12, HyleCodeTextSize.step(13, 0))   // exact ties go to the smaller rung
    }

    @Test fun `pinch rounds to the nearest rung`() {
        assertEquals(14, HyleCodeTextSize.nearestFromPinch(14, 1.0f))
        assertEquals(18, HyleCodeTextSize.nearestFromPinch(14, 1.3f))   // 18.2
        assertEquals(12, HyleCodeTextSize.nearestFromPinch(14, 0.8f))   // 11.2
        assertEquals(20, HyleCodeTextSize.nearestFromPinch(16, 5f))
        assertEquals(12, HyleCodeTextSize.nearestFromPinch(16, 0.01f))
        assertEquals(14, HyleCodeTextSize.nearestFromPinch(14, Float.NaN))
        assertEquals(14, HyleCodeTextSize.nearestFromPinch(14, -2f))
    }
}

class HyleGestureGuardTest {
    private val w = 1000f

    @Test fun `commit fraction is 0_40`() = assertEquals(0.40f, HyleGestureGuard.SWIPE_COMMIT_FRACTION, 0f)

    @Test fun `min 24 dp strip applies when the inset is smaller`() {
        // density 2: 24 dp = 48 px
        assertEquals(48f, HyleGestureGuard.edgePx(insetPx = 10f, density = 2f), 0f)
        assertTrue(HyleGestureGuard.startsInsideSystemGesture(47f, w, 10f, 2f))
        assertFalse(HyleGestureGuard.startsInsideSystemGesture(48f, w, 10f, 2f))
    }

    @Test fun `inset larger than 24 dp wins`() {
        assertEquals(120f, HyleGestureGuard.edgePx(120f, 2f), 0f)
        assertTrue(HyleGestureGuard.startsInsideSystemGesture(100f, w, 120f, 2f))
        assertFalse(HyleGestureGuard.startsInsideSystemGesture(121f, w, 120f, 2f))
    }

    @Test fun `right edge is excluded symmetrically`() {
        assertTrue(HyleGestureGuard.startsInsideSystemGesture(953f, w, 10f, 2f))
        assertFalse(HyleGestureGuard.startsInsideSystemGesture(952f, w, 10f, 2f))
    }

    @Test fun `start at exact boundary is outside`() {
        assertFalse(HyleGestureGuard.startsInsideSystemGesture(48f, w, 0f, 2f))
        assertTrue(HyleGestureGuard.startsInsideSystemGesture(0f, w, 0f, 2f))
    }
}

class HyleTabWindowTest {
    @Test fun `empty strip`() =
        assertEquals(HyleTabWindow(0, -1, 0, 0), planTabWindow(0, 0, 3))

    @Test fun `fewer items than max shows all`() {
        val w = planTabWindow(2, 1, 3)
        assertEquals(HyleTabWindow(0, 1, 0, 0), w)
    }

    @Test fun `window follows the active tab forward and back`() {
        val w1 = planTabWindow(8, 5, 3)
        assertEquals(3, w1.first); assertEquals(5, w1.last)
        assertEquals(3, w1.hiddenBefore); assertEquals(2, w1.hiddenAfter)
        val w2 = planTabWindow(8, 1, 3, previousFirst = w1.first)
        assertEquals(1, w2.first); assertEquals(3, w2.last)
    }

    @Test fun `sticky when the active tab is already inside`() {
        val w = planTabWindow(8, 4, 3, previousFirst = 3)
        assertEquals(3, w.first)
    }

    @Test fun `active at both ends`() {
        val a = planTabWindow(8, 0, 3, previousFirst = 5)
        assertEquals(0, a.first); assertEquals(0, a.hiddenBefore); assertEquals(5, a.hiddenAfter)
        val z = planTabWindow(8, 7, 3)
        assertEquals(5, z.first); assertEquals(7, z.last); assertEquals(0, z.hiddenAfter)
    }

    @Test fun `max one shows only the active`() {
        val w = planTabWindow(5, 3, 1)
        assertEquals(3, w.first); assertEquals(3, w.last); assertEquals(1, w.size)
        assertEquals(3, w.hiddenBefore); assertEquals(1, w.hiddenAfter)
    }

    @Test fun `bad inputs clamp`() {
        assertEquals(1, planTabWindow(5, 2, 0).size)
        assertEquals(1, planTabWindow(5, 2, -4).size)
        assertEquals(4, planTabWindow(5, 99, 3).last)
        assertEquals(0, planTabWindow(5, -9, 3).first)
        assertEquals(0, planTabWindow(5, 0, 3, previousFirst = 99).first)
        assertEquals(2, planTabWindow(5, 2, 3, previousFirst = 99).first)
    }

    @Test fun `hidden counts always sum with the window to the total`() {
        for (n in 1..9) for (a in 0 until n) for (m in 1..5) {
            val w = planTabWindow(n, a, m)
            assertEquals(n, w.hiddenBefore + w.size + w.hiddenAfter)
            assertTrue(a in w.first..w.last)
        }
    }
}

class HyleMarkerTest {
    @Test fun `highest priority wins`() =
        assertEquals("ACTIVE", pickMarker(listOf(1 to "NEW", 3 to "ACTIVE", 2 to "BELL")))

    @Test fun `ties keep the earlier entry`() =
        assertEquals("A", pickMarker(listOf(2 to "A", 2 to "B")))

    @Test fun `empty is null`() = assertNull(pickMarker(emptyList<Pair<Int, String>>()))

    @Test fun `caller can model active suppressing bell and new`() {
        // Core's wiring: only offer BELL/NEW when not active. Here: no ACTIVE candidate means BELL beats NEW.
        assertEquals("BELL", pickMarker(listOf(1 to "NEW", 2 to "BELL")))
    }
}
