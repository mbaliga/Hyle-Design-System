package com.asystemofcells.hyle.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.drawHyleMark
import com.asystemofcells.hyle.cells.keyboardFocusRing
import com.asystemofcells.hyle.cells.rememberHyleHaptics
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.tokens.HyleTokens

enum class HyleCheckState { UNCHECKED, CHECKED, MIXED }

/** Pure checkbox logic (plan B4). */
object HyleCheckboxLogic {
    /** A tap on MIXED completes the set (CHECKED); otherwise it flips. */
    fun next(current: HyleCheckState): HyleCheckState = when (current) {
        HyleCheckState.UNCHECKED -> HyleCheckState.CHECKED
        HyleCheckState.CHECKED -> HyleCheckState.UNCHECKED
        HyleCheckState.MIXED -> HyleCheckState.CHECKED
    }

    /** Parent state from children (per-file from per-line opt-outs). Empty list is UNCHECKED. */
    fun parentState(children: List<Boolean>): HyleCheckState = when {
        children.isEmpty() -> HyleCheckState.UNCHECKED
        children.all { it } -> HyleCheckState.CHECKED
        children.none { it } -> HyleCheckState.UNCHECKED
        else -> HyleCheckState.MIXED
    }

    /** Word for the state, shown or spoken: "checked", "not checked", "partly checked". */
    fun stateWord(state: HyleCheckState): String = when (state) {
        HyleCheckState.UNCHECKED -> "not checked"
        HyleCheckState.CHECKED -> "checked"
        HyleCheckState.MIXED -> "partly checked"
    }

    /** `stateDescription`: "checked", or "partly checked, 2 of 3" when counts are known. */
    fun description(state: HyleCheckState, checkedCount: Int? = null, total: Int? = null): String {
        val w = stateWord(state)
        return if (checkedCount != null && total != null) "$w, $checkedCount of $total" else w
    }

    const val FALLBACK_DISABLED_WORD = "UNAVAILABLE"

    /** What a disabled checkbox shows beside the box; never blank (a disabled box must say why). */
    data class Disabled(val text: String, val reasonMissing: Boolean)

    /** Null when enabled. When disabled the reason is required: a missing one yields the fallback word and flags it. */
    fun disabledNote(enabled: Boolean, reason: String?): Disabled? = when {
        enabled -> null
        reason.isNullOrBlank() -> Disabled(FALLBACK_DISABLED_WORD, reasonMissing = true)
        else -> Disabled(reason, reasonMissing = false)
    }

    fun toToggleable(state: HyleCheckState): ToggleableState = when (state) {
        HyleCheckState.UNCHECKED -> ToggleableState.Off
        HyleCheckState.CHECKED -> ToggleableState.On
        HyleCheckState.MIXED -> ToggleableState.Indeterminate
    }
}

/**
 * Checkbox: filled + tick = checked, bar = mixed, empty = unchecked, DASHED box + reason in words =
 * disabled. State is shape (tick / bar / dashes), never colour alone. Target 48 dp (32 dp POINTER).
 */
@Composable
fun HyleCheckbox(
    state: HyleCheckState,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabledReason: String? = null,
    label: String? = null,
    checkedCount: Int? = null,
    total: Int? = null,
) {
    val c = LocalHyleColors.current
    val roles = LocalHyleRoles.current
    val haptics = rememberHyleHaptics()
    val note = HyleCheckboxLogic.disabledNote(enabled, disabledReason)
    val density = LocalHyleDensity.current
    val target = hyleRowHeight(HyleRowKind.CHECKBOX, density)
    val desc = HyleCheckboxLogic.description(state, checkedCount, total)
    val edge = if (enabled) roles.controlEdge else c.textDisabled
    val fill = if (enabled && state != HyleCheckState.UNCHECKED) c.violet else null
    val tickColour = c.onViolet
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val ring = keyboardFocusRing(focused && enabled, c.violet)

    Row(
        modifier
            .defaultMinSize(minHeight = target, minWidth = target)
            .triStateToggleable(
                state = HyleCheckboxLogic.toToggleable(state),
                enabled = enabled,
                role = Role.Checkbox,
                indication = null,
                interactionSource = interaction,
                onClick = { haptics.tap(); onToggle() },
            )
            .semantics { stateDescription = desc },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.padding(start = 12.dp).size(BOX_DP.dp)) {
            val r = CornerRadius(4.dp.toPx())
            val sw = 1.5.dp.toPx()
            if (fill != null) drawRoundRect(fill, cornerRadius = r)
            ring?.let {
                val o = 4.dp.toPx()
                drawRoundRect(it, Offset(-o, -o), Size(size.width + 2 * o, size.height + 2 * o), CornerRadius(7.dp.toPx()), Stroke(2.dp.toPx()))
            }
            drawRoundRect(
                edge, topLeft = Offset(sw / 2, sw / 2), size = Size(size.width - sw, size.height - sw), cornerRadius = r,
                style = Stroke(
                    width = sw,
                    pathEffect = if (!enabled) PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())) else null,
                ),
            )
            val insetPx = 3.dp.toPx()
            if (state != HyleCheckState.UNCHECKED) {
                val mark = if (state == HyleCheckState.CHECKED) HyleMark.DONE_TICK else HyleMark.DELETED_MINUS
                val col = if (enabled) tickColour else c.textDisabled
                inset(insetPx) { drawHyleMark(mark, col) }
            }
        }
        val texts = buildList {
            if (label != null) add(label to false)
            if (note != null) add(note.text to true)
        }
        if (texts.isNotEmpty()) {
            Column(Modifier.padding(end = 12.dp)) {
                texts.forEach { (t, isNote) ->
                    Text(
                        t,
                        color = if (isNote) roles.warningText else if (enabled) c.textHigh else c.textDisabled,
                        fontSize = (if (isNote) HyleTokens.Dimension.fontSizeLabel else HyleTokens.Dimension.fontSizeSm).sp,
                        fontWeight = if (isNote) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

private const val BOX_DP = 24

