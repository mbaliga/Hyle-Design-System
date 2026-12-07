package com.asystemofcells.hyle.cells

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * The Hyle capsule (owner's `fields` SVG, 2026-12-07). One silhouette for fields, dropdowns and
 * settings rows: a full-height pill, a status slot on the left, an optional control disc on the right.
 *
 * Authored on a 320-unit-tall pill (3547x3351 canvas); everything is scaled by `height / 320`.
 * Disc and badge: r = 136 (inset 24 from the pill edge). Dot: r = 45. Right disc chevrons: #DDDDDD.
 * The wash is a radial gradient from the left slot's centre into the pill colour.
 */
internal enum class FieldGlyph { None, Dot, Star, Alert, Check }

internal class FieldPaint(
    /** Resting pill colour (#F9F9F9 on light). */
    val base: Color,
    /** Left-edge tint that fades into [base]; null = none. */
    val wash: Color? = null,
    /** Fill of the status badge, the dropdown disc and the dot. */
    val badge: Color = Color.White,
    val glyph: FieldGlyph = FieldGlyph.None,
    val glyphColor: Color = Color.Unspecified,
    /** Right-hand disc with the up/down chevrons (dropdown). */
    val chevrons: Boolean = false,
    val chevron: Color = Color(0xFFDDDDDD),
    /** Faint lighter rim around the pill. */
    val rim: Color? = null,
    /** 0..1: how far the wash has spread from the badge (a light switching on). */
    val washT: Float = 1f,
    /** The glyph being left, faded out as [glyphT] rises 0..1. */
    val prevGlyph: FieldGlyph = FieldGlyph.None,
    val prevGlyphColor: Color = Color.Unspecified,
    val glyphT: Float = 1f,
)

internal object FieldGeometry {
    const val H = 320f
    const val DISC_R = 136f
    const val DOT_R = 45f
    const val WASH_FRACTION = 0.55f
    /** Text starts after the status slot: 1.16 pill heights from the left edge. */
    const val TEXT_START_H = 1.16f
    const val STAR_W = 12.766f
    const val STAR =
        "M5.265 13.418L5.451 8.293L1.118 11.042L0 9.085L4.566 6.709L0 4.333L1.118 2.376L5.451 5.125" +
            "L5.265 0H7.501L7.315 5.125L11.648 2.376L12.766 4.333L8.2 6.709L12.766 9.085L11.648 11.042" +
            "L7.315 8.293L7.501 13.418H5.265Z"
}

internal fun DrawScope.drawHyleCapsule(p: FieldPaint) {
    val h = size.height
    val s = h / FieldGeometry.H
    val r = h / 2f
    val pill = CornerRadius(r)
    drawRoundRect(p.base, size = size, cornerRadius = pill)
    p.wash?.let { wash ->
        val t = p.washT.coerceIn(0f, 1f)
        if (t > 0.001f) {
            // The light spreads out of the badge: radius grows from the badge to the full wash, colour fades in with it.
            val radius = r + (size.width * FieldGeometry.WASH_FRACTION - r) * t
            drawRoundRect(
                Brush.radialGradient(
                    0f to wash.copy(alpha = wash.alpha * minOf(1f, t * 1.6f)), 1f to p.base,
                    center = Offset(r, r), radius = radius,
                ),
                size = size, cornerRadius = pill,
            )
        }
    }
    p.rim?.let { drawRoundRect(it, size = size, cornerRadius = pill, style = Stroke(width = (s * 4f).coerceAtLeast(1f))) }

    val left = Offset(r, r)
    if (p.glyphT < 1f) drawGlyph(p.prevGlyph, p.prevGlyphColor, p.badge, left, s, 1f - p.glyphT, 1f - 0.25f * p.glyphT)
    drawGlyph(p.glyph, p.glyphColor, p.badge, left, s, p.glyphT, 0.75f + 0.25f * p.glyphT)

    if (p.chevrons) {
        val right = Offset(size.width - r, r)
        drawCircle(p.badge, FieldGeometry.DISC_R * s, right)
        val up = Path().apply {
            moveTo(right.x - 48f * s, right.y - 10.5f * s); lineTo(right.x, right.y - 58f * s)
            lineTo(right.x + 48f * s, right.y - 10.5f * s); close()
        }
        val down = Path().apply {
            moveTo(right.x - 48f * s, right.y + 10f * s); lineTo(right.x, right.y + 57.5f * s)
            lineTo(right.x + 48f * s, right.y + 10f * s); close()
        }
        drawPath(up, p.chevron); drawPath(down, p.chevron)
    }
}

/** One badge glyph at [alpha] and [scale] (about the badge centre); the white disc is drawn for the status glyphs. */
private fun DrawScope.drawGlyph(g: FieldGlyph, color: Color, badge: Color, c: Offset, s: Float, alpha: Float, scale: Float) {
    if (g == FieldGlyph.None || alpha <= 0.001f) return
    val discR = FieldGeometry.DISC_R * s
    val k = s * scale
    when (g) {
        FieldGlyph.Dot -> drawCircle(badge.copy(alpha = alpha), FieldGeometry.DOT_R * k, c)
        FieldGlyph.Alert -> {
            drawCircle(badge.copy(alpha = alpha), discR, c)
            val barW = 14f * k
            drawRoundRect(color.copy(alpha = alpha), Offset(c.x - barW / 2f, c.y - 53f * k), Size(barW, 75f * k), CornerRadius(barW / 2f))
            drawCircle(color.copy(alpha = alpha), 9.2f * k, Offset(c.x, c.y + 43f * k))
        }
        FieldGlyph.Check -> {
            drawCircle(badge.copy(alpha = alpha), discR, c)
            val path = Path().apply {
                moveTo(c.x - 45f * k, c.y + 29.5f * k)
                lineTo(c.x - 7.6f * k, c.y + 51f * k)
                lineTo(c.x + 45f * k, c.y - 40f * k)
            }
            drawPath(path, color.copy(alpha = alpha), style = Stroke(width = 20f * k, cap = StrokeCap.Butt, join = StrokeJoin.Miter))
        }
        FieldGlyph.Star -> {
            // A mandatory field keeps its badge: white disc with the violet star.
            drawCircle(badge.copy(alpha = alpha), discR, c)
            val kk = (56f * k) / FieldGeometry.STAR_W
            drawPath(CellPaths.scaled(FieldGeometry.STAR, kk, dx = c.x - 28f * k, dy = c.y - 28f * k), color.copy(alpha = alpha))
        }
        FieldGlyph.None -> Unit
    }
}

/**
 * Animates a capsule between states: the wash spreads out of the badge like a light coming on (and
 * drains back into it going off, keeping its last colour while it fades), and the badge glyph
 * cross-fades and scales. [target] is the resolved paint for the current state.
 */
@Composable
internal fun rememberCapsuleAnim(target: FieldPaint, washMillis: Int = 420, glyphMillis: Int = 240): FieldPaint {
    val lastWashHolder = remember { arrayOfNulls<Color>(1) }
    if (target.wash != null) lastWashHolder[0] = target.wash
    val washT by animateFloatAsState(if (target.wash != null) 1f else 0f, tween(washMillis, easing = FastOutSlowInEasing), label = "capsuleWash")

    var shown by remember { mutableStateOf(target.glyph) }
    var prev by remember { mutableStateOf(FieldGlyph.None) }
    var prevColor by remember { mutableStateOf(Color.Unspecified) }
    var shownColor by remember { mutableStateOf(target.glyphColor) }
    val glyphT = remember { Animatable(1f) }
    LaunchedEffect(target.glyph) {
        if (target.glyph != shown) {
            prev = shown; prevColor = shownColor
            shown = target.glyph; shownColor = target.glyphColor
            glyphT.snapTo(0f)
            glyphT.animateTo(1f, tween(glyphMillis, easing = FastOutSlowInEasing))
        }
    }
    val t = glyphT.value
    return FieldPaint(
        base = target.base, wash = lastWashHolder[0], badge = target.badge, glyph = shown, glyphColor = shownColor,
        chevrons = target.chevrons, chevron = target.chevron, rim = target.rim,
        washT = washT, prevGlyph = prev, prevGlyphColor = prevColor, glyphT = t,
    )
}
