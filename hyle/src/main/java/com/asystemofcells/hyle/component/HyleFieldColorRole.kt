package com.asystemofcells.hyle.component

import androidx.compose.ui.graphics.Color
import com.asystemofcells.hyle.theme.HyleColors
import com.asystemofcells.hyle.theme.HyleRoles

/**
 * The three colour channels a field-state signal (tick / ring / asterisk) resolves to. Kept as roles,
 * not raw colours, so pure logic stays theme-agnostic and JVM-testable.
 *
 * This is all that is left of the retired rounded-card `component.HyleField` (owner, 2026-11-30:
 * the Aeon selector, `cells.HyleField`, is the only field). `HyleButton`'s tick still uses it.
 */
enum class HyleFieldColorRole {
    GREY, VIOLET, RED,
    /** Cloud / "watched object" tick colour. Emitted only by `HyleButton` (WATCHED_OUTLINE). */
    WATCHED,
}

private fun HyleFieldColorRole.color(c: HyleColors): Color = when (this) {
    HyleFieldColorRole.GREY -> c.textMid
    HyleFieldColorRole.VIOLET -> c.violet
    HyleFieldColorRole.RED -> c.error
    HyleFieldColorRole.WATCHED -> c.cyan
}

/** Role colour including the roles-aware WATCHED (cloud text), used by `HyleButton`'s tick. */
internal fun HyleFieldColorRole.resolve(c: HyleColors, roles: HyleRoles): Color =
    if (this == HyleFieldColorRole.WATCHED) roles.cloudText else color(c)
