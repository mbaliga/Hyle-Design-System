package com.asystemofcells.hyle.cells

import com.asystemofcells.hyle.component.HyleDensity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleBannerLogicTest {
    private fun act(n: Int) = HyleBannerAction("A$n", {})

    @Test fun `error is assertive, others polite`() {
        assertEquals(HyleLive.ASSERTIVE, bannerLive(HyleBannerTone.ERROR))
        assertEquals(HyleLive.POLITE, bannerLive(HyleBannerTone.WARNING))
        assertEquals(HyleLive.POLITE, bannerLive(HyleBannerTone.NEUTRAL))
    }
    @Test fun `up to three actions are accepted`() {
        for (n in 0..3) assertEquals(n, checkBannerActions(List(n) { act(it) }).size)
    }
    @Test fun `a fourth action fails fast`() {
        assertThrows(IllegalArgumentException::class.java) { checkBannerActions(List(4) { act(it) }) }
    }
    @Test fun `a blank action label fails fast`() {
        assertThrows(IllegalArgumentException::class.java) { checkBannerActions(listOf(HyleBannerAction(" ", {}))) }
    }
    @Test fun `action height is 48 touch and 32 docked`() {
        assertEquals(48, bannerActionHeightDp(HyleDensity.TOUCH))
        assertEquals(32, bannerActionHeightDp(HyleDensity.POINTER))
    }
    @Test fun `actions stack on touch only`() {
        assertTrue(bannerActionsStacked(HyleDensity.TOUCH))
        assertFalse(bannerActionsStacked(HyleDensity.POINTER))
    }
    @Test fun `edge by tone`() {
        assertEquals(HyleBannerEdge.HAIRLINE, bannerEdge(HyleBannerTone.NEUTRAL))
        assertEquals(HyleBannerEdge.WARNING, bannerEdge(HyleBannerTone.WARNING))
        assertEquals(HyleBannerEdge.DANGER, bannerEdge(HyleBannerTone.ERROR))
    }
    @Test fun `spoken is status word first then the sentence`() {
        assertEquals("failed, Could not save Units.kt", bannerSpoken(HyleStatuses.FAILED, null, "Could not save Units.kt"))
        assertEquals("failed, exit 2, Build stopped", bannerSpoken(HyleStatuses.FAILED, "EXIT 2", "Build stopped"))
    }
}
