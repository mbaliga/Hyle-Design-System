package com.asystemofcells.hyle.component

/**
 * Pure geometry and key maps of [HyleSplitPane] (plan D4). No Compose types, so everything here is
 * JVM-tested (`HyleSplitMathTest`). A split holds 1..[HYLE_SPLIT_MAX_PANES] panes; `ratios[i]` is
 * the share of the usable length (total minus dividers) that pane i takes; ratios always sum to 1.
 * "Divider i" sits between pane i and pane i+1.
 */
const val HYLE_SPLIT_MAX_PANES = 4

/** Visible bar of a divider, in dp (design: 4 dp bar, 8 dp gutter between panes). */
const val HYLE_SPLIT_VISIBLE_DP = 4f

/** Pointer hit area of a divider, in dp (design: 28 dp). */
const val HYLE_SPLIT_HIT_DP = 28f

/** Gutter the divider occupies between two panes, in dp (design `.sp{width:8px}`). */
const val HYLE_SPLIT_GUTTER_DP = 8f

/** Panes side by side (dividers are vertical bars) or stacked (dividers are horizontal bars). */
enum class HyleSplitOrientation { SIDE_BY_SIDE, STACKED }

/** [n] equal shares summing to 1. `n <= 0` is empty. */
fun equalise(n: Int): List<Float> = if (n <= 0) emptyList() else List(n) { 1f / n }

/**
 * Ratios forced to a valid state: same size, each finite and positive, sum 1. Anything invalid
 * (empty, non-finite, non-positive entry, zero sum) falls back to [equalise] of the same size.
 */
fun normaliseRatios(ratios: List<Float>): List<Float> {
    if (ratios.isEmpty()) return ratios
    if (ratios.any { !it.isFinite() || it <= 0f }) return equalise(ratios.size)
    val sum = ratios.fold(0f) { a, b -> a + b }
    return if (sum <= 0f || !sum.isFinite()) equalise(ratios.size) else ratios.map { it / sum }
}

/** True when another pane may be added. */
fun canAddPane(count: Int, maxPanes: Int = HYLE_SPLIT_MAX_PANES): Boolean = count < maxPanes.coerceAtMost(HYLE_SPLIT_MAX_PANES)

/** Length in px each pane gets: `(totalPx - (n-1) * dividerPx) * ratio`. Never negative. */
fun paneSizesPx(ratios: List<Float>, totalPx: Float, dividerPx: Float): List<Float> {
    if (ratios.isEmpty()) return emptyList()
    val usable = (totalPx - (ratios.size - 1) * dividerPx).coerceAtLeast(0f)
    return ratios.map { it * usable }
}

/** True when `n` panes of at least [minPx] (plus dividers) fit in [totalPx]. */
fun splitFits(n: Int, totalPx: Float, minPx: Float, dividerPx: Float): Boolean =
    n <= 0 || n * minPx + (n - 1) * dividerPx <= totalPx

/**
 * Moves divider [index] by [deltaPx] along the split's axis. [totalPx] is the USABLE length (the
 * same length the ratios divide). Neither neighbour may drop under [minPx]; only the two panes next
 * to the divider change, every other ratio is untouched. If the two cannot both reach [minPx]
 * (their pair is under `2 * minPx`) the divider is limited to the pair's midpoint range, i.e. each
 * keeps at most half the pair as its floor. Out-of-range [index], non-finite delta or
 * non-positive [totalPx] returns [ratios] unchanged. The result still sums to the input's sum.
 */
fun dragDivider(ratios: List<Float>, index: Int, deltaPx: Float, totalPx: Float, minPx: Float): List<Float> {
    if (index < 0 || index >= ratios.size - 1) return ratios
    if (!deltaPx.isFinite() || !totalPx.isFinite() || totalPx <= 0f) return ratios
    val pair = ratios[index] + ratios[index + 1]
    val pairPx = pair * totalPx
    val floor = minOf(minPx.coerceAtLeast(0f), pairPx / 2f)
    val firstPx = (ratios[index] * totalPx + deltaPx).coerceIn(floor, pairPx - floor)
    val first = firstPx / totalPx
    return ratios.toMutableList().also { it[index] = first; it[index + 1] = pair - first }
}

