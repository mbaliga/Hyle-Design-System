package com.asystemofcells.hyle.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.asystemofcells.hyle.cells.HyleGlowKind
import com.asystemofcells.hyle.cells.HyleGlowSpec

/**
 * Semantic colour ROLES for the desktop-parity components (plan section 3). A sibling of
 * [HyleColors], not an edit of it: existing `HyleColors(...)` constructor calls and `.copy()`s
 * in consumers keep compiling. `Color.kt`, [HyleColors] and `HyleTokens` are untouched.
 *
 * STATUS OF THE VALUES (owner question Q1, safe default applied):
 *  - DARK values follow `tokens/color.json` / `tokens/control.json` where those name the colour,
 *    and otherwise the figure the five approved designs state. Where `Color.kt` disagrees with
 *    `color.json` (warning, danger, success, cyan, base surface) the code is left as is and the
 *    role carries the design value.
 *  - LIGHT values are PROPOSED additions for the owner to accept, reject or replace. They are
 *    labelled PROPOSED / UNSPECIFIED below; none replaces anything in `Color.kt`.
 *  - A colour here never carries meaning alone: every consumer pairs it with a glyph AND a word.
 */
data class HyleRoles(
    /** Mid ink. Dark: ink.pure at 0.64 alpha (terminal design says 0.68; files/git/agent 0.64). */
    val inkMid: Color,
    /** Boundary / idle tick that must reach 3:1 against the surfaces it sits on. */
    val controlEdge: Color,
    /** Third surface step (`control.surface-raised` in dark). */
    val surface3: Color,
    val dangerText: Color,
    val warningText: Color,
    val successText: Color,
    /** On-device (native) provenance text. */
    val nativeText: Color,
    /** Cloud / network provenance text. Rule: never on [surface3] in light (4.35:1 there). */
    val cloudText: Color,
    val selectionFill: Color,
    val selectionInk: Color,
    val findHit: Color,
    val warningBg: Color,
    val cloudBg: Color,
    val diffAddedBg: Color,
    val diffRemovedBg: Color,
    val diffChangedBg: Color,
    val diffAddedWord: Color,
    val diffRemovedWord: Color,
    val syntaxString: Color,
    val terminalGround: Color,
    /** Spent-light glow colours, alpha baked in (see [HyleGlowSpec]). */
    val glowAccent: Color,
    val glowCloud: Color,
    val glowWarning: Color,
    val glassLight: Color,
    val rim: Color,
) {
    /** Glow colour for [kind]. */
    fun glow(kind: HyleGlowKind): Color = when (kind) {
        HyleGlowKind.ACCENT -> glowAccent
        HyleGlowKind.CLOUD -> glowCloud
        HyleGlowKind.WARNING -> glowWarning
    }
}

/** Default is the dark set; core sets it next to `LocalHyleColors` (wiring is a core follow-up). */
val LocalHyleRoles = compositionLocalOf { darkHyleRoles() }

private val violetBase = Color(0xFF8E7BFF)     // tokens: accent.violet
private val violetLight = LViolet               // Color.kt light accent
private val cloudBase = Color(0xFF35E0FF)       // tokens: provenance.cloud
private val warningBase = Color(0xFFE0941A)     // tokens: signal.warning
private val successBase = Color(0xFF5BBF7A)     // tokens: signal.success
private val dangerBase = Color(0xFFE5564B)      // tokens: signal.danger

/**
 * Dark roles. Sources: `tokens/color.json`, `tokens/control.json`, and designs' section K for
 * the figures the tokens do not name (dangerText, controlEdge, selection, terminalGround).
 */
