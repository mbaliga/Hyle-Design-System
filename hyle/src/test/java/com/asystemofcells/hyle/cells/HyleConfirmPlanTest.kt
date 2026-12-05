package com.asystemofcells.hyle.cells

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleConfirmPlanTest {
    private fun spec(
        tone: HyleButtonTone = HyleButtonTone.DANGER_OUTLINE,
        neutral: HyleConfirmAction? = null,
        gate: HyleConfirmGate? = null,
        risky: String = "Discard 3 files",
    ) = HyleConfirmSpec(
        title = "Discard changes?", body = "This cannot be undone.",
        safe = HyleConfirmAction("Keep editing"), risky = HyleConfirmAction(risky), riskyTone = tone,
        neutral = neutral, gate = gate,
    )

    @Test fun `order is safe then risky`() {
        val p = planHyleConfirm(spec(), true, false)
        assertEquals(listOf(HyleConfirmRole.SAFE, HyleConfirmRole.RISKY), p.buttons.map { it.role })
    }
    @Test fun `order with neutral is safe neutral risky`() {
        val p = planHyleConfirm(spec(neutral = HyleConfirmAction("Save a copy")), true, false)
        assertEquals(listOf(HyleConfirmRole.SAFE, HyleConfirmRole.NEUTRAL, HyleConfirmRole.RISKY), p.buttons.map { it.role })
        assertEquals(HyleButtonTone.SECONDARY, p.buttons[1].tone)
    }
    @Test fun `only the safe button is initially focused`() {
        val p = planHyleConfirm(spec(neutral = HyleConfirmAction("Save a copy")), true, true)
        assertEquals(listOf(true, false, false), p.buttons.map { it.initialFocus })
    }
    @Test fun `dismiss maps to safe and safe is the primary tone`() {
        val p = planHyleConfirm(spec(), true, false)
        assertEquals(HyleConfirmRole.SAFE, p.dismissMapsTo)
        assertEquals(HyleButtonTone.PRIMARY, p.buttons.first().tone)
    }
    @Test fun `risky is never filled and never primary`() {
        for (t in listOf(HyleButtonTone.DANGER_OUTLINE, HyleButtonTone.WATCHED_OUTLINE)) {
            val b = planHyleConfirm(spec(tone = t), true, false).buttons.last()
            assertEquals(t, b.tone)
            val d = resolveHyleButton(HyleButtonStyle.FIELD, b.tone, b.enabled, false, false, b.glyph)
            assertTrue(d.fill == HyleButtonFill.NONE)
        }
    }
    @Test fun `watched implies ring glyph and danger implies danger glyph`() {
        assertEquals(HyleMark.RING, planHyleConfirm(spec(tone = HyleButtonTone.WATCHED_OUTLINE), true, false).buttons.last().glyph)
        assertEquals(HYLE_DANGER_GLYPH, planHyleConfirm(spec(), true, false).buttons.last().glyph)
    }
    @Test fun `risky is disabled until the gate is satisfied, with a reason`() {
        val tick = HyleConfirmGate("I understand", HyleConfirmGateKind.TICK)
        val typed = HyleConfirmGate("Type the repo name", HyleConfirmGateKind.TYPED, "my-repo")
        for (g in listOf(tick, typed)) {
            val closed = planHyleConfirm(spec(gate = g), false, false).buttons.last()
            assertFalse(closed.enabled)
            assertEquals(confirmGateReason(g), closed.disabledReason)
            val open = planHyleConfirm(spec(gate = g), true, false).buttons.last()
            assertTrue(open.enabled); assertNull(open.disabledReason)
        }
    }
    @Test fun `no gate ignores gateSatisfied`() {
        assertTrue(planHyleConfirm(spec(), false, false).buttons.last().enabled)
    }
    @Test fun `safe and neutral are never gated`() {
        val p = planHyleConfirm(spec(neutral = HyleConfirmAction("Copy"), gate = HyleConfirmGate("ok", HyleConfirmGateKind.TICK)), false, false)
        assertTrue(p.buttons[0].enabled && p.buttons[1].enabled)
    }
    @Test fun `layout is stacked unless docked`() {
        assertEquals(HyleConfirmLayout.STACKED, planHyleConfirm(spec(), true, false).layout)
        assertEquals(HyleConfirmLayout.SIDE_BY_SIDE, planHyleConfirm(spec(), true, true).layout)
        // order is the same either way
        assertEquals(
            planHyleConfirm(spec(), true, false).buttons.map { it.role },
            planHyleConfirm(spec(), true, true).buttons.map { it.role },
        )
    }
    @Test fun `blank and OK labels are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { planHyleConfirm(spec(risky = " "), true, false) }
        assertThrows(IllegalArgumentException::class.java) { planHyleConfirm(spec(risky = "OK"), true, false) }
        assertThrows(IllegalArgumentException::class.java) { planHyleConfirm(spec(risky = "ok"), true, false) }
        assertNull(confirmLabelProblem("Delete Station.kt"))
    }
    @Test fun `risky tone must be a risky tone`() {
        assertThrows(IllegalArgumentException::class.java) { planHyleConfirm(spec(tone = HyleButtonTone.PRIMARY), true, false) }
    }
    @Test fun `typed gate needs an expected phrase and tick gate none`() {
        assertTrue(confirmSpecProblems(spec(gate = HyleConfirmGate("t", HyleConfirmGateKind.TYPED))).isNotEmpty())
        assertTrue(confirmSpecProblems(spec(gate = HyleConfirmGate("t", HyleConfirmGateKind.TICK, "x"))).isNotEmpty())
        assertTrue(confirmSpecProblems(spec(gate = HyleConfirmGate("t", HyleConfirmGateKind.TYPED, "x"))).isEmpty())
    }
    @Test fun `spoken defaults to label and carries consequence`() {
        val b = planHyleConfirm(spec(), true, false).buttons.last()
        assertEquals("Discard 3 files", b.spoken)
    }
}
