package com.asystemofcells.hyle.cells

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Brush

/**
 * The Hyle field, from the owner's `fields.html` (2026-12-06). Authored in an 80-unit-tall
 * box; everything here is in those units and scaled by `height / 80`.
 *
 * Silhouette: a left cap (40 wide, 10 radius) sheared by -9.93 degrees about its centre, plus a
 * square-left body from x = 24 with 10 radius on the right. Both share one fill, with a 3-unit
 * inner top shadow. A 14x66 indicator rides the left edge: it is the state light (idle = hidden
 * on dark / pale on light, selected = accent, error = red + a dot below it, disabled = melted
 * into the fill). The required star sits right-anchored at 16.2 from the edge, 33 from the top.
 */
internal object FieldGeometry {
    const val H = 80f
    const val CAP_X = 14f
    const val CAP_W = 40f
    const val BODY_X = 24f
    const val RADIUS = 10f
    /** tan(9.93 deg): the cap's lean. */
    const val SKEW = 0.17499f
    /** Text inset from the box's left edge, and from its right edge (clears the star). */
    const val TEXT_START = 40f
    const val TEXT_END = 48f
    const val STAR_RIGHT = 16.2f
    const val STAR_TOP = 33f
    const val STAR_W = 12.766f

    const val BAR =
        "M0 6.7943C0 3.0419 3.0419 0 6.7943 0C11.0548 0 14.2641 3.876 13.4693 8.0617L5.9473 47.677" +
            "C5.2681 51.255 0 50.759 0 47.118V6.7943Z"
    const val DOT =
        "M0 57.729C0 56.222 1.222 55 2.7295 55C4.4324 55 5.7196 56.542 5.415 58.218L4.3255 64.21" +
            "C4.137 65.246 3.2341 66 2.1803 66C0.9762 66 0 65.024 0 63.82V57.729Z"
    const val STAR =
        "M5.265 13.418L5.451 8.293L1.118 11.042L0 9.085L4.566 6.709L0 4.333L1.118 2.376L5.451 5.125" +
            "L5.265 0H7.501L7.315 5.125L11.648 2.376L12.766 4.333L8.2 6.709L12.766 9.085L11.648 11.042" +
            "L7.315 8.293L7.501 13.418H5.265Z"
}

/** Everything the field's paint depends on, resolved by the caller from the theme. */
internal class FieldPaint(
    val fill: Color,
    val bar: Color,
    /** Non-null = selected/focused: a 1px inner ring on the cap and body (light theme). */
    val ring: Color? = null,
    /** Non-null = error: draws the dot beneath the bar in this colour. */
    val dot: Color? = null,
    val star: Color? = null,
    val dotShadow: Boolean = false,
)

internal fun DrawScope.drawHyleField(p: FieldPaint, sheared: Boolean = true) {
    val s = size.height / FieldGeometry.H
    val r = FieldGeometry.RADIUS * s
    val cap = Path().apply {
        addRoundRect(
            RoundRect(
                FieldGeometry.CAP_X * s, 0f, (FieldGeometry.CAP_X + FieldGeometry.CAP_W) * s, size.height,
                CornerRadius(r),
            ),
        )
    }
    val zero = CornerRadius.Zero
    val body = Path().apply {
        addRoundRect(
            RoundRect(
                FieldGeometry.BODY_X * s, 0f, size.width, size.height,
                topLeftCornerRadius = zero, topRightCornerRadius = CornerRadius(r),
                bottomRightCornerRadius = CornerRadius(r), bottomLeftCornerRadius = zero,
            ),
        )
    }
    val top = Brush.verticalGradient(
        0f to Color.Black.copy(alpha = 0.05f), 1f to Color.Transparent,
        startY = 0f, endY = 3f * s,
    )
    val canvas = drawContext.canvas
    val cx = (FieldGeometry.CAP_X + FieldGeometry.CAP_W / 2f) * s
    val cy = size.height / 2f
    fun layer(shape: Path, skew: Boolean) {
        canvas.save()
        if (skew && sheared) {
            canvas.translate(cx, cy); canvas.skew(-FieldGeometry.SKEW, 0f); canvas.translate(-cx, -cy)
        }
        drawPath(shape, p.fill)
        drawPath(shape, top)
        p.ring?.let { ring -> clipPath(shape) { drawPath(shape, ring, style = Stroke(width = 2f * density.coerceAtLeast(1f) / 1f)) } }
        canvas.restore()
    }
    layer(cap, skew = true)
    layer(body, skew = false)
    drawPath(CellPaths.scaled(FieldGeometry.BAR, s), p.bar)
    p.dot?.let { dot ->
        if (p.dotShadow) drawPath(CellPaths.scaled(FieldGeometry.DOT, s, dy = 4f * s * 0.5f), Color.Black.copy(alpha = 0.25f))
        drawPath(CellPaths.scaled(FieldGeometry.DOT, s), dot)
    }
    p.star?.let { sc ->
        drawPath(
            CellPaths.scaled(
                FieldGeometry.STAR, s,
                dx = size.width - (FieldGeometry.STAR_RIGHT + FieldGeometry.STAR_W) * s,
                dy = FieldGeometry.STAR_TOP * s,
            ),
            sc,
        )
    }
}
