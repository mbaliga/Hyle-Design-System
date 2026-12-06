package com.asystemofcells.hyle.component

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The one height every Hyle form control shares: `cells.HyleField` (its minimum height, which is
 * also its natural height at the default 16sp body text: 24dp line + 7dp + 3dp padding) and the
 * on/off and cap toggles. A toggle sitting beside a field in a settings row is exactly as tall as
 * the field (owner, 2026-11-19), so there is one constant, not two numbers kept equal by hand.
 *
 * The field is the Aeon selector, the slanted one the apps use (owner, 2026-11-30: "only these are
 * correct"); the rounded-card `component.HyleField` that this once matched (52dp) is deleted.
 * 34dp is under the 48dp touch guideline, so a row that places a toggle by itself should pad its
 * tap area rather than the control.
 */
val HyleControlHeight: Dp = 40.dp
