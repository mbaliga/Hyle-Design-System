package com.asystemofcells.hyle.cells

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleSnackbarReducerTest {
    private var undone = 0
    private val withAction = HyleSnackbarMessage(HyleMark.DONE_TICK, "DONE", "Committed e4f5a6b, 3 files", "Undo") { undone++ }
    private val plain = HyleSnackbarMessage(HyleMark.DONE_TICK, "DONE", "Copied")
    private val empty = HyleSnackbarModel()

    @Test fun `durations`() {
        assertEquals(8000L, snackbarDurationMs(true))
        assertEquals(4000L, snackbarDurationMs(false))
    }
    @Test fun `announcement`() {
        assertEquals("Committed e4f5a6b, 3 files. Undo", snackbarAnnouncement(withAction))
        assertEquals("Copied", snackbarAnnouncement(plain))
    }
    @Test fun `a label without a handler is not an action`() {
        val m = HyleSnackbarMessage(HyleMark.DONE_TICK, "DONE", "x", "Undo", null)
        assertEquals(false, m.hasAction); assertEquals("x", snackbarAnnouncement(m))
    }
    @Test fun `show sets current and bumps token`() {
        val r = reduceSnackbar(empty, SnackbarEvent.Show(plain))
        assertSame(plain, r.model.current); assertEquals(1L, r.model.token)
    }
    @Test fun `new replaces old and the old timer is stale`() {
        val a = reduceSnackbar(empty, SnackbarEvent.Show(plain)).model
        val b = reduceSnackbar(a, SnackbarEvent.Show(withAction)).model
        assertSame(withAction, b.current)
        val stale = reduceSnackbar(b, SnackbarEvent.Timeout(a.token)).model
        assertSame(withAction, stale.current)
        assertNull(reduceSnackbar(b, SnackbarEvent.Timeout(b.token)).model.current)
    }
    @Test fun `action runs once then the message is consumed`() {
        undone = 0
        val s = reduceSnackbar(empty, SnackbarEvent.Show(withAction)).model
        val r1 = reduceSnackbar(s, SnackbarEvent.ActionPressed)
        assertNull(r1.model.current)
        r1.invoke!!.invoke()
        val r2 = reduceSnackbar(r1.model, SnackbarEvent.ActionPressed)
        assertNull(r2.invoke)
        assertEquals(1, undone)
    }
    @Test fun `action press on a message without action does not invoke but dismisses`() {
        val s = reduceSnackbar(empty, SnackbarEvent.Show(plain)).model
        val r = reduceSnackbar(s, SnackbarEvent.ActionPressed)
        assertNull(r.invoke); assertNull(r.model.current)
    }
    @Test fun `timeout after action pressed is a no-op`() {
        val s = reduceSnackbar(empty, SnackbarEvent.Show(withAction)).model
        val after = reduceSnackbar(s, SnackbarEvent.ActionPressed).model
        assertNull(reduceSnackbar(after, SnackbarEvent.Timeout(s.token)).model.current)
    }
    @Test fun `dismiss and idle events`() {
        val s = reduceSnackbar(empty, SnackbarEvent.Show(plain)).model
        assertNull(reduceSnackbar(s, SnackbarEvent.Dismiss).model.current)
        assertEquals(empty, reduceSnackbar(empty, SnackbarEvent.Dismiss).model)
        assertTrue(reduceSnackbar(empty, SnackbarEvent.ActionPressed).invoke == null)
    }
    @Test fun `virtual clock - a timer fires only for the message it was started for`() {
        // Simulated scheduler: (fireAtMs, token). Show A at 0 (4000), show B at 3000 (8000 -> fires 11000).
        var m = empty; val timers = mutableListOf<Pair<Long, Long>>()
        fun show(at: Long, msg: HyleSnackbarMessage) {
            m = reduceSnackbar(m, SnackbarEvent.Show(msg)).model
            timers += (at + snackbarDurationMs(msg.hasAction)) to m.token
        }
        show(0, plain); show(3000, withAction)
        for ((_, tok) in timers.sortedBy { it.first }.filter { it.first <= 4000 }) m = reduceSnackbar(m, SnackbarEvent.Timeout(tok)).model
        assertSame(withAction, m.current)            // A's 4000 ms timer did not kill B
        for ((_, tok) in timers.filter { it.first <= 11000 }) m = reduceSnackbar(m, SnackbarEvent.Timeout(tok)).model
        assertNull(m.current)
    }
}
