package com.asystemofcells.hyle.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class HyleToggleWordsTest {
    @Test fun `on off words`() {
        assertEquals("ON", toggleWord(true, true))
        assertEquals("OFF", toggleWord(false, true))
    }

    @Test fun `disabled reads the off word`() {
        assertEquals("OFF", toggleWord(true, false))
        assertEquals("ASK", toggleWord(true, false, HyleToggleWords.ALLOWED_ASK))
    }

    @Test fun `caller supplied words name the state`() {
        assertEquals("ALLOWED", toggleWord(true, true, HyleToggleWords.ALLOWED_ASK))
        assertEquals("LEAVE", toggleWord(false, true, HyleToggleWords.STAGE_LEAVE))
        assertEquals("APPLIED", toggleWord(true, true, HyleToggleWords.APPLIED_SKIPPED))
        assertEquals("SKIPPED", toggleWord(false, true, HyleToggleWords.APPLIED_SKIPPED))
    }

    @Test fun `the two words of a pair differ`() {
        for (w in listOf(HyleToggleWords.ON_OFF, HyleToggleWords.ALLOWED_ASK, HyleToggleWords.STAGE_LEAVE, HyleToggleWords.APPLIED_SKIPPED))
            assertNotEquals(w.on, w.off)
    }

    @Test fun `track role unchanged`() {
        assertEquals(HyleToggleTrackRole.DISABLED, resolveHyleToggleTrackRole(true, false))
        assertEquals(HyleToggleTrackRole.ON, resolveHyleToggleTrackRole(true, true))
    }

    @Test fun `option toggle description`() {
        assertEquals("Match case: on", optionToggleDescription("Match case", true))
        assertEquals("Regex: off", optionToggleDescription("Regex", false))
    }
}
