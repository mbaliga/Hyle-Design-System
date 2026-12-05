package com.asystemofcells.hyle.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleSplitMathTest {
    private val eps = 1e-5f
    private fun assertRatios(expected: List<Float>, actual: List<Float>) {
        assertEquals(expected.size, actual.size)
        expected.indices.forEach { assertEquals("ratio $it", expected[it], actual[it], eps) }
    }

    @Test fun `equalise gives equal shares summing to one`() {
        assertRatios(listOf(.25f, .25f, .25f, .25f), equalise(4))
        assertEquals(1f, equalise(3).sum(), eps)
        assertTrue(equalise(0).isEmpty())
        assertTrue(equalise(-2).isEmpty())
    }

    @Test fun `normalise rescales and repairs`() {
        assertRatios(listOf(.25f, .75f), normaliseRatios(listOf(1f, 3f)))
        assertRatios(listOf(.5f, .5f), normaliseRatios(listOf(1f, -1f)))
        assertRatios(listOf(.5f, .5f), normaliseRatios(listOf(Float.NaN, 1f)))
        assertRatios(listOf(.5f, .5f), normaliseRatios(listOf(0f, 1f)))
        assertTrue(normaliseRatios(emptyList()).isEmpty())
    }

    @Test fun `at most four panes`() {
        assertTrue(canAddPane(3)); assertTrue(!canAddPane(4))
        assertTrue(!canAddPane(2, maxPanes = 2))
        assertTrue("maxPanes above the hard cap is ignored", !canAddPane(4, maxPanes = 9))
    }

    @Test fun `pane sizes subtract the dividers`() {
        val s = paneSizesPx(listOf(.5f, .5f), 1008f, 8f)
        assertEquals(listOf(500f, 500f), s)
        assertEquals(listOf(0f, 0f), paneSizesPx(listOf(.5f, .5f), 4f, 8f))
        assertTrue(paneSizesPx(emptyList(), 100f, 8f).isEmpty())
    }

    @Test fun `fits check`() {
        assertTrue(splitFits(2, 1000f, 480f, 8f))
        assertTrue(!splitFits(2, 960f, 480f, 8f))
        assertTrue(splitFits(0, 0f, 480f, 8f))
    }

    @Test fun `drag moves only the two neighbours`() {
        val r = dragDivider(listOf(.25f, .25f, .5f), 0, 100f, 1000f, 100f)
        assertRatios(listOf(.35f, .15f, .5f), r)
        assertEquals(1f, r.sum(), eps)
    }

    @Test fun `drag clamps to both minimums`() {
        val left = dragDivider(listOf(.5f, .5f), 0, -900f, 1000f, 200f)
        assertRatios(listOf(.2f, .8f), left)
        val right = dragDivider(listOf(.5f, .5f), 0, 900f, 1000f, 200f)
        assertRatios(listOf(.8f, .2f), right)
    }

    @Test fun `drag respects an inner pair only`() {
        val r = dragDivider(listOf(.1f, .4f, .4f, .1f), 1, 1000f, 1000f, 50f)
        assertEquals(.1f, r[0], eps); assertEquals(.1f, r[3], eps)
        assertEquals(.75f, r[1], eps); assertEquals(.05f, r[2], eps)
    }

    @Test fun `pair under twice the minimum pins to the midpoint`() {
        val r = dragDivider(listOf(.3f, .1f), 0, 500f, 1000f, 300f)
        assertRatios(listOf(.2f, .2f), r)
    }

    @Test fun `drag with bad input changes nothing`() {
        val base = listOf(.5f, .5f)
        assertSame(base, dragDivider(base, 1, 10f, 1000f, 10f))
        assertSame(base, dragDivider(base, -1, 10f, 1000f, 10f))
        assertSame(base, dragDivider(base, 0, Float.NaN, 1000f, 10f))
        assertSame(base, dragDivider(base, 0, 10f, 0f, 10f))
        val one = listOf(1f)
        assertSame(one, dragDivider(one, 0, 10f, 100f, 10f))
    }

    @Test fun `drag by zero is stable`() {
        assertRatios(listOf(.4f, .6f), dragDivider(listOf(.4f, .6f), 0, 0f, 1000f, 100f))
    }

    @Test fun `arrow resize is a signed drag`() {
        assertRatios(listOf(.52f, .48f), arrowResize(listOf(.5f, .5f), 0, 20f, 1000f, 100f))
        assertRatios(listOf(.48f, .52f), arrowResize(listOf(.5f, .5f), 0, -20f, 1000f, 100f))
    }

    @Test fun `side by side answers left and right only`() {
        val r = listOf(.5f, .5f)
        val o = HyleSplitOrientation.SIDE_BY_SIDE
        assertRatios(listOf(.51f, .49f), applyDividerKey(r, 0, HyleSplitKey.RIGHT, o, 1000f, 100f, 10f)!!)
        assertRatios(listOf(.49f, .51f), applyDividerKey(r, 0, HyleSplitKey.LEFT, o, 1000f, 100f, 10f)!!)
        assertNull(applyDividerKey(r, 0, HyleSplitKey.UP, o, 1000f, 100f, 10f))
        assertNull(applyDividerKey(r, 0, HyleSplitKey.DOWN, o, 1000f, 100f, 10f))
    }

    @Test fun `stacked answers up and down only`() {
        val r = listOf(.5f, .5f)
        val o = HyleSplitOrientation.STACKED
        assertRatios(listOf(.51f, .49f), applyDividerKey(r, 0, HyleSplitKey.DOWN, o, 1000f, 100f, 10f)!!)
        assertRatios(listOf(.49f, .51f), applyDividerKey(r, 0, HyleSplitKey.UP, o, 1000f, 100f, 10f)!!)
        assertNull(applyDividerKey(r, 0, HyleSplitKey.LEFT, o, 1000f, 100f, 10f))
    }

    @Test fun `shift uses the big step`() {
        val r = applyDividerKey(listOf(.5f, .5f), 0, HyleSplitKey.RIGHT, HyleSplitOrientation.SIDE_BY_SIDE, 1000f, 100f, 10f, 100f, big = true)!!
        assertRatios(listOf(.6f, .4f), r)
        val d = applyDividerKey(listOf(.5f, .5f), 0, HyleSplitKey.RIGHT, HyleSplitOrientation.SIDE_BY_SIDE, 1000f, 100f, 10f)!!
        assertRatios(listOf(.51f, .49f), d)
    }

    @Test fun `equalise key works for both orientations`() {
        for (o in HyleSplitOrientation.values()) {
            assertRatios(listOf(1f / 3, 1f / 3, 1f / 3), applyDividerKey(listOf(.6f, .3f, .1f), 0, HyleSplitKey.EQUALISE, o, 1000f, 100f, 10f)!!)
        }
    }

    @Test fun `hit area is centred and never smaller than the bar`() {
        val h = hitArea()
        assertEquals(4f, h.visibleDp); assertEquals(28f, h.hitDp); assertEquals(12f, h.outsetEach)
        val tiny = hitArea(visibleDp = 10f, hitDp = 4f)
        assertEquals(10f, tiny.hitDp); assertEquals(0f, tiny.outsetEach)
    }

    @Test fun `focus cycles and wraps`() {
        assertEquals(1, focusCycle(3, 0)); assertEquals(0, focusCycle(3, 2))
        assertEquals(2, focusCycle(3, 0, backwards = true)); assertEquals(1, focusCycle(3, 2, backwards = true))
        assertEquals(0, focusCycle(3, null)); assertEquals(2, focusCycle(3, null, backwards = true))
        assertEquals(0, focusCycle(3, 7))
        assertNull(focusCycle(0, null))
        assertEquals(0, focusCycle(1, 0))
    }

    @Test fun `divider percent and spoken text`() {
        val r = listOf(.25f, .25f, .5f)
        assertEquals(25, dividerPercent(r, 0)); assertEquals(50, dividerPercent(r, 1))
        assertEquals(0, dividerPercent(r, 2))
        assertEquals("Left pane 25 percent, right pane 25 percent", dividerSpoken(r, 0, HyleSplitOrientation.SIDE_BY_SIDE))
        assertEquals("Top pane 25 percent, bottom pane 50 percent", dividerSpoken(r, 1, HyleSplitOrientation.STACKED))
        assertEquals("", dividerSpoken(r, 5, HyleSplitOrientation.STACKED))
    }

    @Test fun `header height follows density`() {
        assertEquals(48, paneHeaderHeightDp(HyleDensity.TOUCH))
        assertEquals(40, paneHeaderHeightDp(HyleDensity.POINTER))
    }
}
