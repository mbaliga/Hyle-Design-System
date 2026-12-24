package com.asystemofcells.hyle.worlds

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The battery promise, as arithmetic: what is drawn after a wake, and that it ends. */
class PacerTest {
    private fun framesToPark(p: Pacer, motion: Motion, fps: Int, limitS: Int = 120): Int {
        var n = 0
        while (!p.parked && n < fps * limitS) { p.step(1f / fps, motion); n++ }
        return n
    }

    @Test fun `calm comes to rest within fifteen seconds of a wake`() {
        val p = Pacer().apply { restart(fade = true) }
        val n = framesToPark(p, Motion.CALM, 20)
        assertTrue("parked", p.parked)
        assertTrue("took ${n / 20f}s", n in 20 * 9..20 * 15)
    }

    @Test fun `still draws for under three seconds and never moves the clock`() {
        val p = Pacer().apply { restart(fade = true) }
        var n = 0; var moved = 0f
        while (!p.parked && n < 1000) { moved += p.step(1f / 20, Motion.STILL).rate; n++ }
        assertTrue(p.parked)
        assertEquals(0f, moved, 0f)
        assertTrue("took ${n / 20f}s", n < 60)
    }

    @Test fun `always never parks`() {
        val p = Pacer().apply { restart(fade = false) }
        framesToPark(p, Motion.DRIFT, 20, limitS = 60)
        assertFalse(p.parked)
    }

    @Test fun `a swipe wakes a parked world, and it parks again`() {
        val p = Pacer().apply { restart(fade = false) }
        framesToPark(p, Motion.CALM, 20)
        p.panning(0.5f)
        assertFalse(p.parked)
        assertTrue("pan trusts the new frame", p.step(0.05f, Motion.CALM).blend >= 0.4f)
        p.panning(0f)
        framesToPark(p, Motion.CALM, 20)
        assertTrue(p.parked)
    }

    @Test fun `the first frame after a restart replaces everything`() {
        val p = Pacer().apply { restart(fade = true) }
        assertEquals(1f, p.step(0.05f, Motion.CALM).blend, 0f)
        assertEquals(0.5f, p.step(0.05f, Motion.CALM).blend, 1e-6f)
    }

    @Test fun `motion eases, it never jumps`() {
        val p = Pacer().apply { restart(fade = false) }
        var last = 0f
        repeat(20 * 20) {
            val r = p.step(0.05f, Motion.CALM).rate
            assertTrue("$last to $r", kotlin.math.abs(r - last) <= 0.12f)
            last = r
        }
        assertEquals(0f, last, 0f)
    }

    @Test fun `a slow chip gets fewer pixels, a fast one gets them back`() {
        val b = Budget()
        repeat(200) { b.frame(40f, 25f) }
        assertEquals(Budget.MIN, b.scale, 1e-4f)
        repeat(400) { b.frame(3f, 25f) }
        assertEquals(1f, b.scale, 1e-4f)
    }

    @Test fun `a phone that is far too slow is spared within a few frames`() {
        val b = Budget()
        // each frame costs what its area costs: 400 ms at full size
        repeat(6) { b.frame(400f * b.scale * b.scale, 25f) }
        assertEquals(Budget.MIN, b.scale, 1e-4f)
    }

    @Test fun `size settles where the frame fits`() {
        val b = Budget()
        repeat(200) { b.frame(50f * b.scale * b.scale, 25f) }
        assertTrue("${b.scale}", 50f * b.scale * b.scale in 14f..25f)
        val held = b.scale
        repeat(100) { b.frame(50f * b.scale * b.scale, 25f) }
        assertEquals(held, b.scale, 1e-4f)
    }

    @Test fun `a long frame leaves the chip free for others`() {
        assertEquals(40f, Budget.restMs(50f, 10f), 1e-3f)
        assertEquals(120f, Budget.restMs(50f, 200f), 1e-3f)
    }

    @Test fun `every world has a home palette and a shader name of its own`() {
        World.entries.forEach { assertTrue(it.home, Palette.byId(it.home) != null) }
        assertEquals(World.entries.size, World.entries.map { it.id }.toSet().size)
    }

    @Test fun `old settings still find their world and colours`() {
        assertEquals(World.BOWL, World.byOldIndex(0))
        assertEquals(World.APERTURE, World.byOldIndex(13))
        assertEquals("violet", Palette.byOldName("Hyle"))
    }
}
