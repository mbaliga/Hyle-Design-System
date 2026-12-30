package com.asystemofcells.hyle.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.R
import androidx.compose.ui.res.stringResource
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.cells.HyleMarkSize
import com.asystemofcells.hyle.cells.rememberHyleHaptics
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.tokens.HyleTokens
import java.text.NumberFormat

/**
 * Minus / value / plus over an integer range (plan Tier E; agent `LimitStepper`). [value] is
 * clamped into [min]..[max]; the buttons move by [step] ([stepValue]). Hyle holds no state:
 * every change goes to [onValueChange]. At an end the dead button is drawn dashed with a barred
 * look AND the word MIN / MAX appears under the value (never dimming alone); while a button has
 * keyboard focus its pointer glyph + word LOWER / RAISE shows there too. 48 dp cells on touch,
 * 32 dp docked ([density]). TalkBack: "Raise tokens limit" / "Lower tokens limit" (from [label]),
 * the value with its [unit] as state. Keyboard on the value: Up/Down, PageUp/PageDown, Home/End.
 *
 * Typed entry and hold-to-repeat are NOT part of this component (smaller, reversible; the plan
 * sketch has neither). Tap feel, focus ring and key handling are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    min: Int,
    max: Int,
    label: String,
    modifier: Modifier = Modifier,
    step: Int = 1,
    unit: String = "",
    valueText: (Int) -> String = { NumberFormat.getIntegerInstance().format(it) },
    density: HyleDensity = LocalHyleDensity.current,
) {
    val v = value.coerceIn(min, max)
    val edges = stepperEdges(v, min, max)
    StepperCore(
        label = label, text = valueText(v), unit = unit, edges = edges, density = density, modifier = modifier,
        onStep = { delta -> onValueChange(stepValue(v, delta, min, max, step)) },
        onJump = { toMax -> onValueChange(if (toMax) max else min) },
    )
}

/**
 * The same control over a fixed ladder of [steps] (the terminal text-size steps, for instance
 * `HyleCodeTextSize.LADDER`). [value] not on the ladder shows as the first rung.
 */
@Composable
fun <T> HyleLadderStepper(
    value: T,
    steps: List<T>,
    onValueChange: (T) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String = "",
    valueText: (T) -> String = { it.toString() },
    density: HyleDensity = LocalHyleDensity.current,
) {
    require(steps.isNotEmpty()) { "a ladder stepper needs at least one step" }
    val i = steps.indexOf(value).coerceAtLeast(0)
    StepperCore(
        label = label, text = valueText(steps[i]), unit = unit, edges = ladderEdges(i, steps.size), density = density, modifier = modifier,
        onStep = { delta -> onValueChange(steps[stepIndex(i, delta, steps.size)]) },
        onJump = { toMax -> onValueChange(if (toMax) steps.last() else steps.first()) },
    )
}

