package com.asystemofcells.hyle.cells

/**
 * Pure path data for [HyleMark] (plan A2). Shapes are authored in a 10 x 10 unit box as a
 * handful of primitives, so the SAME data feeds the Compose drawer and a Compose-free
 * rasteriser used by `HyleMarkTableTest` to prove no two marks share a silhouette.
 */
sealed interface MarkPrim {
    /** Open or closed polyline stroked at [MarkShapes.STROKE]. */
    data class Stroke(val pts: List<Pair<Float, Float>>, val closed: Boolean = false) : MarkPrim
    /** Filled polygon. */
    data class Fill(val pts: List<Pair<Float, Float>>) : MarkPrim
    data class Disc(val cx: Float, val cy: Float, val r: Float) : MarkPrim
    data class Ring(val cx: Float, val cy: Float, val r: Float, val dashed: Boolean = false) : MarkPrim
}

object MarkShapes {
    const val BOX = 10f
    const val STROKE = 1.2f
    /** Number of dashes around a dashed ring (on/off pairs). */
    const val DASH_COUNT = 8

    private fun s(vararg p: Float, closed: Boolean = false): MarkPrim.Stroke =
        MarkPrim.Stroke(p.toList().chunked(2).map { it[0] to it[1] }, closed)

    private fun f(vararg p: Float): MarkPrim.Fill =
        MarkPrim.Fill(p.toList().chunked(2).map { it[0] to it[1] })

    fun of(mark: HyleMark): List<MarkPrim> = when (mark) {
        HyleMark.RUNNING_TRIANGLE -> listOf(f(2.5f, 1.5f, 8.5f, 5f, 2.5f, 8.5f))
        HyleMark.NEEDS_YOU_DASHED_RING -> listOf(MarkPrim.Ring(5f, 5f, 3.8f, dashed = true))
        HyleMark.DONE_TICK -> listOf(s(1.8f, 5.4f, 4.2f, 7.8f, 8.4f, 2.4f))
        HyleMark.FAILED_CROSS -> listOf(s(2f, 2f, 8f, 8f), s(8f, 2f, 2f, 8f))
        HyleMark.PAUSED_BARS -> listOf(f(2.5f, 2f, 4.2f, 2f, 4.2f, 8f, 2.5f, 8f), f(5.8f, 2f, 7.5f, 2f, 7.5f, 8f, 5.8f, 8f))
        HyleMark.MODIFIED_TILDE -> listOf(s(1.2f, 5.8f, 3.2f, 3.6f, 5f, 5f, 6.8f, 6.4f, 8.8f, 4.2f))
        HyleMark.CONFLICT_BOLT -> listOf(f(5.8f, 0.8f, 2.4f, 5.6f, 4.8f, 5.6f, 4.2f, 9.2f, 7.8f, 4.2f, 5.4f, 4.2f))
        HyleMark.DELETED_MINUS -> listOf(s(2f, 5f, 8f, 5f))
        HyleMark.ADDED_PLUS -> listOf(s(2f, 5f, 8f, 5f), s(5f, 2f, 5f, 8f))
        HyleMark.STOPPED_ARROW -> listOf(s(1.2f, 5f, 6.4f, 5f), s(4.4f, 3f, 6.4f, 5f, 4.4f, 7f), s(8.6f, 1.8f, 8.6f, 8.2f))
        HyleMark.CANCELLED -> listOf(s(2f, 8f, 8f, 2f))
        HyleMark.OFFLINE -> listOf(MarkPrim.Ring(5f, 5f, 3.8f), s(3.2f, 5f, 6.8f, 5f))
        HyleMark.UNAVAILABLE_BARRED_CIRCLE -> listOf(MarkPrim.Ring(5f, 5f, 3.8f), s(2.3f, 7.7f, 7.7f, 2.3f))
        HyleMark.ENDED_UNKNOWN -> listOf(s(2f, 2f, 8f, 2f, 8f, 8f, 2f, 8f, closed = true), MarkPrim.Disc(5f, 5f, 0.9f))
        HyleMark.NOT_LIVE_DASH -> listOf(s(1f, 8f, 3f, 8f), s(4f, 8f, 6f, 8f), s(7f, 8f, 9f, 8f))
        HyleMark.UNREACHABLE_RING_X -> listOf(MarkPrim.Ring(5f, 5f, 3.8f), s(3.6f, 3.6f, 6.4f, 6.4f), s(6.4f, 3.6f, 3.6f, 6.4f))
        HyleMark.STARTING -> listOf(MarkPrim.Ring(5f, 5f, 4f), MarkPrim.Disc(5f, 5f, 1.4f))
        HyleMark.DISC -> listOf(MarkPrim.Disc(5f, 5f, 3.5f))
        HyleMark.RING -> listOf(MarkPrim.Ring(5f, 5f, 3.5f))
        HyleMark.POINTER -> listOf(s(3f, 1.8f, 7f, 5f, 3f, 8.2f))
        HyleMark.TICK_IN_RING -> listOf(MarkPrim.Ring(5f, 5f, 4f), s(3.2f, 5.2f, 4.5f, 6.5f, 6.9f, 3.6f))
        HyleMark.LOCK -> listOf(f(2.5f, 4.6f, 7.5f, 4.6f, 7.5f, 9f, 2.5f, 9f), s(3.7f, 4.6f, 3.7f, 3.2f, 5f, 2f, 6.3f, 3.2f, 6.3f, 4.6f))
        HyleMark.ARROW_OUT_OF_BOX -> listOf(
            s(4f, 2f, 2f, 2f, 2f, 8f, 8f, 8f, 8f, 6f),
            s(4.5f, 5.5f, 8.5f, 1.5f),
            s(5.8f, 1.5f, 8.5f, 1.5f, 8.5f, 4.2f),
        )
        HyleMark.WRAP_CONTINUATION -> listOf(s(8f, 2f, 8f, 6f, 3f, 6f), s(4.8f, 4.2f, 3f, 6f, 4.8f, 7.8f))
    }

