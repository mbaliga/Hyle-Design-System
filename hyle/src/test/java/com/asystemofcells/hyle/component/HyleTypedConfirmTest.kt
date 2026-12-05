package com.asystemofcells.hyle.component

import com.asystemofcells.hyle.cells.HyleMark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HyleTypedConfirmTest {
    @Test fun `empty`() {
        assertEquals(HyleTypedMatch.EMPTY, classifyTyped("delete", ""))
        assertEquals(HyleTypedMatch.EMPTY, classifyTyped("delete", "   "))        // trimmed
        assertEquals(HyleTypedMatch.MISMATCH, classifyTyped("delete", "   ", trim = false))
    }
    @Test fun `partial prefix`() {
        assertEquals(HyleTypedMatch.PARTIAL, classifyTyped("my-repo", "my-"))
        assertEquals(HyleTypedMatch.PARTIAL, classifyTyped("my-repo", "m"))
    }
    @Test fun `match is exact and case sensitive`() {
        assertEquals(HyleTypedMatch.MATCH, classifyTyped("my-repo", "my-repo"))
        assertEquals(HyleTypedMatch.MISMATCH, classifyTyped("my-repo", "My-repo"))
        assertEquals(HyleTypedMatch.MISMATCH, classifyTyped("my-repo", "my-rep0"))
    }
    @Test fun `longer than expected is mismatch not partial`() {
        assertEquals(HyleTypedMatch.MISMATCH, classifyTyped("3", "33"))
    }
    @Test fun `trim default accepts surrounding whitespace`() {
        assertEquals(HyleTypedMatch.MATCH, classifyTyped("3", " 3 "))
        assertEquals(HyleTypedMatch.MATCH, classifyTyped("3", "3\n"))
    }
    @Test fun `trailing space is a mismatch when trim is off`() {
        assertEquals(HyleTypedMatch.MISMATCH, classifyTyped("3", "3 ", trim = false))
        assertEquals(HyleTypedMatch.MATCH, classifyTyped("3", "3", trim = false))
        assertEquals(HyleTypedMatch.MISMATCH, classifyTyped("a b", "a b ", trim = false))
    }
    @Test fun `expected is never trimmed`() {
        assertEquals(HyleTypedMatch.MISMATCH, classifyTyped(" x", "x"))
    }
    @Test fun `unicode`() {
        assertEquals(HyleTypedMatch.MATCH, classifyTyped("dépôt 🚀", "dépôt 🚀"))
        assertEquals(HyleTypedMatch.PARTIAL, classifyTyped("dépôt 🚀", "dép"))
        // composed vs decomposed e-acute: no normalisation, so a mismatch (documented)
        assertEquals(HyleTypedMatch.MISMATCH, classifyTyped("é", "é"))
        assertEquals(HyleTypedMatch.MATCH, classifyTyped("日本", "日本"))
    }
    @Test fun `agent variant count the commits`() {
        assertEquals(HyleTypedMatch.MATCH, classifyTyped("3", "3"))
        assertEquals(HyleTypedMatch.MISMATCH, classifyTyped("3", "4"))
    }
    @Test fun `every class has a word and non-empty classes have a mark`() {
        assertEquals("MATCHES", typedConfirmWord(HyleTypedMatch.MATCH))
        assertEquals("DOES NOT MATCH", typedConfirmWord(HyleTypedMatch.MISMATCH))
        assertEquals("KEEP TYPING", typedConfirmWord(HyleTypedMatch.PARTIAL))
        assertEquals("NOT TYPED YET", typedConfirmWord(HyleTypedMatch.EMPTY))
        assertNull(typedConfirmMark(HyleTypedMatch.EMPTY))
        assertEquals(HyleMark.DONE_TICK, typedConfirmMark(HyleTypedMatch.MATCH))
        assertEquals(HyleMark.FAILED_CROSS, typedConfirmMark(HyleTypedMatch.MISMATCH))
    }
}
