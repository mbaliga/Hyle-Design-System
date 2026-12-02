package com.asystemofcells.hyle.cells

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleChoiceCardTest {
    @Test fun `unselected has no word and a hairline`() {
        val s = choiceState(false, true, null)
        assertEquals(HyleChoiceKind.UNSELECTED, s.kind); assertNull(s.word); assertNull(s.mark)
        assertEquals(HyleCardBorder(false, HyleCardLine.HAIRLINE), s.border); assertTrue(s.selectable)
    }
    @Test fun `selected has tick-in-ring, the word and an accent border`() {
        val s = choiceState(true, true, null)
        assertEquals("SELECTED", s.word); assertEquals(HyleMark.TICK_IN_RING, s.mark)
        assertEquals(HyleCardBorder(false, HyleCardLine.ACCENT), s.border)
    }
    @Test fun `disabled is dashed with lock word and reason`() {
        val s = choiceState(false, false, "No model downloaded")
        assertEquals(HyleChoiceKind.UNAVAILABLE, s.kind)
        assertEquals("NOT AVAILABLE", s.word); assertEquals(HyleMark.LOCK, s.mark)
        assertTrue(s.border.dashed); assertEquals("No model downloaded", s.reason); assertFalse(s.selectable)
    }
    @Test fun `disabled wins over selected`() {
        assertEquals(HyleChoiceKind.UNAVAILABLE, choiceState(true, false, "Offline").kind)
    }
    @Test fun `disabled without a reason fails fast`() {
        assertThrows(IllegalArgumentException::class.java) { choiceState(false, false, null) }
        assertThrows(IllegalArgumentException::class.java) { choiceState(false, false, "  ") }
    }
    @Test fun `every state has a non-hue channel`() {
        for (s in listOf(choiceState(false, true, null), choiceState(true, true, null), choiceState(false, false, "r"))) {
            // selected: word + glyph; unavailable: word + glyph + dash; unselected is the baseline
            if (s.kind != HyleChoiceKind.UNSELECTED) assertTrue(s.word != null && s.mark != null)
        }
    }
    @Test fun `spoken`() {
        assertEquals("Model, selected", choiceSpoken("Model", choiceState(true, true, null)))
        assertEquals("Model, not selected", choiceSpoken("Model", choiceState(false, true, null)))
        assertEquals("Model, not available, offline", choiceSpoken("Model", choiceState(false, false, "offline")))
    }
    @Test fun `card tone borders`() {
        assertEquals(HyleCardBorder(false, HyleCardLine.HAIRLINE), resolveHyleCardBorder(HyleCardTone.DEFAULT, false))
        assertEquals(HyleCardBorder(false, HyleCardLine.ACCENT), resolveHyleCardBorder(HyleCardTone.DEFAULT, true))
        assertEquals(HyleCardBorder(true, HyleCardLine.ACCENT), resolveHyleCardBorder(HyleCardTone.PENDING_DASHED, false))
        assertEquals(HyleCardLine.WARNING, resolveHyleCardBorder(HyleCardTone.WARNING, true).line)
        assertEquals(HyleCardLine.DANGER, resolveHyleCardBorder(HyleCardTone.DANGER, false).line)
        assertEquals(HyleCardLine.CLOUD, resolveHyleCardBorder(HyleCardTone.CLOUD, false).line)
    }
    @Test fun `only the pending tone is dashed among tones`() {
        for (t in HyleCardTone.values()) assertEquals(t == HyleCardTone.PENDING_DASHED, resolveHyleCardBorder(t, false).dashed)
    }
    @Test fun `non-default tones need a word`() {
        assertFalse(cardToneNeedsWord(HyleCardTone.DEFAULT))
        assertTrue(HyleCardTone.values().filter { it != HyleCardTone.DEFAULT }.all { cardToneNeedsWord(it) })
    }
    @Test fun `choice card min height honours the 48 dp touch rule`() { assertTrue(CHOICE_CARD_MIN_HEIGHT_DP >= 48) }
}
