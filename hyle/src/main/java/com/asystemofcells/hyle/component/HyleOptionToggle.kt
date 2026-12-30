package com.asystemofcells.hyle.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.drawHyleMark
import com.asystemofcells.hyle.cells.keyboardRing
import com.asystemofcells.hyle.cells.rememberHyleHaptics
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.tokens.HyleTokens

enum class HyleOptionOrientation { STACKED, INLINE }

/** Spoken form of a named option: "Match case: on". Pure. */
fun optionToggleDescription(name: String, checked: Boolean): String =
    name + ": " + (if (checked) "on" else "off")

/**
 * A boolean option button for find bars: glyph ("Aa", "ab", ".*") plus a WORD ("CASE", "WORD",
 * "REGEX"). ON is a tick AND a fill; OFF has neither, so the state survives greyscale. Not
 * a two-option segmented control (that is a choice, not a boolean). 48 dp target, Role.Switch.
 */
@Composable
fun HyleOptionToggle(
    glyph: String,
    word: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    orientation: HyleOptionOrientation = HyleOptionOrientation.STACKED,
    enabled: Boolean = true,
    description: String = word.lowercase().replaceFirstChar { it.uppercase() },
) {
    val c = LocalHyleColors.current
    val roles = LocalHyleRoles.current
    val haptics = rememberHyleHaptics()
    val shape = RoundedCornerShape(8.dp)
    val ink = if (!enabled) c.textDisabled else if (checked) c.violet else c.textHigh
    val spoken = optionToggleDescription(description, checked)

    val content: @Composable () -> Unit = {
        Text(
            glyph, color = ink, fontFamily = FontFamily.Monospace,
            fontSize = HyleTokens.Dimension.fontSizeSm.sp, fontWeight = FontWeight.SemiBold,
        )
        Text(
            word, color = ink, fontSize = HyleTokens.Dimension.fontSizeMicro.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp,
        )
    }

    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .keyboardRing(interaction)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .background(if (checked && enabled) c.violetDim else Color.Transparent, shape)
            .drawBehind {
                drawRoundRect(
                    if (checked && enabled) c.violet else roles.controlEdge,
                    cornerRadius = CornerRadius(8.dp.toPx()),
                    style = Stroke(1.dp.toPx()),
                )
            }
            .toggleable(
                value = checked, enabled = enabled, role = Role.Switch, indication = null,
                interactionSource = interaction,
                onValueChange = { haptics.tap(); onCheckedChange(it) },
            )
            .clearAndSetSemantics {
                contentDescription = spoken
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (orientation == HyleOptionOrientation.INLINE) {
                TickSlot(checked, ink)
                content()
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TickSlot(checked, ink)
                        Text(
                            glyph, color = ink, fontFamily = FontFamily.Monospace,
                            fontSize = HyleTokens.Dimension.fontSizeSm.sp, fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        word, color = ink, fontSize = HyleTokens.Dimension.fontSizeMicro.sp,
                        fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp,
                    )
                }
            }
        }
    }
}

/** Space for the ON tick, reserved when OFF so the control does not change width. */
@Composable
private fun TickSlot(checked: Boolean, ink: Color) {
    Canvas(Modifier.size(10.dp)) { if (checked) drawHyleMark(HyleMark.DONE_TICK, ink) }
}
