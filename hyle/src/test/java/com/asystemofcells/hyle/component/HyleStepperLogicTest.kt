package com.asystemofcells.hyle.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleStepperLogicTest {
    @Test fun `plain step up and down`() {
        assertEquals(13, stepValue(12, 1, 1, 30))
        assertEquals(11, stepValue(12, -1, 1, 30))
        assertEquals(15, stepValue(12, 3, 1, 30))
    }
    @Test fun `clamps at both ends so nothing is silently clamped past the stop`() {
        assertEquals(30, stepValue(30, 1, 1, 30))
        assertEquals(1, stepValue(1, -1, 1, 30))
        assertEquals(30, stepValue(29, 5, 1, 30))
    }
    @Test fun `step size scales the move`() {
        assertEquals(350_000, stepValue(300_000, 1, 50_000, 1_000_000, 50_000))
        assertEquals(250_000, stepValue(300_000, -1, 50_000, 1_000_000, 50_000))
    }
    @Test fun `off grid snaps in the direction of travel`() {
        // grid anchored at 0, step 10
        assertEquals(20, stepValue(15, 1, 0, 100, 10))
        assertEquals(10, stepValue(15, -1, 0, 100, 10))
        assertEquals(30, stepValue(15, 2, 0, 100, 10))
        assertEquals(0, stepValue(15, -2, 0, 100, 10))
    }
    @Test fun `grid is anchored at min`() {
        assertEquals(7, stepValue(2, 1, 2, 100, 5)) // 2, 7, 12 ...
        assertEquals(7, stepValue(4, 1, 2, 100, 5))
    }
    @Test fun `max off the grid is reachable and leavable`() {
        assertEquals(25, stepValue(20, 1, 0, 25, 10))
        assertEquals(20, stepValue(25, -1, 0, 25, 10))
    }
    @Test fun `current outside the range is clamped first`() {
        assertEquals(30, stepValue(99, 0, 1, 30))
        assertEquals(1, stepValue(-5, 0, 1, 30))
        assertEquals(2, stepValue(-5, 1, 1, 30))
    }
    @Test fun `no overflow with huge values`() {
        assertEquals(Int.MAX_VALUE, stepValue(Int.MAX_VALUE - 1, 5, 0, Int.MAX_VALUE, Int.MAX_VALUE))
        assertEquals(Int.MAX_VALUE, stepValue(0, Int.MAX_VALUE, 0, Int.MAX_VALUE, 1000))
    }
    @Test fun `bad arguments fail fast`() {
        assertThrows(IllegalArgumentException::class.java) { stepValue(1, 1, 0, 10, 0) }
        assertThrows(IllegalArgumentException::class.java) { stepValue(1, 1, 5, 4, 1) }
    }
    @Test fun `ladder index clamps`() {
        assertEquals(2, stepIndex(1, 1, 5)); assertEquals(0, stepIndex(0, -1, 5)); assertEquals(4, stepIndex(4, 1, 5))
        assertEquals(4, stepIndex(9, 0, 5)); assertEquals(0, stepIndex(0, 1, 0))
    }
    @Test fun `ladder stepping matches the code text ladder`() {
        val ladder = HyleCodeTextSize.LADDER
        var i = ladder.indexOf(HyleCodeTextSize.DEFAULT)
        i = stepIndex(i, 1, ladder.size)
        assertEquals(HyleCodeTextSize.step(HyleCodeTextSize.DEFAULT, 1), ladder[i])
        assertEquals(ladder.first(), ladder[stepIndex(0, -3, ladder.size)])
    }
    @Test fun `edges and the word that explains a dead button`() {
        assertEquals("MIN", stepperEdgeWord(stepperEdges(1, 1, 30)))
        assertEquals("MAX", stepperEdgeWord(stepperEdges(30, 1, 30)))
        assertNull(stepperEdgeWord(stepperEdges(12, 1, 30)))
        assertEquals("FIXED", stepperEdgeWord(stepperEdges(5, 5, 5)))
        assertEquals("MIN", stepperEdgeWord(ladderEdges(0, 5)))
        assertEquals("MAX", stepperEdgeWord(ladderEdges(4, 5)))
        assertTrue(ladderEdges(2, 5).canLower && ladderEdges(2, 5).canRaise)
        assertFalse(stepperEdges(1, 1, 30).canLower)
    }
    @Test fun `spoken names`() {
        assertEquals("Raise tokens limit", stepperButtonSpoken("tokens limit", true))
        assertEquals("Lower tokens limit", stepperButtonSpoken("tokens limit", false))
    }
    @Test fun `key deltas`() {
        assertEquals(1, stepperKeyDelta(HyleStepperKey.UP)); assertEquals(-1, stepperKeyDelta(HyleStepperKey.DOWN))
        assertEquals(10, stepperKeyDelta(HyleStepperKey.PAGE_UP)); assertEquals(-5, stepperKeyDelta(HyleStepperKey.PAGE_DOWN, 5))
        assertEquals(0, stepperKeyDelta(HyleStepperKey.HOME))
    }
    @Test fun `cells are 48 touch and 32 docked`() {
        assertEquals(48, stepperCellDp(HyleDensity.TOUCH)); assertEquals(32, stepperCellDp(HyleDensity.POINTER))
    }
    @Test fun `focus words name the focused button`() {
        assertEquals("RAISE", stepperFocusWord(true)); assertEquals("LOWER", stepperFocusWord(false))
    }
}
