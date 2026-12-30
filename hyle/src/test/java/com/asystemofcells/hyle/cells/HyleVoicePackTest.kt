package com.asystemofcells.hyle.cells

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleVoicePackTest {
    @Test fun `every event can be felt`() = HyleEvent.entries.forEach { e ->
        assertTrue(e.id, e.steps.isNotEmpty())
        assertTrue(e.id, e.steps.all { it.scale in 0f..1f && it.delayMs >= 0 })
    }

    @Test fun `ids are unique`() = assertEquals(HyleEvent.entries.size, HyleEvent.entries.map { it.id }.toSet().size)

    @Test fun `no two events feel the same`() =
        assertEquals(HyleEvent.entries.size, HyleEvent.entries.map { it.steps }.toSet().size)
}
