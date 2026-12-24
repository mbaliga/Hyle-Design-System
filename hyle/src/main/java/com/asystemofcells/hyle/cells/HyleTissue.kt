package com.asystemofcells.hyle.cells

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// The geometry of Hyle's buttons, groups and joins. No Android and no Compose in this file: names and
// sizes in, a line out. It is the same geometry as src/hyle/gene.ts, membrane.ts and acts.ts on the web,
// and HyleTissueTest holds the two together point for point (scripts/build-vectors.mjs writes the points).
// Change the web first, rebuild the vectors, then change this.

/** The outside of a group. Square holds states and actions; a capsule holds a value, as every field does. */
enum class HyleCellsShape { SQUARE, CAPSULE }

/**
 * What a button is about to do, shown by its body. The square is the thing; the round part is what happens to it.
 * They come in opposites: send and back, copy and join, keep and remove, reduce and share.
 */
enum class HyleAct {
    /** Its right end is round: it goes out that way. */
    SEND,
    /** Its left end is round: it comes back that way. */
    BACK,
    /** A second square, rounded where it leaves. */
    COPY,
    /** A round end sits in a round hollow: two become one. */
    JOIN,
    /** Its right end runs down small: much becomes little. */
    REDUCE,
    /** A disc and a bar: a lens and its handle. */
    FIND,
    /** One round outlet for each way out. */
    SHARE,
    /** A disc inside the square: it is held. */
    KEEP,
    /** A disc bitten out of the square: it is let go. */
    REMOVE,
}

/** One step of a line. Values are already rounded to a hundredth, so what is tested is what is drawn. */
internal sealed interface Step {
    data class Move(val x: Double, val y: Double) : Step
    data class Line(val x: Double, val y: Double) : Step
    data class Quad(val cx: Double, val cy: Double, val x: Double, val y: Double) : Step
    data class Arc(val rx: Double, val ry: Double, val large: Boolean, val sweep: Boolean, val x: Double, val y: Double) : Step
    data object Close : Step
}

/** Round to a hundredth, the way the web does. */
internal fun n2(v: Double): Double = floor(v * 100 + 0.5) / 100 + 0.0

/** Builds a line and reads it back as SVG path data. */
internal class Trace {
    val steps = ArrayList<Step>()
    fun m(x: Double, y: Double) = apply { steps += Step.Move(n2(x), n2(y)) }
    fun l(x: Double, y: Double) = apply { steps += Step.Line(n2(x), n2(y)) }
    fun q(cx: Double, cy: Double, x: Double, y: Double) = apply { steps += Step.Quad(n2(cx), n2(cy), n2(x), n2(y)) }
    fun a(r: Double, x: Double, y: Double, sweep: Boolean = true, large: Boolean = false, ry: Double = r) =
        apply { steps += Step.Arc(n2(r), n2(ry), large, sweep, n2(x), n2(y)) }
    fun z() = apply { steps += Step.Close }

    fun d(): String = buildString {
        for (s in steps) when (s) {
            is Step.Move -> append("M${t(s.x)} ${t(s.y)}")
            is Step.Line -> append("L${t(s.x)} ${t(s.y)}")
            is Step.Quad -> append("Q${t(s.cx)} ${t(s.cy)} ${t(s.x)} ${t(s.y)}")
            is Step.Arc -> append("A${t(s.rx)} ${t(s.ry)} 0 ${if (s.large) 1 else 0} ${if (s.sweep) 1 else 0} ${t(s.x)} ${t(s.y)}")
            Step.Close -> append('Z')
        }
    }

    private fun t(v: Double): String = if (v == floor(v)) v.toLong().toString() else v.toString()
}

