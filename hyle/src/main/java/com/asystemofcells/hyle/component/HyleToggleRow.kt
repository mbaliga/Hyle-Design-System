package com.asystemofcells.hyle.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.cells.FieldGeometry
import com.asystemofcells.hyle.cells.FieldGlyph
import com.asystemofcells.hyle.cells.FieldPaint
import com.asystemofcells.hyle.cells.drawHyleCapsule
import com.asystemofcells.hyle.cells.keyboardFocusRing
import com.asystemofcells.hyle.cells.rememberHyleHaptics
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.tokens.HyleTokens
import com.asystemofcells.hyle.R
import androidx.compose.ui.res.stringResource

/**
 * A settings row: the field capsule with a dot, a label and the disc toggle (owner's `fields` SVG,
 * 2026-12-07). On tints the left edge green; off is plain. The whole row is the tap target (at least
 * 48dp tall); the disc is the picture of the state, not a second control.
 */
@Composable
fun HyleToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    offTone: HyleDiscOff = HyleDiscOff.Rest,
) {
    val c = LocalHyleColors.current
    val light = c.inset.luminance() >= 0.5f
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val paint = com.asystemofcells.hyle.cells.rememberCapsuleAnim(FieldPaint(
        base = if (light) Color(HyleTokens.Color.themeLightPane) else c.inset,
        wash = if (checked && enabled) (if (light) Color(HyleTokens.Color.themeLightWashOk) else c.success.copy(alpha = 0.34f)) else null,
        washReachH = FieldGeometry.WASH_ROW_REACH_H,
        badge = if (light) Color.White else Color(HyleTokens.Color.themeDarkBadge),
        edge = Color(if (light) HyleTokens.Color.themeLightEdge else HyleTokens.Color.themeDarkEdge),
        glyph = FieldGlyph.Dot,
        ring = keyboardFocusRing(focused && enabled && onCheckedChange != null, c.violet),
    ))
    val tall = hyleFieldHeight()
    val said = stringResource(if (checked) R.string.hyle_on else R.string.hyle_off)
    val haptics = rememberHyleHaptics()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (onCheckedChange != null) {
                    Modifier.toggleable(
                        value = checked,
                        enabled = enabled,
                        role = Role.Switch,
                        interactionSource = interaction,
                        indication = null,
                        onValueChange = { haptics.tap(); onCheckedChange(it) },
                    )
                } else Modifier,
            )
            .semantics(mergeDescendants = true) { stateDescription = said },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = tall)
                .drawBehind { drawHyleCapsule(paint, tall.toPx()) }
                .padding(start = tall * FieldGeometry.TEXT_START_H),
            // The badge is drawn on the first line, so with several the disc and the words start there too.
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = hyleFieldText()),
                color = if (enabled) c.textHigh else c.textDisabled,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).heightIn(min = tall).wrapContentHeight().padding(vertical = 6.dp),
            )
            // Display-only: the row owns the Switch role.
            HyleDiscToggle(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                offTone = offTone,
                // The disc fills 85% of the pill height (the SVG's r=136 of 160). Its canvas draws the
                // disc at 73% of itself, so the canvas is 1.158x, nudged so the disc sits 3dp from the edge.
                modifier = Modifier.height(tall).wrapContentHeight(unbounded = true).size(tall * 1.158f).offset(x = tall * 0.075f),
            )
        }
    }
}
