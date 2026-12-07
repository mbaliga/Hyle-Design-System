package com.asystemofcells.hyle.component

import android.graphics.BlurMaskFilter
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.asystemofcells.hyle.cells.rememberHyleHaptics

/**
 * The flat disc + white pill toggle (owner's pick from the round-toggle study, 2026-11-20:
 * "the top row of buttons is most my style").
 *
 * Off-state colour carries meaning (owner, 2026-11-20): [HyleDiscOff.Negative] (red) when "off" is
 * itself a negative outcome; [HyleDiscOff.Rest] (grey) when "off" is just the resting state.
 * On is always green. The pill's angle is the other signal: 0° is vertical, positive is clockwise.
 *
 * Measured from the owner's reference image: disc grey #989898 / green #a5be00 / red #ff0404, an
 * inner shadow (about 21% black, blurred ~2.6 units, offset down 2.6 on a 64-unit disc) so the top
 * edge is darkest whatever the pill's angle, a ~9×44 white pill, a faint drop shadow.
 *
 * Size is [HyleControlHeight] square, the same as [HyleField]'s height.
 */
enum class HyleDiscOff { Rest, Negative }

internal const val HYLE_CAP_MILLIS = 180

private val DiscRest = Color(0xFF989898)
private val DiscNegative = Color(0xFFFF0404)
private val DiscOn = Color(0xFFA5BE00) // measured from the reference

private fun offColor(o: HyleDiscOff) = if (o == HyleDiscOff.Negative) DiscNegative else DiscRest

/** Two-state toggle. */
@Composable
fun HyleDiscToggle(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    offTone: HyleDiscOff = HyleDiscOff.Rest,
    description: String? = null,
) {
    val haptics = rememberHyleHaptics()
    DiscFace(
        on = checked, offTone = offTone, enabled = enabled,
        modifier = modifier
            // Interactive only when a callback is given. A display-only disc inside a row that is
            // itself the switch must not claim the Switch role too, or a screen reader finds two.
            .then(
                if (onCheckedChange != null) {
                    Modifier.toggleable(
                        value = checked,
                        enabled = enabled,
                        role = Role.Switch,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onValueChange = { haptics.tap(); onCheckedChange.invoke(it) },
                    )
                } else {
                    Modifier
                },
            )
            .semantics {
                if (description != null) contentDescription = description
                stateDescription = if (checked) "On" else "Off"
            },
    )
}

@Composable
private fun DiscFace(
    on: Boolean,
    offTone: HyleDiscOff,
    enabled: Boolean,
    modifier: Modifier,
) {
    val spec = tween<Float>(HYLE_CAP_MILLIS, easing = EaseOutCubic)
    // Off is the pill flat (90 degrees), on is the pill upright (0).
    val angle by animateFloatAsState(if (on) 0f else 90f, spec, label = "hyleDiscAngle")
    // The green floods out of the disc's centre (and drains back into it), like the row's wash.
    val fillT by animateFloatAsState(if (on) 1f else 0f, tween(380, easing = DiscFillEasing), label = "hyleDiscFill")
    val off = offColor(offTone)
    Canvas(
        modifier
            .size(HyleControlHeight)
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f },
    ) { drawDisc(off, fillT, angle) }
}

private val DiscFillEasing = CubicBezierEasing(0.22f, 0.7f, 0.2f, 1f)

private fun DrawScope.drawDisc(off: Color, fillT: Float, angleDeg: Float) {
    val u = size.minDimension / 64f // the study's 64-unit frame
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = 23.5f * u
    // Resting colour, then the on colour growing out of the centre.
    drawCircle(off, r, c)
    if (fillT > 0.001f) drawCircle(DiscOn, r * fillT.coerceIn(0f, 1f), c)
    // Inner shadow: a blurred black ring just outside the disc, offset down, clipped to the disc.
    val disc = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r)) }
    clipPath(disc) {
        val hole = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(androidx.compose.ui.geometry.Rect(Offset.Zero, size).inflate(30f * u))
            addOval(androidx.compose.ui.geometry.Rect(c + Offset(0f, 3.9f * u), r))
        }
        // Owner's SVG: offset .083 of the disc, blur sigma .083 of the disc, 25% black (BlurMaskFilter radius = sigma / .577).
        blurPath(hole, Color.Black.copy(alpha = 0.25f), 6.8f * u)
    }
    // The pill: 9 × 44, vertical at 0°, rotating clockwise. Its own faint shadow.
    rotate(angleDeg, c) {
        // Owner's SVG pill: 45.33 x 249.33 on a 272 disc = .167 x .917 of the disc (47u), corner .083.
        val pw = 7.83f * u
        val ph = 43.1f * u
        val tl = Offset(c.x - pw / 2f, c.y - ph / 2f)
        blurPath(
            Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        tl.x, tl.y + 3.9f * u, tl.x + pw, tl.y + ph + 3.9f * u,
                        CornerRadius(pw / 2f),
                    ),
                )
            },
            Color.Black.copy(alpha = 0.25f), 6.8f * u,
        )
        drawRoundRect(Color.White, tl, Size(pw, ph), CornerRadius(pw / 2f))
    }
}

/** Kept only so old call sites compile; ignored. */
enum class HyleOnOffLabels { None, YesNo }

/**
 * The app-wide on/off control: [HyleDiscToggle] with the long-standing `HyleOnOffToggle` name and
 * call shape, so existing call sites keep working. The only toggle: the slanted-cap switch and the three-state variants are gone. [labels] is ignored — the round toggle has none; the parameter stays only so
 * old calls compile.
 */
@Composable
fun HyleOnOffToggle(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") labels: HyleOnOffLabels = HyleOnOffLabels.None,
    description: String? = null,
    offTone: HyleDiscOff = HyleDiscOff.Rest,
) = HyleDiscToggle(checked, onCheckedChange, modifier, enabled, offTone, description)

/** Fills [path] with [color] through a Gaussian-ish mask blur (platform paint; Android only). */
internal fun DrawScope.blurPath(path: Path, color: Color, blur: Float) {
    drawIntoCanvas { canvas ->
        val p = android.graphics.Paint().apply {
            isAntiAlias = true
            this.color = color.toArgb()
            maskFilter = BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.nativeCanvas.drawPath(path.asAndroidPath(), p)
    }
}
