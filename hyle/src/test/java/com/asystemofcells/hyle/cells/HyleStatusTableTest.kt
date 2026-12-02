package com.asystemofcells.hyle.cells

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleStatusTableTest {
    @Test fun `nine shared statuses`() = assertEquals(9, HyleStatuses.all.size)

    @Test fun `the shipped table passes its own integrity check`() =
        assertEquals(emptyList<String>(), checkStatusTable(HyleStatuses.all))

    @Test fun `each status has a unique mark and a unique word`() {
        assertEquals(9, HyleStatuses.all.map { it.mark }.toSet().size)
        assertEquals(9, HyleStatuses.all.map { it.word }.toSet().size)
    }

    @Test fun `design words and glyphs`() {
        assertEquals(HyleMark.RUNNING_TRIANGLE, HyleStatuses.RUNNING.mark)
        assertEquals("NEEDS YOU", HyleStatuses.NEEDS_YOU.word)
        assertEquals(HyleMark.NEEDS_YOU_DASHED_RING, HyleStatuses.NEEDS_YOU.mark)
        assertEquals(HyleMark.PAUSED_BARS, HyleStatuses.PAUSED.mark)
        assertEquals(HyleStatusRole.DANGER, HyleStatuses.CONFLICT.role)
        assertEquals(HyleStatusRole.SUCCESS, HyleStatuses.ADDED.role)
        assertEquals(HyleStatusRole.NEUTRAL, HyleStatuses.PAUSED.role)
    }

    @Test fun `all words are uppercase and non-blank`() {
        for (s in HyleStatuses.all) { assertTrue(s.word.isNotBlank()); assertEquals(s.word.uppercase(), s.word) }
    }

    @Test fun `check flags shared marks, duplicates, lowercase and bad short words`() {
        val bad = listOf(
            HyleStatusSpec(HyleMark.DONE_TICK, "OK", role = HyleStatusRole.SUCCESS),
            HyleStatusSpec(HyleMark.DONE_TICK, "Fine", role = HyleStatusRole.SUCCESS),
            HyleStatusSpec(HyleMark.LOCK, "LOCKED", shortWord = "LOCKED", role = HyleStatusRole.NEUTRAL),
            HyleStatusSpec(HyleMark.RING, "RING", shortWord = "ri", role = HyleStatusRole.NEUTRAL),
            HyleStatusSpec(HyleMark.DISC, " ", role = HyleStatusRole.NEUTRAL),
        )
        val p = checkStatusTable(bad)
        assertTrue(p.any { "shared" in it })
        assertTrue(p.any { "not uppercase" in it && "Fine" in it })
        assertTrue(p.any { "not shorter" in it })
        assertTrue(p.any { "shortWord 'ri' is not uppercase" in it })
        assertTrue(p.any { "blank word" in it })
    }

    @Test fun `word with detail`() {
        assertEquals("FAILED · EXIT 2", formatWordDetail("FAILED", "EXIT 2"))
        assertEquals("DONE", formatWordDetail("DONE", null))
        assertEquals("DONE", formatWordDetail("DONE", "  "))
    }

    @Test fun `spoken text`() {
        assertEquals("failed, exit 2", statusSpoken(HyleStatuses.FAILED, "EXIT 2"))
        assertEquals("needs you", statusSpoken(HyleStatuses.NEEDS_YOU))
    }

    @Test fun `file change marks are the four supported`() {
        assertTrue(fileChangeMarkSupported(HyleMark.ADDED_PLUS))
        assertTrue(fileChangeMarkSupported(HyleMark.MODIFIED_TILDE))
        assertTrue(fileChangeMarkSupported(HyleMark.DELETED_MINUS))
        assertTrue(fileChangeMarkSupported(HyleMark.CONFLICT_BOLT))
        for (m in HyleMark.values().filter { it !in HyleFileChangeMarkMetrics.SUPPORTED })
            assertFalse("$m", fileChangeMarkSupported(m))
    }

    @Test fun `file change roles match the status table`() {
        for (s in HyleStatuses.all.filter { fileChangeMarkSupported(it.mark) })
            assertEquals(s.word, s.role, fileChangeRole(s.mark))
        assertNull(fileChangeRole(HyleMark.DONE_TICK))
    }

    @Test fun `file change spoken`() {
        assertEquals("added, staged", fileChangeSpoken(HyleMark.ADDED_PLUS, true))
        assertEquals("added", fileChangeSpoken(HyleMark.ADDED_PLUS, false))
        assertEquals("conflict", fileChangeSpoken(HyleMark.CONFLICT_BOLT, false))
        assertNull(fileChangeSpoken(HyleMark.RING, true))
    }

    @Test fun `plate is 22 by 20`() {
        assertEquals(22, HyleFileChangeMarkMetrics.PLATE_W_DP)
        assertEquals(20, HyleFileChangeMarkMetrics.PLATE_H_DP)
    }
}
