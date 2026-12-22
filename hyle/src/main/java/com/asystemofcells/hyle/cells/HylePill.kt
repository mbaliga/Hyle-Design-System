package com.asystemofcells.hyle.cells

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.theme.onColorFor

/** How loud a [HylePill] is. */
enum class HylePillTone {
    /** Filled with the accent; one per screen. */
    PRIMARY,

    /** The capsule field's own ground, no edge. */
    SECONDARY,

    /** Words alone: "Take me back" under a filled button. */
    TEXT,

    /** Words alone in the danger ink; the word still says what it does. */
    DANGER,
}

/** Resolved paint of a pill: pure, so the table is testable without Compose. */
data class HylePillPaint(val fill: Color, val label: Color)

fun resolveHylePill(
    tone: HylePillTone,
    enabled: Boolean,
    pressed: Boolean,
    accent: Color,
    accentPressed: Color,
    ground: Color,
    groundPressed: Color,
    high: Color,
    disabled: Color,
    danger: Color,
): HylePillPaint = when {
    !enabled -> HylePillPaint(if (tone == HylePillTone.PRIMARY || tone == HylePillTone.SECONDARY) ground else Color.Transparent, disabled)
    tone == HylePillTone.PRIMARY -> (if (pressed) accentPressed else accent).let { HylePillPaint(it, onColorFor(it)) }
    tone == HylePillTone.SECONDARY -> HylePillPaint(if (pressed) groundPressed else ground, high)
    tone == HylePillTone.DANGER -> HylePillPaint(if (pressed) ground else Color.Transparent, danger)
    else -> HylePillPaint(if (pressed) ground else Color.Transparent, high)
}

/**
 * The capsule button: the action that belongs beside the capsule [HyleField]. A full pill, no edge,
 * 48 dp tall, its label black or white by contrast with the fill. [accent] overrides the violet for
 * an action that belongs to another accent (radium for "download onto this phone").
 */
@Composable
fun HylePill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    secondary: Boolean = false,
    tone: HylePillTone = if (secondary) HylePillTone.SECONDARY else HylePillTone.PRIMARY,
    glyph: HyleGlyph? = null,
    accent: Color? = null,
    height: Dp = 48.dp,
) {
    val c = LocalHyleColors.current
    val haptics = rememberHyleHaptics()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val p = resolveHylePill(
        tone, enabled, pressed,
        accent = accent ?: c.violet, accentPressed = accent?.copy(alpha = 0.82f) ?: c.violetPressed,
        ground = c.raised, groundPressed = c.inset,
        high = c.textHigh, disabled = c.textDisabled, danger = LocalHyleRoles.current.dangerText,
    )
    Row(
        modifier
            .heightIn(min = height)
            .clip(CircleShape)
            .background(p.fill)
            .then(if (focused) Modifier.border(2.dp, c.textHigh, CircleShape) else Modifier)
            .clickable(
                enabled = enabled, role = Role.Button, interactionSource = interaction,
                indication = LocalIndication.current, onClick = { haptics.tap(); onClick() },
            )
            .padding(horizontal = if (tone == HylePillTone.TEXT || tone == HylePillTone.DANGER) 16.dp else 22.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        if (glyph != null) HyleGlyphIcon(glyph, p.label, size = 20.dp)
        Text(text, style = MaterialTheme.typography.labelLarge, color = p.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * The capsule choice: one of a few small options. Selected = lighter ground AND full-strength ink;
 * unselected = ink on the page ground, no edge.
 */
@Composable
fun HyleChoicePill(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = LocalHyleColors.current
    val haptics = rememberHyleHaptics()
    Row(
        modifier
            .semantics { this.selected = selected }
            .heightIn(min = 40.dp)
            .clip(CircleShape)
            .background(if (selected) c.inset else Color.Transparent)
            .clickable(enabled = enabled, role = Role.Button, onClick = { haptics.tap(); onClick() })
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = when { !enabled -> c.textDisabled; selected -> c.textHigh; else -> c.textMid },
            maxLines = 1,
        )
    }
}

/**
 * A quiet grouping: the capsule field's ground with soft corners and no edge. Use it where a card's
 * outline would add a box the content doesn't need; [HyleCard] stays for things that are cards.
 */
@Composable
fun HylePanel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalHyleColors.current
    val haptics = rememberHyleHaptics()
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) c.inset else c.raised)
            .then(if (selected) Modifier.border(2.dp, c.textHigh, shape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button) { haptics.tap(); onClick() } else Modifier)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        content = content,
    )
}
