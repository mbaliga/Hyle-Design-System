package com.asystemofcells.hyle.component

import androidx.compose.ui.state.ToggleableState
import com.asystemofcells.hyle.component.HyleCheckState.CHECKED
import com.asystemofcells.hyle.component.HyleCheckState.MIXED
import com.asystemofcells.hyle.component.HyleCheckState.UNCHECKED
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleCheckboxTest {
    private val l = HyleCheckboxLogic

    @Test fun `transitions`() {
        assertEquals(CHECKED, l.next(UNCHECKED))
        assertEquals(UNCHECKED, l.next(CHECKED))
        assertEquals(CHECKED, l.next(MIXED))
    }

    @Test fun `parent state from children`() {
        assertEquals(UNCHECKED, l.parentState(emptyList()))
        assertEquals(CHECKED, l.parentState(listOf(true, true)))
        assertEquals(UNCHECKED, l.parentState(listOf(false, false)))
        assertEquals(MIXED, l.parentState(listOf(true, false, true)))
    }

    @Test fun `description words`() {
        assertEquals("checked", l.description(CHECKED))
        assertEquals("not checked", l.description(UNCHECKED))
        assertEquals("partly checked, 2 of 3", l.description(MIXED, 2, 3))
        assertEquals("partly checked", l.description(MIXED, 2, null))
    }

    @Test fun `disabled needs a reason, fallback word is flagged`() {
        assertNull(l.disabledNote(true, null))
        assertNull(l.disabledNote(true, "ignored"))
        assertEquals(HyleCheckboxLogic.Disabled("Binary file", false), l.disabledNote(false, "Binary file"))
        val missing = l.disabledNote(false, "  ")!!
        assertTrue(missing.reasonMissing)
        assertEquals("UNAVAILABLE", missing.text)
        assertFalse(l.disabledNote(false, "x")!!.reasonMissing)
    }

    @Test fun `toggleable state mapping`() {
        assertEquals(ToggleableState.Off, l.toToggleable(UNCHECKED))
        assertEquals(ToggleableState.On, l.toToggleable(CHECKED))
        assertEquals(ToggleableState.Indeterminate, l.toToggleable(MIXED))
    }

    @Test fun `touch target is 48 and pointer 32`() {
        assertEquals(48f, hyleRowHeight(HyleRowKind.CHECKBOX, HyleDensity.TOUCH).value, 0f)
        assertEquals(32f, hyleRowHeight(HyleRowKind.CHECKBOX, HyleDensity.POINTER).value, 0f)
    }
}