/** What a name decides: corners, lean, bend and mouth, always the same for the same name. */
internal class HyleGene private constructor(val seed: Int, val corners: DoubleArray, val tilt: Double, val bow: Double, val mouth: Double) {
    companion object {
        fun fnv(s: String): Int {
            var h = 0x811c9dc5.toInt()
            for (c in s) h = (h xor c.code) * 0x01000193
            return h
        }

        fun of(name: String, organism: String = "hyle"): HyleGene {
            val seed = fnv("$organism/$name")
            var a = seed
            fun r(): Double {
                a += 0x6d2b79f5
                var t = (a xor (a ushr 15)) * (1 or a)
                t = (t + (t xor (t ushr 7)) * (61 or t)) xor t
                return ((t xor (t ushr 14)).toLong() and 0xffffffffL) / 4294967296.0
            }
            fun s() = r() * 2 - 1
            return HyleGene(seed, doubleArrayOf(s(), s(), s(), s()), s(), s(), r())
        }
    }
}

internal class Corner(val x: Double, val y: Double, val r: Double, val arc: Boolean = false)
internal class OuterLine(val line: Trace, val length: Double)
internal class HyleBody(val line: Trace, val from: Int, val to: Int, val length: Double)
internal class Stand(val now: Double, val left: Double)

internal enum class PartKind { BODY, TWIN, PART, GLASS, HELD, LOOSE }
internal class HylePart(val kind: PartKind, val line: Trace, val opacity: Double)

internal object HyleTissue {
    private fun ease(x: Double): Double { val v = x.coerceIn(0.0, 1.0); return v * v * (3 - 2 * v) }

    /** Hard, but not sharp enough to shimmer on a screen. */
    fun hard(unit: Double): Double = max(2.0, unit * 0.05)

    private fun soften(pts: List<Corner>): OuterLine {
        val n = pts.size
        val out = Trace()
        var length = 0.0
        pts.forEachIndexed { i, v ->
            val a = pts[(i + n - 1) % n]
            val b = pts[(i + 1) % n]
            val la = hypot(a.x - v.x, a.y - v.y).let { if (it == 0.0) 1.0 else it }
            val lb = hypot(b.x - v.x, b.y - v.y).let { if (it == 0.0) 1.0 else it }
            val most = if (v.arc) 0.5 else 0.46
            val r = min(v.r, min(la * most, lb * most))
            val px = v.x + ((a.x - v.x) * r) / la
            val py = v.y + ((a.y - v.y) * r) / la
            val qx = v.x + ((b.x - v.x) * r) / lb
            val qy = v.y + ((b.y - v.y) * r) / lb
            if (i == 0) out.m(px, py) else out.l(px, py)
            if (v.arc) out.a(r, qx, qy) else out.q(v.x, v.y, qx, qy)
            length += lb - 0.43 * r
        }
        return OuterLine(out.z(), length)
    }

    private fun corner(x: Double, y: Double, shape: HyleCellsShape, unit: Double) =
        Corner(x, y, if (shape == HyleCellsShape.CAPSULE) unit / 2 else hard(unit), arc = true)

    /** The outer line of a group, one shape however many cells it holds. */
    fun frame(w: Double, h: Double, shape: HyleCellsShape = HyleCellsShape.SQUARE, unit: Double = h, left: Double = 0.0): OuterLine =
        soften(listOf(corner(left, 0.0, shape, unit), corner(left + w, 0.0, shape, unit), corner(left + w, h, shape, unit), corner(left, h, shape, unit)))

    /** Where a group stands while it grows from one cell into its full width. */
    fun stand(w: Double, h: Double, grown: Double = 1.0, anchor: Double = 0.5): Stand {
        val least = min(w, h * 1.15)
        val now = least + (w - least) * ease(grown)
        return Stand(now, (w - now) * anchor.coerceIn(0.0, 1.0))
    }

    private class Seam(val x: Double, val open: Double, val tilt: Double, val kink: Double, val mid: Double)

