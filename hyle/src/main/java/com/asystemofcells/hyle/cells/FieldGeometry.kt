package com.asystemofcells.hyle.cells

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
    // Pill + wash.
    drawRoundRect(p.base, size = size, cornerRadius = pill)
    p.wash?.let { wash ->
        drawRoundRect(
            Brush.radialGradient(
                0f to wash, 1f to p.base,
                center = Offset(r, r), radius = size.width * FieldGeometry.WASH_FRACTION,
            ),
            size = size, cornerRadius = pill,
        )
    }
    p.rim?.let { drawRoundRect(it, size = size, cornerRadius = pill, style = Stroke(width = 1.dp1(s))) }

    val left = Offset(r, r)
    val discR = FieldGeometry.DISC_R * s
    when (p.glyph) {
        FieldGlyph.Dot -> drawCircle(p.badge, FieldGeometry.DOT_R * s, left)
        FieldGlyph.Alert -> {
            drawCircle(p.badge, discR, left)
            val barW = 14f * s; val barTop = left.y - 53f * s; val barH = 75f * s
            drawRoundRect(p.glyphColor, Offset(left.x - barW / 2f, barTop), Size(barW, barH), CornerRadius(barW / 2f))
            drawCircle(p.glyphColor, 9.2f * s, Offset(left.x, left.y + 43f * s))
        }
        FieldGlyph.Check -> {
            drawCircle(p.badge, discR, left)
            val path = Path().apply {
                moveTo(left.x - 45f * s, left.y + 29.5f * s)
                lineTo(left.x - 7.6f * s, left.y + 51f * s)
                lineTo(left.x + 45f * s, left.y - 40f * s)
            }
            drawPath(path, p.glyphColor, style = Stroke(width = 20f * s, cap = StrokeCap.Butt, join = StrokeJoin.Miter))
        }
        FieldGlyph.Star -> {
            val k = (28f * s) / FieldGeometry.STAR_W
            drawPath(
                CellPaths.scaled(FieldGeometry.STAR, k, dx = left.x - 14f * s, dy = left.y - 14f * s),
                p.glyphColor,
            )
        }
        FieldGlyph.None -> Unit
    }
    if (p.chevrons) {
        val right = Offset(size.width - r, r)
        drawCircle(p.badge, discR, right)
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

private fun Float.dp1(s: Float) = 1f.coerceAtLeast(s * 4f)
