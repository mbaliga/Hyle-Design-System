package com.asystemofcells.hyle.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.cells.HyleMarkSize
import com.asystemofcells.hyle.cells.rememberHyleHaptics
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.tokens.HyleTokens
import kotlinx.coroutines.delay

/**
 * A 48 dp soft key above the keyboard (extra keys, key accessory bar). Hyle emits [onPress] only; it
 * never encodes bytes. Modifier keys pass their [modifierState] (the CALLER holds it, driven by
 * [HyleModifierMachine]): STICKY draws the caption NEXT with a pointer glyph, LOCKED draws LOCK with a
 * lock glyph, so armed and locked are never colour alone. A glyph-only key (no [label]) shows its
 * name in a tooltip on long press and speaks it. [enabled] = false draws a dashed edge. Repeat on hold
 * uses [RepeatTimer]; the release after a repeat does not fire an extra press.
 *
 * Gesture feel, repeat cadence, haptics and IME height are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleKey(
    label: String?,
    glyph: HyleMark?,
    onPress: () -> Unit,
    modifier: Modifier = Modifier,
    modifierState: HyleKeyModifierState? = null,
    onDoubleTap: (() -> Unit)? = null,
    repeatOnHold: Boolean = false,
    enabled: Boolean = true,
    tooltip: String? = null,
    wide: Boolean = false,
) {
    require(label != null || glyph != null) { "HyleKey needs a label or a glyph" }
    require(label != null || tooltip != null) { "A glyph-only HyleKey needs a tooltip (its spoken name)" }
    val c = LocalHyleColors.current
    val roles = LocalHyleRoles.current
    val haptics = rememberHyleHaptics()
    val name = tooltip ?: label.orEmpty()
    val spoken = HyleKeyRowLogic.keyDescription(name, modifierState)
    val stateDesc = modifierState?.let { HyleModifierMachine.stateDescription(it) }
    val caption = modifierState?.let { HyleModifierMachine.caption(it) }
    val currentPress by rememberUpdatedState(onPress)
    val currentDouble by rememberUpdatedState(onDoubleTap)
    var pressed by remember { mutableStateOf(false) }
    var showTip by remember { mutableStateOf(false) }
    var holding by remember { mutableStateOf(false) }
    var repeated by remember { mutableStateOf(false) }
    val armed = modifierState != null && modifierState != HyleKeyModifierState.OFF
    val shape = RoundedCornerShape(10.dp)
    val ink = if (enabled) c.textHigh else c.textDisabled
    val edgeColour = if (armed) c.violet else roles.controlEdge

    // Repeat loop: only while holding. The press itself fires on tap (release) when no repeat happened.
    LaunchedEffect(holding, repeatOnHold, enabled) {
        if (!holding || !repeatOnHold || !enabled) return@LaunchedEffect
        val timer = RepeatTimer({ System.nanoTime() / 1_000_000L })
        timer.start()
        while (true) {
            val n = timer.poll()
            if (n > 0) { repeated = true; repeat(n) { currentPress() } }
            delay(16)
        }
    }
    LaunchedEffect(showTip) { if (showTip) { delay(1500); showTip = false } }

    Box(
        modifier
            .size(width = if (wide) 72.dp else 48.dp, height = 48.dp)
            .clip(shape)
            .background(if (pressed && enabled) c.violetDim else if (armed) c.violetDim else c.raised, shape)
            .drawBehind {
                drawRoundRect(
                    edgeColour, cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(
                        if (armed) 2.dp.toPx() else 1.dp.toPx(),
                        pathEffect = if (!enabled) PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())) else null,
                    ),
                )
            }
            .pointerInput(enabled, repeatOnHold, onDoubleTap != null) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        pressed = true; repeated = false; holding = true
                        tryAwaitRelease()
                        holding = false; pressed = false
                    },
                    onTap = { if (!repeated) { haptics.tap(); currentPress() } },
                    onDoubleTap = if (onDoubleTap != null) { _ -> haptics.confirm(); currentDouble?.invoke() } else null,
                    onLongPress = { if (!repeated && (label == null || tooltip != null)) showTip = true },
                )
            }
            .clearAndSetSemantics {
                contentDescription = spoken
                role = Role.Button
                if (stateDesc != null) stateDescription = stateDesc
                if (modifierState != null) toggleableState = when (modifierState) {
                    HyleKeyModifierState.OFF -> ToggleableState.Off
                    HyleKeyModifierState.STICKY -> ToggleableState.Indeterminate
                    HyleKeyModifierState.LOCKED -> ToggleableState.On
                }
                if (!enabled) disabled()
                onClick(label = name) { if (enabled) { currentPress(); true } else false }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (caption != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HyleMarkCanvas(
                        if (modifierState == HyleKeyModifierState.LOCKED) HyleMark.LOCK else HyleMark.POINTER,
                        c.violet, null, size = HyleMarkSize.SMALL,
                    )
                    Text(
                        caption, color = c.violet, fontSize = HyleTokens.Dimension.fontSizeMicro.sp,
                        fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp,
                    )
                }
            }
            if (glyph != null) HyleMarkCanvas(glyph, ink, null, size = HyleMarkSize.LARGE)
            if (label != null) Text(
                label, color = ink, fontFamily = FontFamily.Monospace,
                fontSize = HyleTokens.Dimension.fontSizeSm.sp, fontWeight = FontWeight.SemiBold,
            )
        }
        if (showTip) Popup(alignment = Alignment.TopCenter) {
            Box(Modifier.clip(RoundedCornerShape(8.dp)).background(c.inset)) {
                Text(
                    name, color = c.textHigh, fontSize = HyleTokens.Dimension.fontSizeXs.sp,
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}
