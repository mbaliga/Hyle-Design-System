package com.asystemofcells.hyle.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.asystemofcells.hyle.cells.HyleGlowKind
import com.asystemofcells.hyle.cells.HyleGlowSpec
import com.asystemofcells.hyle.tokens.HyleTokens

/**
 * Semantic colour ROLES for the desktop-parity components (plan section 3). A sibling of
 * [HyleColors], not an edit of it: existing `HyleColors(...)` constructor calls and `.copy()`s
 * in consumers keep compiling.
 *
 * Every value comes from `/tokens` (through [HyleTokens] or the names in `Color.kt`), dark and
 * light. A colour here never carries meaning alone: every consumer pairs it with a glyph AND a
 * word.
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
    /** Cloud / network provenance text. */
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

private val violetBase = Violet
private val violetLight = LViolet               // Color.kt light accent
private val cloudBase = Cyan
private val warningBase = Warning
private val successBase = Success
private val dangerBase = ErrorRed

/** Dark roles. */
fun darkHyleRoles(): HyleRoles = HyleRoles(
    inkMid = Color(HyleTokens.Color.themeDarkInk2),
    controlEdge = Color(HyleTokens.Color.themeDarkEdge),
    surface3 = Color(HyleTokens.Color.themeDarkControl),
    dangerText = Color(HyleTokens.Color.themeDarkSignalInk),
    warningText = Color(HyleTokens.Color.themeDarkSignalInk),
    successText = Color(HyleTokens.Color.themeDarkOkInk),
    nativeText = Color(HyleTokens.Color.themeDarkLocalInk),
    cloudText = cloudBase,
    selectionFill = VioletHover,
    selectionInk = Ink,
    findHit = violetBase.copy(alpha = 0.26f),
    // DERIVED, UNSPECIFIED by the designs: a 0.12 tint of the signal colour, matching the diff tints.
    warningBg = warningBase.copy(alpha = 0.12f),
    cloudBg = cloudBase.copy(alpha = 0.12f),
    diffAddedBg = successBase.copy(alpha = 0.12f),
    diffRemovedBg = dangerBase.copy(alpha = 0.11f),
    // Neutral: warning and danger share carnelian, so a changed line must not look removed.
    diffChangedBg = TextMid.copy(alpha = 0.12f),
    diffAddedWord = successBase.copy(alpha = 0.30f),
    diffRemovedWord = dangerBase.copy(alpha = 0.30f),
    syntaxString = Color(0xFFFFD2B0),
    terminalGround = Color(0xFF050506),
    glowAccent = violetBase.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.ACCENT, dark = true)),
    glowCloud = cloudBase.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.CLOUD, dark = true)),
    glowWarning = warningBase.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.WARNING, dark = true)),
    glassLight = Color(HyleTokens.Color.colorPaletteGlassPane),   // tokens: glass.pane
    rim = Color.White.copy(alpha = 0.16f),                // tokens: control.rim
)

/** Light roles. Contrast of each is asserted in `HyleRolesTest`. */
fun lightHyleRoles(): HyleRoles = HyleRoles(
    inkMid = LTextMid,                                    // existing Color.kt value
    controlEdge = Color(HyleTokens.Color.themeLightEdge),
    surface3 = LSurface3Proposed,
    dangerText = Color(HyleTokens.Color.themeLightSignalInk),
    warningText = Color(HyleTokens.Color.themeLightSignalInk),
    successText = Color(HyleTokens.Color.themeLightOkInk),
    nativeText = Color(HyleTokens.Color.themeLightLocalInk),
    cloudText = LCyan,
    selectionFill = violetLight.copy(alpha = 0.30f),      // UNSPECIFIED placeholder
    selectionInk = LTextHigh,                             // UNSPECIFIED placeholder
    findHit = violetLight.copy(alpha = 0.26f),
    warningBg = Warning.copy(alpha = 0.12f),
    cloudBg = LCyan.copy(alpha = 0.12f),                  // DERIVED, UNSPECIFIED
    diffAddedBg = Success.copy(alpha = 0.16f),
    diffRemovedBg = ErrorRed.copy(alpha = 0.14f),
    diffChangedBg = LTextMid.copy(alpha = 0.10f),
    diffAddedWord = Success.copy(alpha = 0.34f),
    diffRemovedWord = ErrorRed.copy(alpha = 0.30f),
    syntaxString = Color(0xFF8A3D00),                     // PROPOSED, verify
    terminalGround = Color(0xFF050506),                   // the terminal ground is dark in both themes
    glowAccent = violetLight.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.ACCENT, dark = false)),
    glowCloud = LCyan.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.CLOUD, dark = false)),
    glowWarning = Warning.copy(alpha = HyleGlowSpec.alpha(HyleGlowKind.WARNING, dark = false)),
    glassLight = Color(0xFFF9F9F9).copy(alpha = 0.52f),   // PROPOSED
    rim = Color(0xFF2F3238).copy(alpha = 0.24f),          // PROPOSED
)

/** The pressed step in light, the darkest light ground words sit on. */
val LSurface3Proposed = Color(0xFFE4E4E9)