    // ---- Compose-free rasteriser (tests; also usable by core's own table checks) ----

    private fun segDist(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = bx - ax; val dy = by - ay
        val l2 = dx * dx + dy * dy
        val t = if (l2 == 0f) 0f else (((px - ax) * dx + (py - ay) * dy) / l2).coerceIn(0f, 1f)
        val cx = ax + t * dx; val cy = ay + t * dy
        return Math.hypot((px - cx).toDouble(), (py - cy).toDouble()).toFloat()
    }

    private fun inPoly(px: Float, py: Float, pts: List<Pair<Float, Float>>): Boolean {
        var inside = false
        var j = pts.lastIndex
        for (i in pts.indices) {
            val (xi, yi) = pts[i]; val (xj, yj) = pts[j]
            if ((yi > py) != (yj > py) && px < (xj - xi) * (py - yi) / (yj - yi) + xi) inside = !inside
            j = i
        }
        return inside
    }

    private fun covers(p: MarkPrim, x: Float, y: Float): Boolean = when (p) {
        is MarkPrim.Fill -> inPoly(x, y, p.pts)
        is MarkPrim.Disc -> Math.hypot((x - p.cx).toDouble(), (y - p.cy).toDouble()) <= p.r
        is MarkPrim.Ring -> {
            val d = Math.hypot((x - p.cx).toDouble(), (y - p.cy).toDouble())
            val onRing = Math.abs(d - p.r) <= STROKE / 2
            if (!onRing) false else if (!p.dashed) true else {
                val ang = Math.atan2((y - p.cy).toDouble(), (x - p.cx).toDouble()) + Math.PI
                (ang / (2 * Math.PI) * DASH_COUNT * 2).toInt() % 2 == 0
            }
        }
        is MarkPrim.Stroke -> {
            val pts = p.pts
            val n = if (p.closed) pts.size else pts.size - 1
            (0 until n).any { i ->
                val a = pts[i]; val b = pts[(i + 1) % pts.size]
                segDist(x, y, a.first, a.second, b.first, b.second) <= STROKE / 2
            }
        }
    }

    /** Coverage bitmap, row-major, [grid] x [grid] samples at cell centres. */
    fun coverage(mark: HyleMark, grid: Int = 20): BooleanArray {
        val prims = of(mark)
        return BooleanArray(grid * grid) { idx ->
            val x = ((idx % grid) + 0.5f) * BOX / grid
            val y = ((idx / grid) + 0.5f) * BOX / grid
            prims.any { covers(it, x, y) }
        }
    }

    /** Number of cells in which two marks' coverage differs. */
    fun hamming(a: HyleMark, b: HyleMark, grid: Int = 20): Int {
        val ca = coverage(a, grid); val cb = coverage(b, grid)
        return ca.indices.count { ca[it] != cb[it] }
    }
}