    /**
     * The cells inside a frame. The outside is hard and the same for everyone; only the seams are irregular, and a
     * seam belongs to the two names beside it, so a group looks the same wherever it appears.
     *
     * [edges] is the right edge of each cell but the last. [shift] is how far each seam has moved under a press.
     * [grown] runs 0..1 as one cell divides into the group; [dividing] runs 0..1 as a lone cell splits while it works.
     */
    fun tissue(
        names: List<String>,
        edges: List<Double>,
        w: Double,
        h: Double,
        shape: HyleCellsShape = HyleCellsShape.SQUARE,
        organism: String = "hyle",
        variance: Double = 0.55,
        gap: Double = 2.0,
        shift: List<Double> = emptyList(),
        grown: Double = 1.0,
        anchor: Double = 0.5,
        dividing: Double = 0.0,
        unit: Double = h,
    ): List<HyleBody> {
        val count = names.size
        val st = stand(w, h, grown, anchor)
        val now = st.now
        val left = st.left
        val k = now / w
        // The middle seam opens first, then the middles of what is left.
        val rank = IntArray(max(0, count - 1))
        var r = 0
        val todo = ArrayDeque(listOf(0 to count - 2))
        while (todo.isNotEmpty()) {
            val (a, b) = todo.removeFirst()
            if (a > b) continue
            val m = (a + b) shr 1
            rank[m] = r++
            todo += a to m - 1
            todo += m + 1 to b
        }
        // Two leaning sides that meet, so neighbours lock together.
        fun seam(x: Double, g: HyleGene, open: Double) = Seam(
            x, open,
            tilt = variance * unit * 0.09 * g.tilt,
            kink = (variance / 0.55) * unit * (0.055 + 0.05 * abs(g.bow)) * (if (g.bow < 0) -1 else 1),
            mid = h * (0.5 + 0.17 * g.corners[0]),
        )
        val seams = edges.mapIndexed { i, edge ->
            seam(
                left + (edge + (shift.getOrNull(i) ?: 0.0)) * k,
                HyleGene.of("${names[i]}|${names[i + 1]}", organism),
                if (grown >= 1) 1.0 else ease((grown - 0.16 - (0.45 * rank[i]) / max(1, count - 1)) / 0.3),
            )
        }.toMutableList()
        if (dividing > 0 && count == 1) seams += seam(w / 2, HyleGene.of(names[0], organism), dividing)

        val groups = ArrayList<IntArray>()
        var from = 0
        seams.forEachIndexed { i, sm -> if (sm.open > 0.01) { groups += intArrayOf(from, i); from = i + 1 } }
        groups += intArrayOf(from, seams.size)

        fun side(m: Seam, dir: Int): List<Corner> {
            val x = m.x + (dir * gap * m.open) / 2
            val c = unit * 0.03
            return listOf(Corner(x + m.tilt, 0.0, c), Corner(x + m.kink * m.open, m.mid, unit * 0.16), Corner(x - m.tilt, h, c))
        }
        return groups.map { (a, b) ->
            val l = if (a > 0) side(seams[a - 1], 1) else listOf(corner(left, 0.0, shape, unit), corner(left, h, shape, unit))
            val rr = if (b < seams.size) side(seams[b], -1) else listOf(corner(left + now, 0.0, shape, unit), corner(left + now, h, shape, unit))
            val o = soften(listOf(l[0]) + rr + l.drop(1).reversed())
            HyleBody(o.line, a, min(b, count - 1), o.length)
        }
    }

    /**
     * The join between two controls that work together. [hold] runs 0..1, from a thread (they know each other) to a
     * full neck (one is driving the other now). Horizontal, between two round ends of radius [r] whose centres are
     * [apart] from each other; the first centre is at 0,0.
     */
    fun neck(r: Double, apart: Double, hold: Double): Trace {
        val k = hold.coerceIn(0.0, 1.0)
        val a = 0.38 + 0.5 * k
        val y = sin(a) * r
        val x = cos(a) * r
        val mid = r * 0.2 + r * 0.38 * k
        val c = 2 * mid - y
        return Trace().m(x, -y).q(apart / 2, -c, apart - x, -y).l(apart - x, y).q(apart / 2, c, x, y).z()
    }

    private fun disc(x: Double, y: Double, r: Double) = Trace().m(x - r, y).a(r, x + r, y, large = true).a(r, x - r, y, large = true).z()

