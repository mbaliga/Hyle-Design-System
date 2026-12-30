package com.asystemofcells.hyle.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.FieldGeometry
import com.asystemofcells.hyle.theme.LocalHyleBody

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

/** Words in a field, a list or a switch row. They grow with the text size the person has set on the phone. */
@Composable
internal fun hyleFieldText(): TextUnit = maxOf(HyleControlHeight.value * FieldGeometry.TEXT_H, LocalHyleBody.current.field.value * 0.35f).sp

/** The height of those controls at that text size: as drawn at the usual one, taller when the words are, so nothing is cut. */
@Composable
internal fun hyleFieldHeight(): Dp {
    val text = hyleFieldText()
    val grown = with(LocalDensity.current) { text.toDp() }.value / text.value
    return LocalHyleBody.current.field * grown.coerceAtLeast(1f)
}