@Composable
private fun StepperCore(
    label: String,
    text: String,
    unit: String,
    edges: HyleStepperEdges,
    density: HyleDensity,
    modifier: Modifier,
    onStep: (Int) -> Unit,
    onJump: (toMax: Boolean) -> Unit,
) {
    val c = LocalHyleColors.current
    val cell = stepperCellDp(density).dp
    val stepNow by rememberUpdatedState(onStep)
    val jumpNow by rememberUpdatedState(onJump)
    val lowerFocus = remember { MutableInteractionSource() }
    val raiseFocus = remember { MutableInteractionSource() }
    val valueFocus = remember { MutableInteractionSource() }
    val valueFocused by valueFocus.collectIsFocusedAsState()
    val lowerFocused by lowerFocus.collectIsFocusedAsState()
    val raiseFocused by raiseFocus.collectIsFocusedAsState()
    val edgeWord = when (stepperEdgeWord(edges)) {
        "FIXED" -> stringResource(R.string.hyle_edge_fixed)
        "MIN" -> stringResource(R.string.hyle_edge_min)
        "MAX" -> stringResource(R.string.hyle_edge_max)
        else -> null
    }
    val spokenValue = if (unit.isBlank()) text else "$text $unit"

    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StepperButton(raise = false, enabled = edges.canLower, label = label, cell = cell, interaction = lowerFocus) { stepNow(-1) }
        Column(
            Modifier
                .weight(1f)
                .onPreviewKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (e.key) {
                        Key.DirectionUp -> stepNow(stepperKeyDelta(HyleStepperKey.UP))
                        Key.DirectionDown -> stepNow(stepperKeyDelta(HyleStepperKey.DOWN))
                        Key.PageUp -> stepNow(stepperKeyDelta(HyleStepperKey.PAGE_UP))
                        Key.PageDown -> stepNow(stepperKeyDelta(HyleStepperKey.PAGE_DOWN))
                        Key.MoveHome -> jumpNow(false)
                        Key.MoveEnd -> jumpNow(true)
                        else -> return@onPreviewKeyEvent false
                    }
                    true
                }
                .focusable(interactionSource = valueFocus)
                .border(2.dp, if (valueFocused) c.violet else Color.Transparent, RoundedCornerShape(6.dp))
                .clearAndSetSemantics {
                    contentDescription = label
                    stateDescription = spokenValue + (edgeWord?.let { ", ${it.lowercase()}" } ?: "")
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text, color = c.textHigh, fontSize = HyleTokens.Dimension.fontSizeLg.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.fillMaxWidth(),
            )
            // Micro line: unit, then the edge word, then the focused button's glyph + word.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (unit.isNotBlank()) Text(unit, color = c.textMid, fontSize = HyleTokens.Dimension.fontSizeLabel.sp, maxLines = 1)
                if (edgeWord != null) Text(edgeWord, color = c.textHigh, fontSize = HyleTokens.Dimension.fontSizeLabel.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                if (lowerFocused || raiseFocused) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    HyleMarkCanvas(HyleMark.POINTER, c.violet, null, size = HyleMarkSize.SMALL)
                    Text(stringResource(if (raiseFocused) R.string.hyle_raise_short else R.string.hyle_lower_short), color = c.violet, fontSize = HyleTokens.Dimension.fontSizeLabel.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                }
            }
        }
        StepperButton(raise = true, enabled = edges.canRaise, label = label, cell = cell, interaction = raiseFocus) { stepNow(1) }
    }
}

@Composable
private fun StepperButton(
    raise: Boolean,
    enabled: Boolean,
    label: String,
    cell: androidx.compose.ui.unit.Dp,
    interaction: MutableInteractionSource,
    onClick: () -> Unit,
) {
    val c = LocalHyleColors.current
    val roles = LocalHyleRoles.current
    val haptics = rememberHyleHaptics()
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(10.dp)
    val ink = if (enabled) c.textHigh else c.textDisabled
    val spoken = stringResource(if (raise) R.string.hyle_raise else R.string.hyle_lower, label)
    val atEnd = stringResource(if (raise) R.string.hyle_at_max else R.string.hyle_at_min)
    Box(
        Modifier
            .size(cell)
            .clip(shape)
            .background(c.raised, shape)
            .drawBehind {
                val edge = if (focused) c.violet else roles.controlEdge
                drawRoundRect(
                    edge, cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(
                        if (focused) 2.dp.toPx() else 1.dp.toPx(),
                        pathEffect = if (!enabled) PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())) else null,
                    ),
                )
                // The sign is drawn: a bar for minus, a cross for plus.
                val cx = size.width / 2f; val cy = size.height / 2f; val r = 6.dp.toPx(); val w = 2.dp.toPx()
                drawLine(ink, Offset(cx - r, cy), Offset(cx + r, cy), w, StrokeCap.Round)
                if (raise) drawLine(ink, Offset(cx, cy - r), Offset(cx, cy + r), w, StrokeCap.Round)
            }
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
                haptics.tap(); onClick()
            }
            .clearAndSetSemantics {
                contentDescription = spoken
                role = Role.Button
                if (!enabled) { disabled(); stateDescription = atEnd }
                onClick(label = spoken) { if (enabled) { onClick(); true } else false }
            },
    )
}
