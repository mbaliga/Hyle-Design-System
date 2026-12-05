package com.asystemofcells.hyle.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleSwipeLogicTest {
    private val geo = HyleSwipeGeometry(widthPx = 1000f, rowStartXInWindowPx = 0f, windowWidthPx = 1000f, insetPx = 0f, density = 1f, actionWidthPx = 100f)
    private val files = HyleSwipeSideConfig(2)           // end: reveal only
    private val none = HyleSwipeSideConfig(0)
    private val stage = HyleSwipeSideConfig(1, HyleSwipeCommit.OnThreshold(0.40f))

    private fun run(vararg ev: HyleSwipeEvent, start: HyleSwipeSideConfig = none, end: HyleSwipeSideConfig = files, from: HyleSwipeState = HyleSwipeState(), g: HyleSwipeGeometry = geo): HyleSwipeState {
        var s = from; for (e in ev) s = reduceSwipe(s, e, g, start, end); return s
    }
    private fun swipe(dx: Float, x: Float = 500f, start: HyleSwipeSideConfig = none, end: HyleSwipeSideConfig = files, from: HyleSwipeState = HyleSwipeState()) =
        run(HyleSwipeEvent.Down(x), HyleSwipeEvent.Move(dx), HyleSwipeEvent.Up, start = start, end = end, from = from)

    @Test fun `short drag springs back`() { assertEquals(HyleSwipePhase.REST, swipe(-60f).phase) }
    @Test fun `drag past half of reveal settles revealed`() {
        val s = swipe(-120f); assertEquals(HyleSwipePhase.REVEALED, s.phase); assertEquals(-200f, s.offsetPx, 0.01f)
    }
    @Test fun `mid drag is revealing and clamped to the reveal width`() {
        val s = run(HyleSwipeEvent.Down(500f), HyleSwipeEvent.Move(-900f)); assertEquals(HyleSwipePhase.REVEALING, s.phase); assertEquals(-200f, s.offsetPx, 0.01f)
    }
    @Test fun `reveal only never commits from a full swipe`() { assertEquals(HyleSwipePhase.REVEALED, swipe(-900f).phase) }
    @Test fun `second tap commits`() {
        val r = swipe(-150f)
        val c = run(HyleSwipeEvent.TapAction(HyleSide.END, 1), from = r)
        assertEquals(HyleSwipePhase.COMMITTED, c.phase); assertEquals(1, c.committedIndex); assertEquals(HyleSide.END, c.committedSide)
    }
    @Test fun `tap on the wrong side or index does nothing`() {
        val r = swipe(-150f)
        assertEquals(r, run(HyleSwipeEvent.TapAction(HyleSide.START, 0), from = r))
        assertEquals(r, run(HyleSwipeEvent.TapAction(HyleSide.END, 2), from = r))
        assertEquals(HyleSwipePhase.REST, run(HyleSwipeEvent.TapAction(HyleSide.END, 0)).phase)
    }
    @Test fun `close returns to rest`() { assertEquals(HyleSwipePhase.REST, run(HyleSwipeEvent.Close, from = swipe(-150f)).phase) }
    @Test fun `threshold side commits past 40 percent only`() {
        assertEquals(HyleSwipePhase.COMMITTED, swipe(401f, start = stage).phase)
        val under = swipe(399f, start = stage); assertNotCommitted(under)
        assertEquals(0, swipe(401f, start = stage).committedIndex); assertEquals(HyleSide.START, swipe(401f, start = stage).committedSide)
    }
    private fun assertNotCommitted(s: HyleSwipeState) { assertFalse(s.phase == HyleSwipePhase.COMMITTED); assertNull(s.committedIndex) }
    @Test fun `left swipe on a threshold-start row still only reveals`() { assertEquals(HyleSwipePhase.REVEALED, swipe(-900f, start = stage).phase) }
    @Test fun `direction with no actions is ignored`() { assertEquals(HyleSwipePhase.REST, swipe(300f).phase) }
    @Test fun `actions clamp to two`() {
        assertEquals(2, clampSwipeActions(5)); assertEquals(0, clampSwipeActions(-1))
        val s = run(HyleSwipeEvent.Down(500f), HyleSwipeEvent.Move(-900f), end = HyleSwipeSideConfig(5)); assertEquals(-200f, s.offsetPx, 0.01f)
    }
    @Test fun `gesture starting inside the edge strip is ignored`() {
        val g = geo.copy(insetPx = 60f)
        val s = run(HyleSwipeEvent.Down(30f), HyleSwipeEvent.Move(-150f), HyleSwipeEvent.Up, g = g)
        assertEquals(HyleSwipePhase.REST, s.phase); assertEquals(0f, s.offsetPx, 0f)
        val right = run(HyleSwipeEvent.Down(960f), HyleSwipeEvent.Move(-150f), g = g); assertTrue(right.ignored)
    }
    @Test fun `minimum edge is 24 dp even with zero inset`() {
        val g = geo.copy(insetPx = 0f, density = 2f) // 48 px
        assertTrue(run(HyleSwipeEvent.Down(40f), g = g).ignored)
        assertFalse(run(HyleSwipeEvent.Down(60f), g = g).ignored)
    }
    @Test fun `revealed row drags back closed`() {
        val r = swipe(-150f)
        assertEquals(HyleSwipePhase.REST, swipe(160f, from = r).phase)
    }
    @Test fun `row offset in window counts toward the edge test`() {
        val g = geo.copy(rowStartXInWindowPx = 950f, windowWidthPx = 1000f)
        assertTrue(run(HyleSwipeEvent.Down(40f), g = g).ignored)
    }
    @Test fun `spoken action`() { assertEquals("Rename, Station.kt", swipeActionSpoken("Rename", "Station.kt")); assertEquals("Rename", swipeActionSpoken("Rename", null)) }
    @Test fun `down x adds the reveal offset back`() {
        assertEquals(100f, swipeDownX(100f, 0f), 0f)
        assertEquals(28f, swipeDownX(100f, -72f), 0f)
        assertEquals(172f, swipeDownX(100f, 72f), 0f)
    }
}
