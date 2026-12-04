package com.asystemofcells.hyle.cells

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.Glyph

/**
 * The single drawn glyph vocabulary, so state is never hue-only (plan A2). One distinct
 * silhouette each; shapes are paths (see [MarkShapes]), not an icon font. A mark is always
 * paired with a WORD by its caller; the mark itself is semantically hidden unless
 * [HyleMarkCanvas] is given a description.
 *
 * Adding an entry is source-compatible except for consumers with exhaustive `when`s.
 */
enum class HyleMark {
    RUNNING_TRIANGLE, NEEDS_YOU_DASHED_RING, DONE_TICK, FAILED_CROSS, PAUSED_BARS,
    MODIFIED_TILDE, CONFLICT_BOLT, DELETED_MINUS, ADDED_PLUS, STOPPED_ARROW,
    CANCELLED, OFFLINE, UNAVAILABLE_BARRED_CIRCLE, ENDED_UNKNOWN, NOT_LIVE_DASH,
    UNREACHABLE_RING_X, STARTING, DISC, RING, POINTER, TICK_IN_RING, LOCK, ARROW_OUT_OF_BOX,
    WRAP_CONTINUATION;

    companion object {
        /** Provenance glyph to mark: the disc/ring drawn by Hyle's existing [Glyph]. */
        fun fromProvenance(glyph: Glyph): HyleMark = when (glyph) {
            Glyph.FILLED_DISC -> DISC
            Glyph.HOLLOW_RING -> RING
        }
    }
}

/** Standard mark sizes (dp). */
object HyleMarkSize {
    val SMALL: Dp = 10.dp
    val MEDIUM: Dp = 14.dp
    val LARGE: Dp = 20.dp
}

/** Draws [mark] filling the current draw scope's smaller dimension. Usable inside `HyleTabSpec.glyph` lambdas. */
fun DrawScope.drawHyleMark(mark: HyleMark, tint: Color) {
    val unit = size.minDimension / MarkShapes.BOX
    val ox = (size.width - unit * MarkShapes.BOX) / 2f
    val oy = (size.height - unit * MarkShapes.BOX) / 2f
    val sw = Stroke(width = MarkShapes.STROKE * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun pt(p: Pair<Float, Float>) = Offset(ox + p.first * unit, oy + p.second * unit)
    for (prim in MarkShapes.of(mark)) when (prim) {
        is MarkPrim.Fill -> drawPath(Path().apply {
            prim.pts.forEachIndexed { i, p -> val o = pt(p); if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) }
            close()
        }, tint)
        is MarkPrim.Stroke -> drawPath(Path().apply {
            prim.pts.forEachIndexed { i, p -> val o = pt(p); if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) }
            if (prim.closed) close()
        }, tint, style = sw)
        is MarkPrim.Disc -> drawCircle(tint, prim.r * unit, pt(prim.cx to prim.cy))
        is MarkPrim.Ring -> {
            val circ = (2 * Math.PI * prim.r * unit).toFloat()
            val seg = circ / (MarkShapes.DASH_COUNT * 2)
            drawCircle(
                tint, prim.r * unit, pt(prim.cx to prim.cy),
                style = if (prim.dashed) Stroke(
                    width = sw.width, cap = StrokeCap.Butt,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(seg, seg)),
                ) else sw,
            )
        }
    }
}

/**
 * [mark] as a composable. [contentDescription] is REQUIRED (no default) so the caller
 * decides: pass the spoken text when the mark stands alone, or null when a word beside it
 * already speaks (then the mark is hidden from TalkBack).
 */
@Composable
fun HyleMarkCanvas(
    mark: HyleMark,
    tint: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = HyleMarkSize.MEDIUM,
) {
    val sem = if (contentDescription == null) Modifier.clearAndSetSemantics {}
    else Modifier.semantics { this.contentDescription = contentDescription }
    Canvas(modifier.size(size).then(sem)) { drawHyleMark(mark, tint) }
}
