package com.asystemofcells.hyle.cells

import com.asystemofcells.hyle.Glyph
import com.asystemofcells.hyle.Provenance
import com.asystemofcells.hyle.cells.HyleProvenanceSource.CLOUD
import com.asystemofcells.hyle.cells.HyleProvenanceSource.NETWORK
import com.asystemofcells.hyle.cells.HyleProvenanceSource.ON_DEVICE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleProvenanceMarkTest {
    private val t = HyleProvenanceText

    @Test fun `full labels`() {
        assertEquals("NETWORK · SSH · WATCHED", t.label(NETWORK, "SSH", true, false))
        assertEquals("NETWORK · WATCHED", t.label(NETWORK, null, true, false))
        assertEquals("CLOUD · WATCHED", t.label(CLOUD, null, true, false))
        assertEquals("ON-DEVICE", t.label(ON_DEVICE, null, false, false))
    }

    @Test fun `on-device is never watched even if asked`() {
        assertEquals("ON-DEVICE", t.label(ON_DEVICE, null, true, false))
        assertEquals("On-device", t.spoken(ON_DEVICE, null, true))
    }

    @Test fun `unwatched off-device keeps its source word`() {
        assertEquals("NETWORK · SSH", t.label(NETWORK, "SSH", false, false))
        assertEquals("NETWORK", t.label(NETWORK, null, false, true))
    }

    @Test fun `compact`() {
        assertEquals("WATCHED", t.label(NETWORK, "SSH", true, true))
        assertEquals("ON-DEVICE", t.label(ON_DEVICE, null, false, true))
    }

    @Test fun `spoken form is always full`() {
        assertEquals("Network, SSH, watched", t.spoken(NETWORK, "SSH", true))
        assertEquals("Cloud, watched", t.spoken(CLOUD, null, true))
    }

    @Test fun `every off-device full label contains its source word and a ring`() {
        for (s in listOf(CLOUD, NETWORK)) {
            assertEquals(HyleMark.RING, t.mark(s))
            assertTrue(t.label(s, null, false, false).startsWith(t.sourceWord(s)))
        }
        assertEquals(HyleMark.DISC, t.mark(ON_DEVICE))
    }

    @Test fun `network is cold cyan and a hollow ring like cloud, told apart by the word`() {
        assertEquals(Provenance.Cloud.hue, Provenance.Network.hue)
        assertEquals(Glyph.HOLLOW_RING, Provenance.Network.glyph)
        assertEquals(Provenance.Network, NETWORK.toProvenance())
        assertFalse(t.sourceWord(NETWORK) == t.sourceWord(CLOUD))
    }

    @Test fun `all keeps the original two, withNetwork adds network`() {
        assertEquals(listOf(Provenance.OnDevice, Provenance.Cloud), Provenance.all)
        assertEquals(3, Provenance.withNetwork.size)
    }
}
