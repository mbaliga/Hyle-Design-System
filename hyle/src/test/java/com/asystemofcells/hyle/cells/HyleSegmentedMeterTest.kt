package com.asystemofcells.hyle.cells

import com.asystemofcells.hyle.theme.HyleSlope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleSegmentedMeterTest {
    private val m = HyleMeterLogic

    @Test fun `small totals draw one segment per unit`() {
        assertEquals(HyleSegmentPlan(7, 3), m.planSegments(3, 7))
        assertEquals(HyleSegmentPlan(12, 12), m.planSegments(12, 12))
    }

    @Test fun `clamping`() {
        assertEquals(HyleSegmentPlan(5, 5), m.planSegments(99, 5))
        assertEquals(HyleSegmentPlan(5, 0), m.planSegments(-4, 5))
        assertEquals(HyleSegmentPlan(0, 0), m.planSegments(3, 0))
        assertEquals(HyleSegmentPlan(0, 0), m.planSegments(3, -2))
    }

    @Test fun `large totals group into 12 segments`() {
        assertEquals(HyleSegmentPlan(12, 0), m.planSegments(3, 40))   // 3 of 40: nothing fully done
        assertEquals(HyleSegmentPlan(12, 6), m.planSegments(20, 40))
        assertEquals(HyleSegmentPlan(12, 12), m.planSegments(40, 40))
    }

    @Test fun `all segments fill only when done equals total`() {
        for (total in 13..200) for (done in 0..total) {
            val p = m.planSegments(done, total)
            assertEquals(12, p.segments)
            assertEquals("$done/$total", done == total, p.filled == p.segments)
        }
    }

    @Test fun `filled never decreases as done grows`() {
        var prev = 0
        for (d in 0..97) { val f = m.planSegments(d, 97).filled; assertTrue(f >= prev); prev = f }
    }

    @Test fun `text twin`() {
        assertEquals("3 of 7 regions resolved", m.meterTwin(3, 7, "regions resolved"))
        assertEquals("7 of 7", m.meterTwin(9, 7, ""))
        assertEquals("0 of 0 files", m.meterTwin(-1, -3, "files"))
    }

    @Test fun `unknown mode shows the fixed words and never lit segments`() {
        assertEquals(HyleMeterMode.UNKNOWN, m.effectiveMode(HyleMeterMode.UNKNOWN, 5))
        assertEquals(HyleMeterMode.UNKNOWN, m.effectiveMode(HyleMeterMode.KNOWN, 0))
        assertEquals(HyleMeterMode.KNOWN, m.effectiveMode(HyleMeterMode.KNOWN, 5))
        assertEquals("AMOUNT NOT KNOWN", m.visibleText(HyleMeterMode.UNKNOWN, "ignored"))
        assertEquals("3 of 7", m.visibleText(HyleMeterMode.KNOWN, "3 of 7"))
    }

    @Test fun `stripes lean at the shared slope and cover the area`() {
        val s = m.stripes(100f, 10f, 8f)
        assertTrue(s.isNotEmpty())
        for (x in s) {
            assertEquals(0f, x.y0, 0f); assertEquals(10f, x.y1, 0f)
            assertEquals(10f * HyleSlope.SHARED, x.x0 - x.x1, 1e-4f)
        }
        // first stripe starts left of the area, last reaches past the width at both ends
        assertTrue(s.first().x1 <= 0f && s.first().x0 <= 2f + 0.001f)
        assertTrue(s.last().x1 >= 100f && s.last().x0 >= 100f)
        // even spacing
        for (i in 1 until s.size) assertEquals(8f, s[i].x1 - s[i - 1].x1, 1e-4f)
    }

    @Test fun `stripes degenerate input`() {
        assertTrue(m.stripes(0f, 10f, 8f).isEmpty())
        assertTrue(m.stripes(10f, 10f, 0f).isEmpty())
    }
}
