package com.asystemofcells.hyle.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleMatchTextTest {
    @Test fun `adjacent indices merge into one range`() {
        assertEquals(listOf(0..2, 5..5, 7..8), matchRanges(listOf(0, 1, 2, 5, 7, 8), 10))
    }
    @Test fun `unsorted and duplicate positions are normalised`() {
        assertEquals(listOf(1..3), matchRanges(listOf(3, 1, 2, 2, 1), 10))
    }
    @Test fun `out of range positions are dropped`() {
        assertEquals(listOf(0..0, 4..4), matchRanges(listOf(-3, 0, 4, 5, 99), 5))
    }
    @Test fun `empty input and empty text give no ranges`() {
        assertTrue(matchRanges(emptyList(), 5).isEmpty())
        assertTrue(matchRanges(listOf(0), 0).isEmpty())
    }
    @Test fun `segments cover the text exactly once`() {
        val segs = matchSegments("TideTable.kt", listOf(0, 4, 5))
        assertEquals(
            listOf(
                HyleMatchSegment("T", true), HyleMatchSegment("ide", false),
                HyleMatchSegment("Ta", true), HyleMatchSegment("ble.kt", false),
            ),
            segs,
        )
        assertEquals("TideTable.kt", segs.joinToString("") { it.text })
    }
    @Test fun `match at the end and the whole text`() {
        assertEquals(listOf(HyleMatchSegment("ab", false), HyleMatchSegment("c", true)), matchSegments("abc", listOf(2)))
        assertEquals(listOf(HyleMatchSegment("abc", true)), matchSegments("abc", listOf(0, 1, 2)))
    }
    @Test fun `no match is one plain segment, empty text none`() {
        assertEquals(listOf(HyleMatchSegment("abc", false)), matchSegments("abc", emptyList()))
        assertTrue(matchSegments("", listOf(0)).isEmpty())
    }
}