fun darkHyleRoles(): HyleRoles = HyleRoles(
    inkMid = Color(0xFFECE8E4).copy(alpha = 0.64f),
    controlEdge = Color(0xFF6F737B),
    surface3 = Color(0xFF212128),
    dangerText = Color(0xFFF0786E),
    warningText = warningBase,
    successText = successBase,
    nativeText = Color(0xFFC7EF9E),
    cloudText = cloudBase,
    selectionFill = Color(0xFFA593FF),
    selectionInk = Color(0xFF0A0809),
    findHit = violetBase.copy(alpha = 0.26f),
    // DERIVED, UNSPECIFIED by the designs: a 0.12 tint of the signal colour, matching the diff tints.
    warningBg = warningBase.copy(alpha = 0.12f),
    cloudBg = cloudBase.copy(alpha = 0.12f),
    diffAddedBg = successBase.copy(alpha = 0.12f),
    diffRemovedBg = dangerBase.copy(alpha = 0.11f),
    diffChangedBg = warningBase.copy(alpha = 0.10f),
    diffAddedWord = successBase.copy(alpha = 0.30f),
    diffRemovedWord = dangerBase.copy(alpha = 0.30f),
    syntaxString = Color(0xFFFFD2B0),
    terminalGround = Color(0xFF050506),
    glowAccent = violetBase.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.ACCENT, dark = true)),
    glowCloud = cloudBase.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.CLOUD, dark = true)),
    glowWarning = warningBase.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.WARNING, dark = true)),
    glassLight = Color(0xFF0A0809).copy(alpha = 0.52f),   // tokens: glass.pane
    rim = Color.White.copy(alpha = 0.16f),                // tokens: control.rim
)

/**
 * PROPOSED light roles (plan 3.3): the files/agent/git figures where the designs disagree with
 * the terminal design, because the terminal figures fail contrast on `LSurface3`. Contrast of
 * each is asserted in `HyleRolesTest`. UNSPECIFIED by any design: [HyleRoles.selectionFill]
 * (placeholder: [LViolet] at 0.30), [HyleRoles.selectionInk], the two derived backgrounds.
 */
fun lightHyleRoles(): HyleRoles = HyleRoles(
    inkMid = LTextMid,                                    // existing Color.kt value
    controlEdge = Color(0xFF80848C),                      // PROPOSED
    surface3 = Color(0xFFE4E7EC),                         // PROPOSED
    dangerText = Color(0xFFB3261E),                       // PROPOSED
    warningText = Color(0xFF7D5200),                      // PROPOSED
    successText = Color(0xFF17652F),                      // PROPOSED
    nativeText = Color(0xFF35600F),                       // PROPOSED
    cloudText = LCyan,                                    // existing; fails 4.5 on surface3
    selectionFill = violetLight.copy(alpha = 0.30f),      // UNSPECIFIED placeholder
    selectionInk = LTextHigh,                             // UNSPECIFIED placeholder
    findHit = violetLight.copy(alpha = 0.26f),
    warningBg = Color(0xFF7D5200).copy(alpha = 0.12f),    // DERIVED, UNSPECIFIED
    cloudBg = LCyan.copy(alpha = 0.12f),                  // DERIVED, UNSPECIFIED
    diffAddedBg = Color(0xFF17652F).copy(alpha = 0.12f),
    diffRemovedBg = Color(0xFFB3261E).copy(alpha = 0.11f),
    diffChangedBg = Color(0xFF7D5200).copy(alpha = 0.10f),
    diffAddedWord = Color(0xFF17652F).copy(alpha = 0.30f),
    diffRemovedWord = Color(0xFFB3261E).copy(alpha = 0.30f),
    syntaxString = Color(0xFF8A3D00),                     // PROPOSED, verify
    terminalGround = Color(0xFF050506),                   // the terminal ground is dark in both themes
    glowAccent = violetLight.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.ACCENT, dark = false)),
    glowCloud = LCyan.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.CLOUD, dark = false)),
    glowWarning = Color(0xFF7D5200).copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.WARNING, dark = false)),
    glassLight = Color(0xFFF9F9F9).copy(alpha = 0.52f),   // PROPOSED
    rim = Color(0xFF2F3238).copy(alpha = 0.24f),          // PROPOSED
)

/** The fourth light ground the proposals are checked against (`LSurface1`, `LSurface2`, `LInk`, this). */
val LSurface3Proposed = Color(0xFFE4E7EC)
