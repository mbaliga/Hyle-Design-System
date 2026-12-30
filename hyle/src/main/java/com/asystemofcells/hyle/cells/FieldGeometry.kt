package com.asystemofcells.hyle.cells

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * The Hyle capsule (owner's `fields` SVG, 2026-12-07). One silhouette for fields, dropdowns and
 * settings rows: a full-height pill, a status slot on the left, an optional control disc on the right.
 *
 * Authored on a 320-unit-tall pill; everything is scaled by `height / 320`.
 * Disc and badge: r = 136 (inset 24 from the pill edge). Dot: r = 45; a country flag replaces the
 * dot at r = 64. Disabled: a horizontal capsule (130 x 45) instead of the dot. Right disc chevrons: #DDDDDD.
 * The wash is a radial gradient from the left slot's centre into the pill colour; how far it
 * reaches depends on the state ([FieldPaint.washFraction], a share of the badge-to-far-corner ray).
 */
internal enum class FieldGlyph { None, Dot, Star, Alert, Check, Off }

internal class FieldPaint(
    /** Resting pill colour (#F9F9F9 on light). */
    val base: Color,
    /** Tint at the badge centre that fades into [base]; null = none. */
    val wash: Color? = null,
    /** How far the wash reaches, as a share of the ray from the badge centre to the far corner. */
    val washFraction: Float = FieldGeometry.WASH_FOCUS,
    /** When above 0, the wash reaches this many pill heights from the badge centre instead (a fixed glow). */
    val washReachH: Float = 0f,
    /** Fill of the status badge, the dropdown disc and the dot. */
    val badge: Color = Color.White,
    /** The line round the dot, strong enough to find the field by. */
    val edge: Color? = null,
    val glyph: FieldGlyph = FieldGlyph.None,
    val glyphColor: Color = Color.Unspecified,
    /** Round flag drawn in place of the dot (only with [FieldGlyph.Dot]). */
    val flag: Painter? = null,
    /** Right-hand disc with the up/down chevrons (dropdown). */
    val chevrons: Boolean = false,
    val chevron: Color = Color(0xFFDDDDDD),
    /** Faint lighter rim around the pill. */
    val rim: Color? = null,
    /** Keyboard focus ring colour (drawn 2dp outside the pill); null = none. */
    val ring: Color? = null,
    /** 0..1: how far the wash has spread from the badge (a light switching on). */
    val washT: Float = 1f,
    /** 0..1: the wash's opacity. It arrives at once and drains over a third of a second. */
    val washAlpha: Float = 1f,
    /** The glyph being left, faded out as [glyphT] rises 0..1. */
    val prevGlyph: FieldGlyph = FieldGlyph.None,
    val prevGlyphColor: Color = Color.Unspecified,
    val prevFlag: Painter? = null,
    val glyphT: Float = 1f,
    /** The three amounts above while they move. They are read as the field is drawn, so nothing is composed again for a frame. */
    val moving: FieldMotion? = null,
)

internal class FieldMotion(val wash: androidx.compose.runtime.State<Float>, val alpha: androidx.compose.runtime.State<Float>, val glyph: androidx.compose.runtime.State<Float>)

internal object FieldGeometry {
    const val H = 320f
    const val DISC_R = 136f
    const val DOT_R = 45f
    const val FLAG_R = 85f
    /** Radius of the filled status circle (error, valid): .53 of the pill height. */
    const val STATUS_R = 85f

    /** Wash reach per state (share of the badge-to-far-corner ray), measured from the owner's SVG. */
    const val WASH_ERROR = 0.78f
    const val WASH_FOCUS = 0.55f
    const val WASH_ROW_ON = 0.59f
    /** A settings row that is on: a fixed glow around the dot, 222 of the 320-unit height (the owner's row SVG). */
    const val WASH_ROW_REACH_H = 222f / 320f

    /** Text starts after the status slot: 1.08 pill heights from the left edge. */
    const val TEXT_START_H = 1.08f

    /** Value and label text is 0.445 of the pill height; the error hint is 0.25. */
    const val TEXT_H = 0.445f
    const val HINT_H = 0.25f

    /** The error hint ends this many pill heights from the right edge. */
    const val HINT_END_H = 0.35f

    /** The mandatory star, authored centred on (533, 670), about 110 units wide. */
    const val STAR_CX = 533f
    const val STAR_CY = 670f
    const val STAR =
        "M506.916 719.965C504.277 723.401 499.382 724.112 495.875 721.569C492.241 718.934 491.485 713.825 " +
            "494.201 710.251L516.585 680.798C518.239 678.621 517.271 675.464 514.682 674.588L483.272 663.964" +
            "C479.214 662.592 476.968 658.254 478.192 654.147C479.47 649.855 484.035 647.461 488.293 648.849" +
            "L519.88 659.15C522.466 659.993 525.12 658.066 525.12 655.347V622C525.12 617.582 528.781 614 " +
            "533.2 614C537.618 614 541.279 617.582 541.279 622V655.334C541.279 658.057 543.94 659.984 " +
            "546.527 659.134L578.032 648.786C582.198 647.418 586.71 649.72 588.123 653.871C589.547 658.052 " +
            "587.333 662.659 583.152 664.084L552.319 674.59C549.743 675.468 548.777 678.606 550.412 680.781" +
            "L572.58 710.259C575.268 713.834 574.469 718.943 570.847 721.568C567.353 724.102 562.446 723.43 " +
            "559.799 720.02L536.376 689.835C534.77 687.765 531.64 687.773 530.044 689.851L506.916 719.965Z"
}

/**
 * The pill, its wash and rim; then [drawCapsuleChrome].
 *
 * [line] is the height of one line of the field. A field that has grown past it keeps the ends and the
 * badge of a single line, level with the first one: scaled to the whole height, the dot ran under the text.
 */
internal fun DrawScope.drawHyleCapsule(p: FieldPaint, line: Float = size.height) {
    val h = min(size.height, line)
    val s = h / FieldGeometry.H
    val r = h / 2f
    val pill = CornerRadius(r)
    p.ring?.let {
        val o = 2f * density
        drawRoundRect(it, Offset(-o, -o), Size(size.width + 2 * o, size.height + 2 * o), CornerRadius(r + o), style = Stroke(width = 2f * density))
    }
    drawRoundRect(p.base, size = size, cornerRadius = pill)
    p.wash?.let { wash ->
        val t = (p.moving?.wash?.value ?: p.washT).coerceIn(0f, 1f)
        val alpha = p.moving?.alpha?.value ?: p.washAlpha
        if (t > 0.001f && alpha > 0.001f) {
            // The light spreads out of the badge: the solid centre grows until it has reached its share of
            // the ray to the far corner. The tint is at full strength from the first frame.
            val ray = hypot(size.width - r, r)
            val reach = if (p.washReachH > 0f) h * p.washReachH else ray * p.washFraction
            val radius = max(1f, reach * t)
            drawRoundRect(
                Brush.radialGradient(
                    0f to wash.copy(alpha = wash.alpha * alpha), 1f to p.base,
                    center = Offset(if (layoutDirection == LayoutDirection.Rtl) size.width - r else r, r), radius = radius,
                ),
                size = size, cornerRadius = pill,
            )
        }
    }
    p.rim?.let { drawRoundRect(it, size = size, cornerRadius = pill, style = Stroke(width = (s * 4f).coerceAtLeast(1f))) }
    drawCapsuleChrome(p, size.width, h)
}

/** Badge glyph where the words start and disc where they end, for a pill of [width] x [h] whose top-left is the current origin. */
internal fun DrawScope.drawCapsuleChrome(p: FieldPaint, width: Float, h: Float) {
    val s = h / FieldGeometry.H
    val r = h / 2f
    val rtl = layoutDirection == LayoutDirection.Rtl
    val left = Offset(if (rtl) width - r else r, r)
    val shown = p.moving?.glyph?.value ?: p.glyphT
    if (shown < 1f) drawGlyph(p.prevGlyph, p.prevGlyphColor, p.prevFlag, p.badge, p.edge, left, s, 1f - shown, 1f - 0.25f * shown)
    drawGlyph(p.glyph, p.glyphColor, p.flag, p.badge, p.edge, left, s, shown, 0.75f + 0.25f * shown)

    if (p.chevrons) {
        val right = Offset(if (rtl) r else width - r, r)
        drawCircle(p.badge, FieldGeometry.DISC_R * s, right)
        // Two triangles, symmetric about the disc centre.
        val up = Path().apply {
            moveTo(right.x - 48f * s, right.y - 10.25f * s); lineTo(right.x, right.y - 57.75f * s)
            lineTo(right.x + 48f * s, right.y - 10.25f * s); close()
        }
        val down = Path().apply {
            moveTo(right.x - 48f * s, right.y + 10.25f * s); lineTo(right.x, right.y + 57.75f * s)
            lineTo(right.x + 48f * s, right.y + 10.25f * s); close()
        }
        drawPath(up, p.chevron); drawPath(down, p.chevron)
    }
}

/** One badge glyph at [alpha] and [scale] (about the badge centre); the white disc is drawn for the status glyphs. */
private fun DrawScope.drawGlyph(g: FieldGlyph, color: Color, flag: Painter?, badge: Color, edge: Color?, c: Offset, s: Float, alpha: Float, scale: Float) {
    if (g == FieldGlyph.None || alpha <= 0.001f) return
    val k = s * scale
    when (g) {
        FieldGlyph.Dot -> if (flag != null) {
            val d = 2f * FieldGeometry.FLAG_R * k
            translate(c.x - d / 2f, c.y - d / 2f) { with(flag) { draw(Size(d, d), alpha) } }
            drawCircle(Color.Black.copy(alpha = 0.14f * alpha), FieldGeometry.FLAG_R * k, c, style = Stroke(width = 2f * k))
        } else {
            drawCircle(badge.copy(alpha = alpha), FieldGeometry.DOT_R * k, c)
            if (edge != null) drawCircle(edge.copy(alpha = alpha), FieldGeometry.DOT_R * k, c, style = Stroke(width = max(density, 6f * k)))
        }
        FieldGlyph.Off -> {
            // Disabled: a horizontal capsule with rounded ends where the dot would be.
            val w = 130f * k
            val hh = 45.33f * k
            drawRoundRect(badge.copy(alpha = alpha), Offset(c.x - w / 2f, c.y - hh / 2f), Size(w, hh), CornerRadius(hh / 2f))
            if (edge != null) drawRoundRect(edge.copy(alpha = alpha), Offset(c.x - w / 2f, c.y - hh / 2f), Size(w, hh), CornerRadius(hh / 2f), style = Stroke(width = max(density, 6f * k)))
        }
        FieldGlyph.Alert -> {
            // A smaller filled circle (85 units) with a white mark, scaled .625 from the old badge version.
            drawCircle(color.copy(alpha = alpha), FieldGeometry.STATUS_R * k, c)
            val barW = 8.8f * k
            drawRoundRect(Color.White.copy(alpha = alpha), Offset(c.x - barW / 2f, c.y - 33f * k), Size(barW, 47f * k), CornerRadius(barW / 2f))
            drawCircle(Color.White.copy(alpha = alpha), 5.75f * k, Offset(c.x, c.y + 27f * k))
        }
        FieldGlyph.Check -> {
            drawCircle(color.copy(alpha = alpha), FieldGeometry.STATUS_R * k, c)
            val path = Path().apply {
                moveTo(c.x - 28f * k, c.y + 18.4f * k)
                lineTo(c.x - 4.75f * k, c.y + 31.9f * k)
                lineTo(c.x + 28f * k, c.y - 25f * k)
            }
            drawPath(path, Color.White.copy(alpha = alpha), style = Stroke(width = 13f * k, cap = StrokeCap.Butt, join = StrokeJoin.Miter))
        }
        FieldGlyph.Star -> {
            // A mandatory field shows a bare violet asterisk on the pill, no disc (.88 of the old size).
            val ks = k * 0.88f
            drawPath(
                CellPaths.scaled(FieldGeometry.STAR, ks, dx = c.x - FieldGeometry.STAR_CX * ks, dy = c.y - FieldGeometry.STAR_CY * ks),
                color.copy(alpha = alpha),
            )
        }
        FieldGlyph.None -> Unit
    }
}

private val WashEasing = CubicBezierEasing(0.22f, 0.7f, 0.2f, 1f)

/**
 * Animates a capsule between states: the wash spreads out of the badge like a light coming on (640ms),
 * is at full strength from the first frame, and drains back into the badge going off (keeping its
 * last colour and reach while it fades). The badge glyph (and any flag) cross-fades and scales.
 * [target] is the resolved paint for the current state.
 */
@Composable
internal fun rememberCapsuleAnim(target: FieldPaint, glyphMillis: Int = 240): FieldPaint {
    val lastWash = remember { arrayOfNulls<Color>(1) }
    val lastFraction = remember { FloatArray(2) { if (it == 0) target.washFraction else target.washReachH } }
    if (target.wash != null) { lastWash[0] = target.wash; lastFraction[0] = target.washFraction; lastFraction[1] = target.washReachH }
    val on = target.wash != null
    val washT = animateFloatAsState(if (on) 1f else 0f, tween(640, easing = WashEasing), label = "capsuleWash")
    val washA = animateFloatAsState(if (on) 1f else 0f, tween(if (on) 50 else 360, easing = LinearEasing), label = "capsuleWashAlpha")

    var shown by remember { mutableStateOf(target.glyph) }
    var shownFlag by remember { mutableStateOf(target.flag) }
    var shownColor by remember { mutableStateOf(target.glyphColor) }
    var prev by remember { mutableStateOf(FieldGlyph.None) }
    var prevFlag by remember { mutableStateOf<Painter?>(null) }
    var prevColor by remember { mutableStateOf(Color.Unspecified) }
    val glyphT = remember { Animatable(1f) }
    LaunchedEffect(target.glyph, target.flag, target.glyphColor) {
        if (target.glyph != shown || target.flag !== shownFlag || target.glyphColor != shownColor) {
            prev = shown; prevFlag = shownFlag; prevColor = shownColor
            shown = target.glyph; shownFlag = target.flag; shownColor = target.glyphColor
            glyphT.snapTo(0f)
            glyphT.animateTo(1f, tween(glyphMillis, easing = FastOutSlowInEasing))
        }
    }
    val moving = remember { FieldMotion(washT, washA, glyphT.asState()) }
    return FieldPaint(
        base = target.base, wash = lastWash[0], washFraction = lastFraction[0], washReachH = lastFraction[1], badge = target.badge, edge = target.edge,
        glyph = shown, glyphColor = shownColor, flag = shownFlag,
        chevrons = target.chevrons, chevron = target.chevron, rim = target.rim, ring = target.ring,
        moving = moving,
        prevGlyph = prev, prevGlyphColor = prevColor, prevFlag = prevFlag,
    )
}
