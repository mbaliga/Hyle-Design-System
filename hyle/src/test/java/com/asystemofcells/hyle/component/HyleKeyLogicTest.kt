package com.asystemofcells.hyle.component

import com.asystemofcells.hyle.component.HyleKeyModifierState.LOCKED
import com.asystemofcells.hyle.component.HyleKeyModifierState.OFF
import com.asystemofcells.hyle.component.HyleKeyModifierState.STICKY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleKeyLogicTest {
    private val m = HyleModifierMachine

    @Test fun `tap cycle`() {
        assertEquals(STICKY, m.onTap(OFF))
        assertEquals(OFF, m.onTap(STICKY))
        assertEquals(OFF, m.onTap(LOCKED))
    }

    @Test fun `double tap locks, double tap on locked unlocks`() {
        assertEquals(LOCKED, m.onDoubleTap(OFF))
        assertEquals(LOCKED, m.onDoubleTap(STICKY))
        assertEquals(OFF, m.onDoubleTap(LOCKED))
    }

    @Test fun `sticky is consumed by the next non-modifier key, locked stays`() {
        assertEquals(OFF, m.afterKey(STICKY))
        assertEquals(LOCKED, m.afterKey(LOCKED))
        assertEquals(OFF, m.afterKey(OFF))
    }

    @Test fun `active and words`() {
        assertFalse(m.isActive(OFF)); assertTrue(m.isActive(STICKY)); assertTrue(m.isActive(LOCKED))
        assertNull(m.caption(OFF)); assertEquals("NEXT", m.caption(STICKY)); assertEquals("LOCK", m.caption(LOCKED))
        assertEquals("armed for next key", m.stateDescription(STICKY))
        assertEquals("locked on", m.stateDescription(LOCKED))
        assertNull(m.stateDescription(OFF))
    }

    @Test fun `double tap window`() {
        assertTrue(m.isDoubleTap(1000, 1250))
        assertTrue(m.isDoubleTap(1000, 1300))
        assertFalse(m.isDoubleTap(1000, 1301))
        assertFalse(m.isDoubleTap(null, 1000))
        assertFalse(m.isDoubleTap(2000, 1000))
    }

    @Test fun `ctrl bytes`() {
        assertEquals(1, ctrlByte('a')); assertEquals(1, ctrlByte('A'))
        assertEquals(3, ctrlByte('c')); assertEquals(26, ctrlByte('z'))
        assertEquals(27, ctrlByte('[')); assertEquals(28, ctrlByte('\\')); assertEquals(31, ctrlByte('_'))
        assertEquals(0, ctrlByte('@')); assertEquals(0, ctrlByte(' '))
        assertEquals(0x7F, ctrlByte('?'))
        assertNull(ctrlByte('1')); assertNull(ctrlByte('é'))
    }

    @Test fun `repeat timer fires after the initial delay then at the interval`() {
        var now = 0L
        val t = RepeatTimer({ now }, initialDelayMs = 400, intervalMs = 60)
        assertEquals(0, t.poll())            // not started
        t.start()
        now = 399; assertEquals(0, t.poll())
        now = 400; assertEquals(1, t.poll())
        now = 459; assertEquals(0, t.poll())
        now = 460; assertEquals(1, t.poll())
        now = 700; assertEquals(4, t.poll())  // 520,580,640,700
        t.stop()
        now = 5000; assertEquals(0, t.poll())
        assertFalse(t.running)
    }

    @Test fun `repeat timer counts are independent of poll cadence`() {
        var now = 0L
        val t = RepeatTimer({ now })
        t.start()
        var sum = 0
        while (now <= 1000) { sum += t.poll(); now += 16 }
        assertEquals(t.dueAt(now - 16), sum)
    }

    @Test fun `restart resets`() {
        var now = 0L
        val t = RepeatTimer({ now })
        t.start(); now = 1000; t.poll()
        t.start(); now = 1100; assertEquals(0, t.poll())
    }

    @Test fun `sixteen keys need 768 dp`() {
        assertTrue(HyleKeyRowLogic.fitsInRow(915f, 16))
        assertFalse(HyleKeyRowLogic.fitsInRow(412f, 16))
        assertTrue(HyleKeyRowLogic.fitsInRow(768f, 16))
        assertFalse(HyleKeyRowLogic.fitsInRow(767f, 16))
        assertTrue(HyleKeyRowLogic.fitsInRow(412f, 8))
        assertTrue(HyleKeyRowLogic.fitsInRow(412f, 8, gapDp = 4f))   // 384 + 28 = 412
        assertFalse(HyleKeyRowLogic.fitsInRow(411f, 8, gapDp = 4f))
    }

    @Test fun `hardware keyboard hides the row unless revealed`() {
        assertTrue(HyleKeyRowLogic.shouldShowKeyRow(false, false))
        assertFalse(HyleKeyRowLogic.shouldShowKeyRow(true, false))
        assertTrue(HyleKeyRowLogic.shouldShowKeyRow(true, true))
    }

    @Test fun `key spoken label`() {
        assertEquals("Control", HyleKeyRowLogic.keyDescription("Control", null))
        assertEquals("Control", HyleKeyRowLogic.keyDescription("Control", OFF))
        assertEquals("Control, armed for next key", HyleKeyRowLogic.keyDescription("Control", STICKY))
        assertEquals("Control, locked on", HyleKeyRowLogic.keyDescription("Control", LOCKED))
    }
}
