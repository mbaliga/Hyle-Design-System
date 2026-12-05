package com.asystemofcells.hyle.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleWrapGutterTest {
    @Test fun `no wrapping means no continuation rows`() {
        assertTrue(continuationRows(3, listOf(1, 1, 1)).isEmpty())
    }
    @Test fun `a wrapped line marks its extra rows`() {
        // line0: 1 row (0), line1: 3 rows (1,2,3), line2: 2 rows (4,5)
        assertEquals(listOf(2, 3, 5), continuationRows(3, listOf(1, 3, 2)))
    }
    @Test fun `empty lines and zero counts still take one row`() {
        assertEquals(3, visualRowCount(3, listOf(0, 1, -4)))
        assertTrue(continuationRows(3, listOf(0, 1, -4)).isEmpty())
    }
    @Test fun `missing counts are single rows and extras are ignored`() {
        assertEquals(listOf(1), continuationRows(2, listOf(2)))
        assertEquals(2, visualRowCount(2, listOf(1, 1, 9, 9)))
    }
    @Test fun `no lines no rows`() {
        assertTrue(wrapGutterRows(0, emptyList()).isEmpty())
        assertEquals(0, visualRowCount(-1, emptyList()))
    }
    @Test fun `rows carry numbers only on the first row of a line`() {
        val rows = wrapGutterRows(2, listOf(2, 1), firstLineNumber = 40)
        assertEquals(3, rows.size)
        assertEquals(HyleGutterRow(0, 0, false, 40), rows[0])
        assertEquals(HyleGutterRow(1, 0, true, null), rows[1])
        assertEquals(HyleGutterRow(2, 1, false, 41), rows[2])
    }
    @Test fun `continuation rows agree with gutter rows`() {
        val counts = listOf(1, 4, 1, 2, 3)
        val fromRows = wrapGutterRows(5, counts).filter { it.continuation }.map { it.visualRow }
        assertEquals(fromRows, continuationRows(5, counts))
        assertFalse(wrapGutterRows(5, counts).first().continuation)
    }
    @Test fun `digits never fall under two`() {
        assertEquals(2, gutterDigits(0)); assertEquals(2, gutterDigits(9)); assertEquals(2, gutterDigits(99))
        assertEquals(3, gutterDigits(100)); assertEquals(5, gutterDigits(12345))
    }
    @Test fun `width grows with digits and size`() {
        assertTrue(gutterWidthDp(3, 12f) > gutterWidthDp(2, 12f))
        assertTrue(gutterWidthDp(2, 14f) > gutterWidthDp(2, 12f))
        assertEquals(2 * 10f * 0.6f + 14f + 16f, gutterWidthDp(2, 10f), 1e-4f)
    }
    @Test fun `spoken summary counts lines and wrapped rows`() {
        assertEquals("Line numbers, 3 lines", wrapGutterSpoken(wrapGutterRows(3, emptyList())))
        assertEquals("Line numbers, 2 lines, 2 wrapped rows", wrapGutterSpoken(wrapGutterRows(2, listOf(2, 2))))
    }
}
