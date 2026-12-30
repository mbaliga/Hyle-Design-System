package com.asystemofcells.hyle.theme

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

// Themes, with no Android and no Compose in this file. It is src/hyle/theming.ts in Kotlin, and HyleThemeTest holds the
// two together colour for colour (scripts/build-vectors.mjs). Change the web first, rebuild the vectors, then this.
// HyleWear.kt puts a grown theme on a screen.

/** The five bodies: how far seams lean, how much may move, and which grounds it stands on. */
enum class HyleSpecies(val lean: Double, val moves: Int, internal val bothGrounds: Boolean, internal val void: Boolean, internal val lift: Double) {
    GLASS(0.55, 3, true, false, 0.0),
    INSTRUMENT(0.2, 2, false, false, 0.0),
    PAPER(0.05, 1, true, false, 0.035),
    GLANCE(0.0, 1, false, true, 0.0),
    PLATE(0.0, 0, false, false, 0.0),
}

/**
 * A theme: a few plain choices from a flat JSON file (see `themes/`), and everything else worked out from them, the same
 * way on Android and the web. The square and round rule, seams that belong to two names, a form for every state and the
 * four lights are not choices.
 */
data class HyleTheme(
    val name: String,
    val species: HyleSpecies,
    /** Press this. Any colour; moved if it could be mistaken for one of the four lights. */
    val accent: String,
    /** A colour whose hue tints the neutrals. Null for Hyle's own silicon. */
    val matter: String? = null,
    /** Height of a control, 40 to 64. Android never draws one under 48 dp, so a finger can find it. */
    val size: Int = 48,
    /** Typeface names, as CSS writes them. Fonts are the app's to ship, so the app looks the first one up. */
    val face: String? = null,
    /** Whose tissue this is: the same names under another organism get other seams. One per app. */
    val organism: String = "hyle",
) {
    /** Everything this theme decides, or why it cannot be worn. */
    fun grow(): HyleVerdict = ThemeGrowth.grow(this)

    companion object {
        val HYLE = HyleTheme("Hyle", HyleSpecies.GLASS, "#8e7bff")

        /** Reads a theme file. A file that says something wrong comes back as [HyleVerdict.Refused]. */
        fun read(json: String): HyleVerdict = ThemeGrowth.read(json)
    }
}

/** One colour that was not what the theme asked for, and why. */
data class HyleThemeChange(val what: String, val from: String, val to: String, val why: String)

sealed interface HyleVerdict {
    /** [dark] and [light] hold every role as `#rrggbb` or `#rrggbbaa`, under the names in tokens/theme.json. */
    data class Grown(val theme: HyleTheme, val dark: Map<String, String>, val light: Map<String, String>, val changes: List<HyleThemeChange>) : HyleVerdict
    data class Refused(val problems: List<String>) : HyleVerdict
}

internal object ThemeGrowth {
    private val LIGHTS = linkedMapOf("local" to "#ccec75", "cloud" to "#3ed4ff", "signal" to "#ff5c20", "ok" to "#30a568")
    private val NAMES = mapOf("local" to "radium", "cloud" to "alien", "signal" to "carnelian", "ok" to "olivine")
    private val SURFACES = listOf("ground", "pane", "control", "pressed", "line", "edge", "badge")
    private val INKS = listOf("ink", "ink-2", "ink-3")
    private val WORDS = listOf("local-ink", "cloud-ink", "signal-ink", "ok-ink")
    private val ACCENTS = listOf("accent", "accent-lit", "accent-shade", "accent-top", "accent-foot", "accent-held", "on-accent", "accent-ink")
    private val ORDER = SURFACES + INKS + ACCENTS + WORDS + "local-rim"
    private fun own(s: String) = ORDER.zip(s.split(' ')).toMap()
    private val DARK = own("#07070a #16161a #212128 #2c2c34 #3a3a44 #74747f #34343d #ece8e4eb #ece8e4ad #ece8e48f #8e7bff #a593ff #7867e6 #cfc6ff #4b36c4 #8e7bff #07070a #a593ff #ccec75 #3ed4ff #ff7a47 #4fc486 #ccec75")
    private val LIGHT = own("#ffffff #f4f4f6 #e9e9ed #dcdce2 #cfcfd7 #7c7c87 #ffffff #17171c #4d4d57 #65656f #5b45d6 #6a55e0 #38249e #6a55e0 #38249e #5b45d6 #ffffff #5b45d6 #4a5f00 #00617d #b23400 #1a6e43 #ccec7500")

