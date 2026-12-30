package com.asystemofcells.hyle.cells

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.theme.LocalHyleBody
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.R
import androidx.compose.ui.res.stringResource

/** Who decides the theme: a hand, or the phone. */
enum class HyleThemeMode {
    LIGHT, DARK, AUTO;

    /** Is the app dark now, given what the phone says. */
    fun isDark(system: Boolean): Boolean = when (this) { LIGHT -> false; DARK -> true; AUTO -> system }

    /** After a press on the sky: always by hand, always the other one. */
    fun pressed(system: Boolean): HyleThemeMode = if (isDark(system)) LIGHT else DARK

    /** After a press on Auto: hand it over, or keep what the phone chose. */
    fun autoPressed(system: Boolean): HyleThemeMode = if (this == AUTO) (if (system) DARK else LIGHT) else AUTO
}

private const val U = 48f / 44f // The web draws this 44 high; here it is 48, so each half is a full touch target.

/**
 * Light and dark, and Auto. The two are fused because one drives the other: the neck between them is full while the
 * phone decides, and draws down to a thread once a hand has. Each half keeps its own name and its own touch area.
 */
@Composable
fun HyleThemeSwitch(
    mode: HyleThemeMode,
    onModeChange: (HyleThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    systemDark: Boolean = isSystemInDarkTheme(),
) {
    val c = LocalHyleColors.current
    val roles = LocalHyleRoles.current
    val body = LocalHyleBody.current
    val p = remember(c, roles, body) { cellPaint(c, roles, body) }
    val haptics = rememberHyleHaptics()
    val still = LocalHyleReducedMotion.current || systemAnimationsOff()
    val dark = mode.isDark(systemDark)
    val auto = mode == HyleThemeMode.AUTO

    val hold by animateFloatAsState(if (auto) 1f else 0f, tween(if (still) 0 else 180, easing = EaseOutCubic), label = "neck")
    // The sky always turns the same way, half a turn at a time.
    val turn = remember { Animatable(if (dark) 1f else 0f) }
    LaunchedEffect(dark) {
        val now = Math.round(turn.value)
        val to = if ((now % 2 == 1) == dark) now else now + 1
        if (still) turn.snapTo(to.toFloat()) else turn.animateTo(to.toFloat(), tween(900, easing = CubicBezierEasing(0.45f, 0.05f, 0.3f, 1f)))
    }
    // The clock runs only while the phone decides. It is read where it is drawn, so nothing is composed again for it.
    val swing = if (auto && !still && LocalHyleBody.current.moves > 1) {
        rememberInfiniteTransition(label = "clock").animateFloat(-27f, 27f, infiniteRepeatable(tween(900, easing = EaseInOut), RepeatMode.Reverse), label = "swing")
    } else null

    val says = stringResource(if (dark) R.string.hyle_dark_theme else R.string.hyle_light_theme)
    val turns = stringResource(if (dark) R.string.hyle_use_light else R.string.hyle_use_dark)
    val follow = stringResource(R.string.hyle_follow_phone)
    val skyTouch = remember { MutableInteractionSource() }
    val autoTouch = remember { MutableInteractionSource() }
    val skyRing = keyboardFocusRing(skyTouch.collectIsFocusedAsState().value, p.accentInk)
    val autoRing = keyboardFocusRing(autoTouch.collectIsFocusedAsState().value, p.accentInk)
    fun ring(colour: Color?) = if (colour != null) Modifier.border(2.dp, colour, CircleShape) else Modifier

    Row(
        modifier.drawBehind {
            // Between the round end of the sky and the round clock: radius 22, centres 48 apart, in the web's units.
            val rtl = layoutDirection == LayoutDirection.Rtl
            val u = U * density
            val from = size.width - (48f + 4f * U + 24f) * density
            withTransform({
                if (rtl) scale(-1f, 1f)
                translate(from, size.height / 2)
                scale(u, u, Offset.Zero)
            }) { drawPath(HyleTissue.neck(22.0, 48.0, hold.toDouble()).toPath(), p.pane) }
        },
        horizontalArrangement = Arrangement.spacedBy((4f * U).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .height(48.dp)
                .widthIn(min = (92f * U).dp)
                .clip(CircleShape)
                .background(p.pane)
                .drawBehind {
                    val u = U * density
                    val rtl = layoutDirection == LayoutDirection.Rtl
                    val x = if (rtl) size.width - 22f * u else 22f * u
                    fun body(at: Float, tint: Color, glow: Float, strength: Float) {
                        rotate(at, Offset(x, 52f * u)) {
                            val o = Offset(x, 22f * u)
                            drawCircle(Brush.radialGradient(0.2f to tint.copy(alpha = strength), 1f to tint.copy(alpha = 0f), center = o, radius = glow * u), glow * u, o)
                            drawCircle(tint, 6f * u, o)
                        }
                    }
                    val a = -turn.value * 180f
                    // On a light ground the sun sits in a dark ring, because light cannot glow on white.
                    if (p.light) rotate(a, Offset(x, 52f * u)) { drawCircle(p.mark, 8.5f * u, Offset(x, 22f * u)) }
                    body(a, p.local, 24f, 0.75f)
                    body(a + 180f, Color.White, 18f, 0.4f)
                }
                .clickable(skyTouch, null, role = Role.Button, onClickLabel = turns) {
                    haptics.play(HyleEvent.TOGGLE_ON); onModeChange(mode.pressed(systemDark))
                }
                .semantics { contentDescription = says }
                .then(ring(skyRing))
                .padding(start = (44f * U).dp, end = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                stringResource(if (dark) R.string.hyle_dark else R.string.hyle_light), Modifier.clearAndSetSemantics {}, color = p.ink, maxLines = 1,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
            )
        }
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(p.pane)
                .toggleable(auto, autoTouch, null, role = Role.Switch) { haptics.play(HyleEvent.DETENT); onModeChange(mode.autoPressed(systemDark)) }
                .semantics { contentDescription = follow }
                .then(ring(autoRing))
                .drawBehind {
                    // A pendulum, 28 of the web's 44 units wide, drawn in a 40-unit box.
                    val u = 28f / 40f * U * density
                    withTransform({ translate(size.width / 2 - 20f * u, size.height / 2 - 20f * u); scale(u, u, Offset.Zero); rotate(swing?.value ?: 0f, Offset(20f, 6f)) }) {
                        val ink = if (auto) p.ink else p.ink2
                        drawLine(ink, Offset(20f, 6f), Offset(20f, 23.4f), 2f, StrokeCap.Round)
                        drawCircle(ink, 4.7f, Offset(20f, 28.2f), style = Stroke(2f))
                    }
                },
        )
    }
}