    /**
     * The body of a button that acts. [u] runs 0..1 through the press; 0 and 1 are both at rest, and nothing moves
     * further than a fifth of the height. [ways] is how many outlets [HyleAct.SHARE] has, two to five.
     */
    fun act(verb: HyleAct, w: Double, h: Double, u: Double = 0.0, ways: Int = 3): List<HylePart> {
        val s = if (u > 0 && u < 1) sin(PI * u) else 0.0
        val r = h / 2
        val c = hard(h)
        val out = ArrayList<HylePart>()
        fun add(kind: PartKind, line: Trace, opacity: Double = 1.0) { out += HylePart(kind, line, opacity) }
        // Two hard corners on the left, then whatever the right side is. Starts at the top right, ends at the foot.
        fun left(x: Double, right: Trace.() -> Unit) =
            Trace().m(c, 0.0).l(x, 0.0).apply(right).l(c, h).a(c, 0.0, h - c).l(0.0, c).a(c, c, 0.0).z()
        when (verb) {
            HyleAct.SEND -> { val x = w - r + s * h * 0.12; add(PartKind.BODY, left(x) { a(r, x, h) }) }
            HyleAct.BACK -> {
                val x = r - s * h * 0.12
                add(PartKind.BODY, Trace().m(x, 0.0).l(w - c, 0.0).a(c, w, c).l(w, h - c).a(c, w - c, h).l(x, h).a(r, x, 0.0).z())
            }
            HyleAct.COPY -> {
                val o = h * (0.11 + 0.12 * s)
                val rr = h * 0.42
                add(
                    PartKind.TWIN,
                    Trace().m(o + c, o).l(o + w - c, o).a(c, o + w, o + c).l(o + w, o + h - rr).a(rr, o + w - rr, o + h)
                        .l(o + c, o + h).a(c, o, o + h - c).l(o, o + c).a(c, o + c, o).z(),
                )
                add(PartKind.BODY, frame(w, h).line)
            }
            HyleAct.JOIN -> {
                // The hollow is cut to the round end that goes into it, less the gap that closes.
                val g = h * 0.075 * (1 - s)
                val x = w - h * 0.86
                add(PartKind.PART, Trace().m(x + g, 0.0).l(w - c, 0.0).a(c, w, c).l(w, h - c).a(c, w - c, h).l(x + g, h).a(r, x + g, 0.0, sweep = false).z())
                add(PartKind.BODY, left(x) { a(r, x, h) })
            }
            HyleAct.REDUCE -> {
                // The full height runs down two quarter circles into a small round end, which gets smaller still.
                val rr = h * (0.17 - 0.06 * s)
                val q = r - rr
                val x = w - r
                add(PartKind.BODY, left(x) { a(q, x + q, q, sweep = false).a(rr, x + q, h - q).a(q, x, h, sweep = false) })
            }
            HyleAct.FIND -> {
                val t = h * 0.17
                val x = r + sqrt(r * r - (r - t) * (r - t))
                add(PartKind.BODY, Trace().m(x, t).l(w - c, t).a(c, w, t + c).l(w, h - t - c).a(c, w - c, h - t).l(x, h - t).a(r, x, t, large = true).z())
                add(PartKind.GLASS, disc(r, r, r * (0.62 + 0.14 * s)))
            }
            HyleAct.SHARE -> {
                val n = ways.coerceIn(2, 5)
                val q = h / n / 2
                val x = w - h / 6
                add(PartKind.BODY, left(x) { for (i in 0 until n) a(q * (1 + 0.5 * s), x, (i + 1) * 2 * q, ry = q) })
            }
            HyleAct.KEEP -> {
                add(PartKind.BODY, frame(w, h).line)
                add(PartKind.HELD, disc(w - h * 0.42 + s * h * 0.16, h / 2, h * 0.24))
            }
            HyleAct.REMOVE -> {
                val rr = h * 0.29
                val x = w - rr - h * 0.05
                val b = rr + h * 0.06
                val m = r - b
                add(PartKind.BODY, left(x) { l(x, m).a(b, x, h - m, sweep = false).l(x, h) })
                add(PartKind.LOOSE, disc(x + h * (0.05 + 0.18 * s), h / 2, rr), 1 - 0.35 * s)
            }
        }
        return out
    }
}
