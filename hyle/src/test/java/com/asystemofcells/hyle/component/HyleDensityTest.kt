package com.asystemofcells.hyle.component

import com.asystemofcells.hyle.component.HyleDensity.POINTER
import com.asystemofcells.hyle.component.HyleDensity.TOUCH
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleDensityTest {
    @Test fun `table equals the designs numbers`() {
        assertEquals(48f, hyleRowHeight(HyleRowKind.TREE, TOUCH).value, 0f)
        assertEquals(30f, hyleRowHeight(HyleRowKind.TREE, POINTER).value, 0f)
        assertEquals(48f, hyleRowHeight(HyleRowKind.MENU, TOUCH).value, 0f)
        assertEquals(34f, hyleRowHeight(HyleRowKind.MENU, POINTER).value, 0f)
        assertEquals(72f, hyleRowHeight(HyleRowKind.SESSION_ROW, TOUCH).value, 0f)
        assertEquals(76f, hyleRowHeight(HyleRowKind.SESSION_ROW, POINTER).value, 0f)
        assertEquals(56f, hyleRowHeight(HyleRowKind.SNACKBAR_BAR, TOUCH).value, 0f)
        assertEquals(56f, hyleRowHeight(HyleRowKind.SNACKBAR_BAR, POINTER).value, 0f)
    }

    @Test fun `touch is never below 48 dp`() {
        for (k in HyleRowKind.values())
            assertTrue("$k", hyleRowHeight(k, TOUCH).value >= 48f)
    }

    @Test fun `pointer never taller than touch except the session row quirk`() {
        for (k in HyleRowKind.values()) if (k != HyleRowKind.SESSION_ROW)
            assertTrue("$k", hyleRowHeight(k, POINTER).value <= hyleRowHeight(k, TOUCH).value)
    }
}
