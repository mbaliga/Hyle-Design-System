package com.asystemofcells.hyle.cells

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.theme.HyleSlope
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.tokens.HyleTokens

/** KNOWN = n of m discrete segments; UNKNOWN = one striped bar plus the words AMOUNT NOT KNOWN. */
enum class HyleMeterMode { KNOWN, UNKNOWN }

/** Result of [HyleMeterLogic.planSegments]: draw [segments] cells, the first [filled] solid. */
data class HyleSegmentPlan(val segments: Int, val filled: Int)

/** One diagonal stripe, in px of the area it fills: from (x0,y0) at the top to (x1,y1) at the bottom. */
data class HyleStripe(val x0: Float, val y0: Float, val x1: Float, val y1: Float)

/** Pure meter and stripe logic (plan B9), JVM-tested. */
object HyleMeterLogic {
    const val MAX_SEGMENTS = 12
    const val UNKNOWN_WORDS = "AMOUNT NOT KNOWN"

    /**
     * One segment per unit up to [maxSegments]. Beyond that, [maxSegments] segments, each standing for
     * total/[maxSegments] units; a segment is filled only when fully done (floor), so partial work never
     * looks complete and `filled == segments` only when done == total. Out-of-range input is clamped;
     * total <= 0 gives no segments. (The plan's "each = ceil(40/12)" gives 10 not 12 segments, so the
     * proportional rule is used; the text twin carries the exact count.)
     */
    fun planSegments(done: Int, total: Int, maxSegments: Int = MAX_SEGMENTS): HyleSegmentPlan {
        if (total <= 0 || maxSegments <= 0) return HyleSegmentPlan(0, 0)
        val d = done.coerceIn(0, total)
        if (total <= maxSegments) return HyleSegmentPlan(total, d)
        val filled = ((d.toLong() * maxSegments) / total).toInt()
        return HyleSegmentPlan(maxSegments, filled)
    }

    /** "3 of 7 regions resolved". [done] is clamped to 0..[total]. */
    fun meterTwin(done: Int, total: Int, unit: String): String {
        val t = total.coerceAtLeast(0)
        val d = done.coerceIn(0, t)
        return if (unit.isBlank()) "$d of $t" else "$d of $t $unit"
    }

    /** UNKNOWN is the only way to say "no fraction"; known mode needs total > 0. */
    fun effectiveMode(requested: HyleMeterMode, total: Int): HyleMeterMode =
        if (requested == HyleMeterMode.UNKNOWN || total <= 0) HyleMeterMode.UNKNOWN else HyleMeterMode.KNOWN

    /** Visible text under the bar: the twin when known, the fixed words when not. */
    fun visibleText(mode: HyleMeterMode, twin: String): String =
        if (mode == HyleMeterMode.UNKNOWN) UNKNOWN_WORDS else twin

    /**
     * Diagonal stripes covering a [width] x [height] area every [period] px, leaning like every new
     * Hyle edge ([HyleSlope.SHARED]). Starts left of 0 and runs past [width] so the corners are
     * covered (stripe tops are never left of the area's left edge); the caller clips. Non-positive input gives none.
     */
    fun stripes(width: Float, height: Float, period: Float, slope: Float = HyleSlope.SHARED): List<HyleStripe> {
        if (width <= 0f || height <= 0f || period <= 0f) return emptyList()
        val run = height * slope
        val out = ArrayList<HyleStripe>()
        // Start far enough left that the top-left corner is covered, run until the bottom edge passes [width].
        var x = -period * kotlin.math.ceil(run / period)
        while (true) {
            out += HyleStripe(x + run, 0f, x, height)  // "/" lean, top further right
            if (x >= width) break
            x += period
        }
        return out
    }
}

/**
 * Diagonal stripe fill behind content: the "amount not known" texture, also reusable by core's
 * budget meter. Stripes lean at [HyleSlope.SHARED]. Texture only: a word must accompany it.
 */
fun Modifier.hyleStripes(color: Color, period: Dp = 8.dp, thickness: Dp = 4.dp): Modifier =
    this.clipToBounds().drawBehind {
        val p = period.toPx()
        val sw = thickness.toPx()
        for (s in HyleMeterLogic.stripes(size.width, size.height, p)) {
            drawLine(color, Offset(s.x0, s.y0), Offset(s.x1, s.y1), strokeWidth = sw, cap = StrokeCap.Butt)
        }
    }

/**
 * Count meter: KNOWN draws filled (solid) and hollow (outlined) segments; UNKNOWN one striped bar
 * with the words AMOUNT NOT KNOWN. [textTwin] ("3 of 7 regions resolved") is shown AND spoken.
 * Display only; not interactive. Segment colour is secondary: solid vs outlined is the signal.
 */
@Composable
fun HyleSegmentedMeter(
    done: Int,
    total: Int,
    textTwin: String,
    modifier: Modifier = Modifier,
    mode: HyleMeterMode = HyleMeterMode.KNOWN,
) {
    val c = LocalHyleColors.current
    val roles = LocalHyleRoles.current
    val eff = HyleMeterLogic.effectiveMode(mode, total)
    val plan = HyleMeterLogic.planSegments(done, total)
    val text = HyleMeterLogic.visibleText(eff, textTwin)
    val d = done.coerceIn(0, total.coerceAtLeast(0))
    Column(
        modifier.clearAndSetSemantics {
            contentDescription = text
            stateDescription = text
            progressBarRangeInfo = if (eff == HyleMeterMode.KNOWN)
                ProgressBarRangeInfo(d.toFloat(), 0f..total.toFloat(), 0)
            else ProgressBarRangeInfo.Indeterminate
        },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (eff == HyleMeterMode.KNOWN) {
            Row(Modifier.fillMaxWidth().height(SEGMENT_HEIGHT), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (i in 0 until plan.segments) Segment(i < plan.filled, c.violet, c.textMid)
            }
        } else {
            Canvas(Modifier.fillMaxWidth().height(SEGMENT_HEIGHT).hyleStripes(roles.controlEdge)) {
                drawRoundRect(roles.controlEdge, cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(1.dp.toPx()))
            }
        }
        Text(
            text,
            color = c.textMid,
            fontSize = HyleTokens.Dimension.fontSizeLabel.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = if (eff == HyleMeterMode.UNKNOWN) 0.6.sp else 0.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

private val SEGMENT_HEIGHT = 8.dp

@Composable
private fun RowScope.Segment(filled: Boolean, fill: Color, edge: Color) {
    Canvas(Modifier.weight(1f).height(SEGMENT_HEIGHT)) {
        val r = CornerRadius(2.dp.toPx())
        if (filled) drawRoundRect(fill, cornerRadius = r)
        else {
            val sw = 1.dp.toPx()
            drawRoundRect(edge, Offset(sw / 2, sw / 2), Size(size.width - sw, size.height - sw), r, style = Stroke(sw))
        }
    }
}
