package com.asystemofcells.hyle.cells

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.theme.HyleColors
import com.asystemofcells.hyle.theme.HyleRoles
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.tokens.HyleTokens

internal fun hyleCardLineColour(line: HyleCardLine, c: HyleColors, roles: HyleRoles): Color = when (line) {
    HyleCardLine.HAIRLINE -> c.hairline
    HyleCardLine.ACCENT -> c.violet
    HyleCardLine.WARNING -> roles.warningText
    HyleCardLine.DANGER -> roles.dangerText
    HyleCardLine.CLOUD -> roles.cloudText
    HyleCardLine.MID -> c.textMid
}

/** Solid edge via `border`, dashed edge drawn behind (a dash is the non-hue channel). */
internal fun Modifier.hyleCardEdge(edge: HyleCardBorder, colour: Color, shape: Shape): Modifier =
    if (!edge.dashed) this.border(1.dp, colour, shape)
    else this.drawBehind {
        val w = 1.dp.toPx()
        drawRoundRect(
            color = colour,
            topLeft = Offset(w / 2f, w / 2f),
            size = Size(size.width - w, size.height - w),
            cornerRadius = CornerRadius(10.dp.toPx()),
            style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
        )
    }

/**
 * Radio card (plan D7): title, body, optional provenance slot. Selected = tick-in-ring + the word
 * SELECTED + accent border; unavailable = dashed edge + lock + NOT AVAILABLE + the [disabledReason]
 * as text. [Role.RadioButton], at least [CHOICE_CARD_MIN_HEIGHT_DP] tall; put the cards of one
 * question in a [HyleChoiceGroup]. Same job for model / publish choice and a shell-target sheet.
 * Render and TalkBack phrasing are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleChoiceCard(
    title: String,
    body: String?,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabledReason: String? = null,
    provenance: (@Composable () -> Unit)? = null,
) {
    val state = choiceState(selected, enabled, disabledReason)
    val c = LocalHyleColors.current
    val roles = LocalHyleRoles.current
    val shape = RoundedCornerShape(10.dp)
    val edgeColour = hyleCardLineColour(state.border.line, c, roles)
    val rowTitleColour = if (state.selectable) c.textHigh else c.textMid
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = CHOICE_CARD_MIN_HEIGHT_DP.dp)
            .clip(shape)
            .background(if (state.kind == HyleChoiceKind.SELECTED) c.violetDim else c.raised, shape)
            .hyleCardEdge(state.border, edgeColour, shape)
            .selectable(
                selected = state.kind == HyleChoiceKind.SELECTED,
                enabled = state.selectable,
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .semantics(mergeDescendants = true) { stateDescription = state.spokenState() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        RadioDot(selected = state.kind == HyleChoiceKind.SELECTED, ring = edgeColour, fill = c.violet)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = rowTitleColour)
            provenance?.invoke()
            if (state.word != null && state.mark != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HyleMarkCanvas(state.mark, if (state.kind == HyleChoiceKind.SELECTED) c.violet else c.textMid, null, size = HyleMarkSize.MEDIUM)
                    Spacer(Modifier.width(5.dp))
                    Text(
                        state.word,
                        color = if (state.kind == HyleChoiceKind.SELECTED) c.violet else c.textMid,
                        fontSize = HyleTokens.Dimension.fontSizeLabel.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                    )
                }
            }
            if (state.reason != null) Text(state.reason, style = MaterialTheme.typography.bodySmall, color = c.textHigh)
            if (!body.isNullOrBlank()) Text(body, style = MaterialTheme.typography.bodySmall, color = c.textMid)
        }
    }
}

/** The radio ring; a filled core when selected (shape, with the word beside it carrying the meaning). */
@Composable
private fun RadioDot(selected: Boolean, ring: Color, fill: Color) {
    Canvas(Modifier.padding(top = 2.dp).size(20.dp)) {
        val w = 1.5.dp.toPx()
        drawCircle(ring, radius = size.minDimension / 2f - w / 2f, style = Stroke(w))
        if (selected) drawCircle(fill, radius = size.minDimension / 4f)
    }
}

/** Groups the cards of one question so TalkBack reads them as a radio group. */
@Composable
fun HyleChoiceGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}
