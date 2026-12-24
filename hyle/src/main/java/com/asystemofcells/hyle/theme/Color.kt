package com.asystemofcells.hyle.theme

import androidx.compose.ui.graphics.Color
import com.asystemofcells.hyle.tokens.HyleTokens

// The names apps already use, pointed at the one palette in /tokens. A hex written here is a
// tint derived from a token (noted beside it), never a second opinion about a colour.
// Error and warning share carnelian and are told apart by shape: see tokens/MEANING.md.

// Surfaces (Swiss-minimal: few steps; edges carried by type, not borders).
val Ink = Color(HyleTokens.Color.themeDarkGround)        // base surface
val Raised = Color(HyleTokens.Color.themeDarkPane)     // raised card
val Inset = Color(HyleTokens.Color.themeDarkControl)      // inputs, scroll track
val Outline = Color(HyleTokens.Color.themeDarkLine)    // divider/border
val Hairline = Color(0x24ECE8E4)   // crisp 1dp edges on OLED (TextHigh @ 14%)

// Text.
val TextHigh = Color(HyleTokens.Color.colorPaletteMatterSilica)
val TextMid = Color(HyleTokens.Color.colorPaletteMatterSilicon)
val TextDisabled = Color(0xFF4A4E57)

// The violet ramp, derived from the one Fonebrew violet (#8E7BFF = Primary 700).
val Violet = Color(HyleTokens.Color.colorPaletteAccentViolet)         // core
val VioletHover = Color(HyleTokens.Color.colorPaletteAccentVioletBright)    // bright
val VioletPressed = Color(HyleTokens.Color.colorPaletteAccentVioletDeep)  // deep
val VioletDim = Color(0xFF2A2541)      // Primary 200 — violet @20% over Ink (selection)
val OnViolet = Color(HyleTokens.Color.themeDarkOnAccent)

// Semantics (not accents).
val Success = Color(HyleTokens.Color.colorPaletteSignalSuccess)        // fit: comfortable
val SuccessDeep = Color(HyleTokens.Color.themeLightOkInk)
val Warning = Color(HyleTokens.Color.colorPaletteSignalWarning)        // fit: tight · watched markers
val WarningDim = Color(0xFF331A12)
val ErrorRed = Color(HyleTokens.Color.colorPaletteSignalDanger)
val Cyan = Color(HyleTokens.Color.colorPaletteProvenanceCloud)           // alien: from elsewhere

// Light scheme (secondary; the app defaults to dark).
val LInk = Color(HyleTokens.Color.themeLightPane)
val LSurface1 = Color(HyleTokens.Color.themeLightGround)
val LSurface2 = Color(HyleTokens.Color.themeLightControl)
val LViolet = Color(HyleTokens.Color.themeLightAccentInk)
val LOutline = Color(HyleTokens.Color.themeLightLine)
val LHairline = Color(0x1F2F3238)   // near-black text @ ~12% — crisp 1dp edges on light
val LTextHigh = Color(HyleTokens.Color.themeLightInk)
val LTextMid = Color(HyleTokens.Color.themeLightInk2)
val LTextDisabled = Color(0xFFA9ADB5)
val LCyan = Color(HyleTokens.Color.themeLightCloudInk)          // alien as words on a light ground
val LSignal = Color(HyleTokens.Color.themeLightSignalInk) // carnelian, readable on a light ground