/** Keys a focused divider understands. */
enum class HyleSplitKey { LEFT, RIGHT, UP, DOWN, EQUALISE }

/**
 * Key map of a focused divider. SIDE_BY_SIDE answers LEFT/RIGHT, STACKED answers UP/DOWN (the
 * perpendicular arrows are not consumed, so they keep moving focus). [big] (Shift held) uses
 * [bigStepPx]. EQUALISE resets every ratio. Returns null when the key is not handled.
 */
fun applyDividerKey(
    ratios: List<Float>,
    index: Int,
    key: HyleSplitKey,
    orientation: HyleSplitOrientation,
    totalPx: Float,
    minPx: Float,
    stepPx: Float,
    bigStepPx: Float = stepPx * 4f,
    big: Boolean = false,
): List<Float>? {
    if (key == HyleSplitKey.EQUALISE) return equalise(ratios.size)
    val sign = when (orientation) {
        HyleSplitOrientation.SIDE_BY_SIDE -> when (key) { HyleSplitKey.LEFT -> -1f; HyleSplitKey.RIGHT -> 1f; else -> return null }
        HyleSplitOrientation.STACKED -> when (key) { HyleSplitKey.UP -> -1f; HyleSplitKey.DOWN -> 1f; else -> return null }
    }
    return arrowResize(ratios, index, sign * (if (big) bigStepPx else stepPx), totalPx, minPx)
}

/** One keyboard step: [dragDivider] with a signed step. (Plan sketch had no total/min: both are needed to clamp.) */
fun arrowResize(ratios: List<Float>, index: Int, stepPx: Float, totalPx: Float, minPx: Float): List<Float> =
    dragDivider(ratios, index, stepPx, totalPx, minPx)

/** Visible bar centred in its hit area: [outsetEach] is the transparent margin on each side. */
data class HyleSplitHit(val visibleDp: Float, val hitDp: Float, val outsetEach: Float)

/** The hit area is never smaller than the visible bar. */
fun hitArea(visibleDp: Float = HYLE_SPLIT_VISIBLE_DP, hitDp: Float = HYLE_SPLIT_HIT_DP): HyleSplitHit {
    val hit = maxOf(visibleDp, hitDp)
    return HyleSplitHit(visibleDp, hit, (hit - visibleDp) / 2f)
}

/**
 * Focus cycle (F6 / Shift+F6): next or previous pane index, wrapping. No current focus starts at
 * the first pane going forward, the last going back. Empty split is null.
 */
fun focusCycle(count: Int, focused: Int?, backwards: Boolean = false): Int? {
    if (count <= 0) return null
    if (focused == null || focused !in 0 until count) return if (backwards) count - 1 else 0
    return if (backwards) (focused - 1 + count) % count else (focused + 1) % count
}

/** Percent (0..100) of the usable length lying before divider [index]: the divider's "progress". */
fun dividerPercent(ratios: List<Float>, index: Int): Int {
    if (index < 0 || index >= ratios.size - 1) return 0
    return Math.round(ratios.take(index + 1).fold(0f) { a, b -> a + b } * 100f)
}

/** TalkBack state of a divider: both neighbours' shares, not just a position. */
fun dividerSpoken(ratios: List<Float>, index: Int, orientation: HyleSplitOrientation): String {
    if (index < 0 || index >= ratios.size - 1) return ""
    val (a, b) = if (orientation == HyleSplitOrientation.SIDE_BY_SIDE) "Left" to "right" else "Top" to "bottom"
    return "$a pane ${Math.round(ratios[index] * 100f)} percent, $b pane ${Math.round(ratios[index + 1] * 100f)} percent"
}

/** Pane header height: 48 dp touch, 40 dp docked (design `.ph{height:40px}` holds 32 dp buttons). */
fun paneHeaderHeightDp(density: HyleDensity): Int = if (density == HyleDensity.TOUCH) 48 else 40

/** Default word beside the focused-pane glyph. Owner question Q6 (files "FOCUSED PANE" vs docked "FOCUS") is open; short form is the default and overridable. */
const val HYLE_PANE_FOCUS_WORD = "FOCUS"