    // ── colour ────────────────────────────────────────────────────────────────

    private fun rgb(h: String) = DoubleArray(3) { h.substring(1 + it * 2, 3 + it * 2).toInt(16) / 255.0 }
    private fun byte(v: Double) = floor(v * 255 + 0.5).toInt().toString(16).padStart(2, '0')
    private fun hex(c: DoubleArray) = "#" + c.joinToString("") { byte(it.coerceIn(0.0, 1.0)) }
    private fun lin(c: Double) = if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    private fun delin(c: Double): Double { val v = c.coerceIn(0.0, 1.0); return if (v <= 0.0031308) 12.92 * v else 1.055 * v.pow(1 / 2.4) - 0.055 }
    private fun lum(h: String): Double { val (r, g, b) = rgb(h).map(::lin); return 0.2126 * r + 0.7152 * g + 0.0722 * b }
    fun contrast(a: String, b: String): Double { val x = lum(a); val y = lum(b); return (max(x, y) + 0.05) / (min(x, y) + 0.05) }

    private val VISION = listOf(
        doubleArrayOf(1.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 1.0),
        doubleArrayOf(0.152286, 1.052583, -0.204868, 0.114503, 0.786281, 0.099216, -0.003882, -0.048116, 1.051998),
        doubleArrayOf(0.367322, 0.860646, -0.227968, 0.280085, 0.672501, 0.047413, -0.01182, 0.04294, 0.968881),
    )
    private fun seen(h: String, m: DoubleArray): String {
        val l = rgb(h).map(::lin)
        return hex(DoubleArray(3) { delin(m[it * 3] * l[0] + m[it * 3 + 1] * l[1] + m[it * 3 + 2] * l[2]) })
    }
    private fun oklab(h: String): DoubleArray {
        val (r, g, b) = rgb(h).map(::lin)
        val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
        val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
        val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
        return doubleArrayOf(0.2104542553 * l + 0.793617785 * m - 0.0040720468 * s, 1.9779984951 * l - 2.428592205 * m + 0.4505937099 * s, 0.0259040371 * l + 0.7827717662 * m - 0.808675766 * s)
    }
    private fun unlab(l0: Double, a: Double, b: Double): String {
        val l = (l0 + 0.3963377774 * a + 0.2158037573 * b).pow(3)
        val m = (l0 - 0.1055613458 * a - 0.0638541728 * b).pow(3)
        val s = (l0 - 0.0894841775 * a - 1.291485548 * b).pow(3)
        return hex(doubleArrayOf(delin(4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s), delin(-1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s), delin(-0.0041960863 * l - 0.7034186147 * m + 1.707614701 * s)))
    }
    /** Smallest distance between two colours in ordinary, protan and deutan sight, OKLab x100. */
    fun apart(a: String, b: String): Double = VISION.minOf { v ->
        val p = oklab(seen(a, v)); val q = oklab(seen(b, v))
        100 * hyp(p[0] - q[0], p[1] - q[1], p[2] - q[2])
    }
    private fun hyp(x: Double, y: Double, z: Double) = kotlin.math.sqrt(x * x + y * y + z * z)
    private fun shift(h: String, d: Double, k: Double = 1.0): String { val (l, a, b) = oklab(h); return unlab((l + d).coerceIn(0.0, 1.0), a * k, b * k) }

    class Ramp(val base: String, val lit: String, val shade: String, val top: String, val foot: String, val on: String, val ink: String)
    /** On dark the fill is the colour itself, lit from above. On light it is taken down until white can be read on it. */
    fun ramp(accent: String, dark: Boolean): Ramp {
        val ground = if (dark) "#212128" else "#e9e9ed"
        val dir = if (dark) 0.02 else -0.02
        var base = accent
        var i = 1
        while (dark && i <= 40 && contrast(base, "#07070a") < 3.0) base = shift(accent, dir * i++)
        var ink = base
        i = 1
        while (i <= 40 && contrast(ink, ground) < 4.5) ink = shift(base, dir * i++)
        if (!dark) base = ink
        val on = if (dark && contrast("#07070a", base) >= contrast("#ffffff", base)) "#07070a" else "#ffffff"
        var lit = shift(base, if (dark) 0.06 else 0.045)
        var shade = shift(base, if (dark) -0.07 else -0.12)
        i = 0
        while (i++ < 10 && contrast(on, shade) < 4.5) shade = shift(shade, 0.01)
        i = 0
        while (i++ < 10 && contrast(on, lit) < 4.5) lit = shift(lit, -0.01)
        return Ramp(base, lit, shade, if (dark) shift(base, 0.19, 0.45) else lit, if (dark) shift(base, -0.2) else shade, on, ink)
    }

