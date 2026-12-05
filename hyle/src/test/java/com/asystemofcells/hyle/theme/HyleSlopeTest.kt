package com.asystemofcells.hyle.theme

import com.asystemofcells.hyle.cells.HyleSeam
import com.asystemofcells.hyle.component.HyleSlant
import org.junit.Assert.assertEquals
import org.junit.Test

class HyleSlopeTest {
    @Test fun `shared slope is the locked 0_2 HyleSlant`() {
        assertEquals(0.2f, HyleSlope.SHARED, 0f)
        assertEquals(HyleSlant, HyleSlope.SHARED, 0f)
    }

    @Test fun `run is height times slope`() {
        assertEquals(10f, HyleSlope.run(50f), 1e-5f)
        assertEquals(56f * 0.2f, HyleSlope.run(56f), 1e-5f)
        assertEquals(0f, HyleSlope.run(0f), 0f)
        assertEquals(12f, HyleSlope.run(48f, slope = 0.25f), 1e-5f)
    }

    /**
     * Q2 safe default: the shipped seam slope is NOT flipped. This pins it so that flipping
     * it later is a deliberate diff (and this test changes with it).
     */
    @Test fun `shipped seam slope stays at the Figma value until the owner flips it`() {
        assertEquals(0.2714f, HyleSeam.SLOPE, 1e-3f)
    }
}
