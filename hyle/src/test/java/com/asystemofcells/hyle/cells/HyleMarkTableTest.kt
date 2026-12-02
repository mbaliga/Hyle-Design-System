package com.asystemofcells.hyle.cells

import com.asystemofcells.hyle.Glyph
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleMarkTableTest {
    private val all = HyleMark.values().toList()

    /**
     * Pairs the designs deliberately let share a silhouette. The designs' list was cut off in the
     * plan (owner question Q3), so this is EMPTY: any pair that is not distinct is a failure to
     * explain, not a thing to hide.
     */
    private val declaredShares: Set<Set<HyleMark>> = emptySet()

    @Test fun `every mark has a non-empty shape`() {
        for (m in all) assertTrue("$m empty", MarkShapes.of(m).isNotEmpty())
    }

    @Test fun `every mark inks a sensible share of its box`() {
        for (m in all) {
            val on = MarkShapes.coverage(m).count { it }
            assertTrue("$m covers $on cells", on in 12..260)
        }
    }

    @Test fun `all shape points stay inside the 10 unit box`() {
        for (m in all) for (p in MarkShapes.of(m)) {
            val pts = when (p) {
                is MarkPrim.Stroke -> p.pts
                is MarkPrim.Fill -> p.pts
                is MarkPrim.Disc -> listOf((p.cx - p.r) to (p.cy - p.r), (p.cx + p.r) to (p.cy + p.r))
                is MarkPrim.Ring -> listOf((p.cx - p.r) to (p.cy - p.r), (p.cx + p.r) to (p.cy + p.r))
            }
            for ((x, y) in pts) assertTrue("$m ($x,$y)", x in 0f..10f && y in 0f..10f)
        }
    }

    @Test fun `no two marks share a silhouette`() {
        val threshold = 14 // of 400 cells at grid 20
        val failures = mutableListOf<String>()
        for (i in all.indices) for (j in i + 1 until all.size) {
            val a = all[i]; val b = all[j]
            if (setOf(a, b) in declaredShares) continue
            val d = MarkShapes.hamming(a, b)
            if (d < threshold) failures += "$a vs $b: $d"
        }
        assertTrue("indistinct pairs: $failures", failures.isEmpty())
    }

    @Test fun `provenance glyphs map to disc and ring`() {
        assertEquals(HyleMark.DISC, HyleMark.fromProvenance(Glyph.FILLED_DISC))
        assertEquals(HyleMark.RING, HyleMark.fromProvenance(Glyph.HOLLOW_RING))
    }

    @Test fun `mark count is the planned 24`() = assertEquals(24, all.size)

    @Test fun `standard sizes`() {
        assertEquals(10f, HyleMarkSize.SMALL.value, 0f)
        assertEquals(14f, HyleMarkSize.MEDIUM.value, 0f)
        assertEquals(20f, HyleMarkSize.LARGE.value, 0f)
    }
}