    // ── growing ───────────────────────────────────────────────────────────────

    private fun alpha(h: String) = if (h.length == 9) h.substring(7).toInt(16) / 255.0 else 1.0
    /** A colour with alpha, as it looks on a ground. */
    fun onto(h: String, ground: String): String { val a = alpha(h); val f = rgb(h); val g = rgb(ground); return hex(DoubleArray(3) { f[it] * a + g[it] * (1 - a) }) }

    private fun nearest(accent: String): Pair<String, Double> {
        var light = ""
        var gap = Double.POSITIVE_INFINITY
        for (dark in listOf(true, false)) {
            val r = ramp(accent, dark)
            // The fill has to stand ten away on dark. In words, in a chosen cell and on light it sits in a square, so six is enough.
            for ((k, v) in LIGHTS) for (d in if (dark) listOf(apart(r.base, v), apart(r.ink, v) + 4) else listOf(apart(r.ink, v) + 4)) if (d < gap) { gap = d; light = k }
        }
        return light to gap
    }

    /** The closest colour that cannot be mistaken for a light, or null when there is none nearby. */
    private fun separate(accent: String): String? {
        val (l0, a0, b0) = oklab(accent)
        val c0 = hypot(a0, b0)
        val h0 = atan2(b0, a0)
        val tries = ArrayList<Pair<Long, String>>()
        for (dl in -10..10) for (dh in -7..7) for (k in listOf(1.0, 0.75, 1.25)) {
            val l = l0 + dl * 0.02
            val t = h0 + (dh * 6 * PI) / 180
            if (l < 0.3 || l > 0.93) continue
            val c = unlab(l, cos(t) * c0 * k, sin(t) * c0 * k)
            val q = oklab(c)
            tries += floor(1e6 * hyp(q[0] - l0, q[1] - a0, q[2] - b0) + 0.5).toLong() to c
        }
        tries.sortWith(compareBy({ it.first }, { it.second }))
        // A little over ten, so rounding cannot undo it.
        return tries.firstOrNull { it.first > 260000 || nearest(it.second).second >= 10.3 }?.takeIf { it.first <= 260000 }?.second
    }

    /** Move a colour's lightness, and nothing else, until it can be read on every one of these. */
    private fun until(c: String, grounds: List<String>, least: Double, up: Boolean): String {
        val (l, a, b) = oklab(c)
        var now = c
        var i = 1
        while (i <= 90 && grounds.any { contrast(now, it) < least }) now = unlab((l + (if (up) 0.01 else -0.01) * i++).coerceIn(0.0, 1.0), a, b)
        return now
    }

