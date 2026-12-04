package com.asystemofcells.hyle.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleNameRowLogicTest {
    private val validate: (String) -> HyleNameError? = { if (it == "taken.kt") HyleNameError("NAME EXISTS") else if ('/' in it) HyleNameError("ILLEGAL PATH") else null }
    private fun reduce(s: HyleNameRowState, e: HyleNameRowEvent) = reduceNameRow(s, e, validate)

    @Test fun `blank start has no error and cannot commit`() {
        val s = initialNameRowState("", validate); assertNull(s.error); assertFalse(s.canCommit)
        assertEquals(s.copy(), reduce(s, HyleNameRowEvent.Commit))
    }
    @Test fun `typing a valid name enables commit`() { assertTrue(reduce(initialNameRowState("", validate), HyleNameRowEvent.Edit("Moon.kt")).canCommit) }
    @Test fun `error disables commit and commit is a no-op`() {
        val s = reduce(initialNameRowState("", validate), HyleNameRowEvent.Edit("taken.kt"))
        assertEquals(HyleNameRowPhase.ERROR, s.phase); assertEquals("NAME EXISTS", s.error?.message); assertFalse(s.canCommit)
        assertEquals(HyleNameRowPhase.ERROR, reduce(s, HyleNameRowEvent.Commit).phase)
    }
    @Test fun `fixing the name clears the error`() {
        val s = reduce(reduce(initialNameRowState("", validate), HyleNameRowEvent.Edit("a/b")), HyleNameRowEvent.Edit("ab"))
        assertEquals(HyleNameRowPhase.EDITING, s.phase); assertNull(s.error)
    }
    @Test fun `commit goes to committing and locks edits`() {
        val c = reduce(reduce(initialNameRowState("", validate), HyleNameRowEvent.Edit("Moon.kt")), HyleNameRowEvent.Commit)
        assertEquals(HyleNameRowPhase.COMMITTING, c.phase)
        assertEquals(c, reduce(c, HyleNameRowEvent.Edit("x"))); assertEquals(c, reduce(c, HyleNameRowEvent.Cancel))
    }
    @Test fun `host rejection returns to error`() {
        val c = reduce(reduce(initialNameRowState("", validate), HyleNameRowEvent.Edit("Moon.kt")), HyleNameRowEvent.Commit)
        val r = reduce(c, HyleNameRowEvent.Rejected(HyleNameError("DISK FULL")))
        assertEquals(HyleNameRowPhase.ERROR, r.phase); assertEquals("DISK FULL", r.error?.message)
        assertEquals(HyleNameRowPhase.EDITING, reduce(r, HyleNameRowEvent.Edit("Moon2.kt")).phase)
    }
    @Test fun `cancel while editing`() { assertEquals(HyleNameRowPhase.CANCELLED, reduce(initialNameRowState("a", validate), HyleNameRowEvent.Cancel).phase) }
    @Test fun `rejection outside committing is ignored`() {
        val s = initialNameRowState("a", validate); assertEquals(s, reduce(s, HyleNameRowEvent.Rejected(HyleNameError("x"))))
    }
    @Test fun `initial name is validated`() { assertEquals(HyleNameRowPhase.ERROR, initialNameRowState("taken.kt", validate).phase) }
    @Test fun `labels`() {
        val l = nameRowLabels("file", "src/tide", "Moon.kt")
        assertEquals("New file name in src/tide", l.field); assertEquals("Create file Moon.kt", l.confirm); assertEquals("Cancel new file", l.cancel)
        assertEquals("Create folder", nameRowLabels("folder", "", " ").confirm); assertEquals("New folder name", nameRowLabels("folder", "", "").field)
    }
    @Test fun `two equal rejections in a row both land`() {
        val err = HyleNameError("NAME EXISTS ON DISK")
        var s = reduce(initialNameRowState("", validate), HyleNameRowEvent.Edit("Moon.kt"))
        s = reduce(s, HyleNameRowEvent.Commit); assertEquals(HyleNameRowPhase.COMMITTING, s.phase)
        s = reduce(s, HyleNameRowEvent.Rejected(err)); assertEquals(HyleNameRowPhase.ERROR, s.phase)
        s = reduce(s, HyleNameRowEvent.Edit("Moon2.kt")); s = reduce(s, HyleNameRowEvent.Commit)
        assertEquals(HyleNameRowPhase.COMMITTING, s.phase)
        s = reduce(s, HyleNameRowEvent.Rejected(HyleNameError("NAME EXISTS ON DISK")))
        assertEquals(HyleNameRowPhase.ERROR, s.phase); assertEquals(err, s.error)
    }
}