    private fun roles(t: HyleTheme, dark: Boolean, accent: String, changes: MutableList<HyleThemeChange>): Map<String, String> {
        val kind = t.species
        val up = dark || !kind.bothGrounds
        val own = if (up) DARK else LIGHT
        val out = HashMap<String, String>()
        val m = t.matter?.let { oklab(it.lowercase()) }
        val mc = if (m == null) 0.0 else hypot(m[1], m[2])
        val ha = if (m != null && mc > 0.004) m[1] / mc else 0.0
        val hb = if (m != null && mc > 0.004) m[2] / mc else 0.0
        fun tint(h: String, k: Double, drop: Double = 0.0): String {
            val o = oklab(h.take(7))
            val l = o[0] - drop
            if (m == null) return if (drop != 0.0) unlab(l, o[1], o[2]) else h.take(7)
            // Tint goes in by hue. Near black and near white hold less of it, as real material does.
            val c = min(mc, 0.11) * k * min(1.0, 4 * l * (1.06 - l))
            return unlab(l, ha * c, hb * c)
        }
        for (k in SURFACES) out[k] = tint(own.getValue(k), if (up) 0.36 else 0.3, if (up) 0.0 else kind.lift)
        if (kind.void) out["ground"] = "#000000"
        val under = listOf("ground", "pane", "control").map { out.getValue(it) }
        out["edge"] = until(out.getValue("edge"), under, 3.0, up)
        for (k in INKS) {
            var a = (alpha(own.getValue(k)) * 255).roundToInt()
            val c = tint(own.getValue(k), 0.16)
            out[k] = if (a < 255) {
                fun ink() = c + a.toString(16).padStart(2, '0')
                while (a < 255 && under.any { contrast(onto(ink(), it), it) < 4.5 }) a++
                ink()
            } else until(c, under, 4.5, up)
        }
        for (k in WORDS) out[k] = until(own.getValue(k), under, 4.5, up)
        if (accent == DARK["accent"]) for (k in ACCENTS) out[k] = own.getValue(k)
        else { val r = ramp(accent, up); out["accent"] = r.base; out["accent-lit"] = r.lit; out["accent-shade"] = r.shade; out["accent-top"] = r.top; out["accent-foot"] = r.foot; out["on-accent"] = r.on; out["accent-ink"] = r.ink }
        out["accent-ink"] = until(out.getValue("accent-ink"), under, 4.5, up)
        out["accent-held"] = out.getValue(if (contrast(out.getValue("accent"), out.getValue("ground")) < 4.5) "accent-ink" else "accent")
        out["local-rim"] = own.getValue("local-rim")
        if (dark && out["accent"] != accent) changes += HyleThemeChange("accent, dark", accent, out.getValue("accent"), "could not be seen on the dark ground")
        return ORDER.associateWith { out.getValue(it) }
    }

    private val HEX = Regex("#[0-9a-f]{6}")
    private fun faults(t: HyleTheme): List<String> = buildList {
        if (t.name.isEmpty() || t.name.length > 40) add("name: a few words, 40 letters at most")
        if (!HEX.matches(t.accent.lowercase())) add("accent: a colour like #8e7bff")
        if (t.matter != null && !HEX.matches(t.matter.lowercase())) add("matter: a colour like #8e7bff")
        if (t.size !in 40..64) add("size: 40 to 64")
        if (t.face != null && !Regex("[A-Za-z0-9_\\s,\"'-]{1,120}").matches(t.face)) add("face: the name of a typeface")
        if (!Regex("[A-Za-z0-9_-]{1,40}").matches(t.organism)) add("organism: one word")
    }

    fun grow(t: HyleTheme): HyleVerdict {
        faults(t).let { if (it.isNotEmpty()) return HyleVerdict.Refused(it) }
        val asked = t.accent.lowercase()
        var accent = asked
        val changes = ArrayList<HyleThemeChange>()
        val (light, gap) = nearest(asked)
        if (gap < 10) {
            accent = separate(asked) ?: return HyleVerdict.Refused(listOf("accent: cannot be told from ${NAMES[light]}${if (ramp(asked, true).base == asked) "" else " once it is light enough to be seen on dark"}, and no colour near it can"))
            changes += HyleThemeChange("accent", asked, accent, "could be mistaken for ${NAMES[light]}")
        }
        return HyleVerdict.Grown(t.copy(accent = asked), roles(t, true, accent, changes), roles(t, false, accent, changes), changes)
    }

    private val PAIR = Regex("\"(\\w+)\"\\s*:\\s*(?:\"([^\"\\\\]*)\"|(-?\\d+(?:\\.\\d+)?))\\s*(,|\\}|$)")
    fun read(json: String): HyleVerdict {
        val body = json.trim()
        if (!body.startsWith("{") || !body.endsWith("}")) return HyleVerdict.Refused(listOf("file: one flat { } of names and values"))
        val said = PAIR.findAll(body).associate { it.groupValues[1] to it.groupValues[2].ifEmpty { it.groupValues[3] } }
        val species = HyleSpecies.entries.firstOrNull { it.name.lowercase() == said["species"] }
            ?: return HyleVerdict.Refused(listOf("species: one of ${HyleSpecies.entries.joinToString(", ") { it.name.lowercase() }}"))
        return grow(
            HyleTheme(
                name = said["name"].orEmpty(), species = species, accent = said["accent"].orEmpty(), matter = said["matter"],
                size = (said["size"] ?: "48").toDoubleOrNull()?.roundToInt() ?: 0, face = said["face"], organism = said["organism"] ?: "hyle",
            ),
        )
    }
}
