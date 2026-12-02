package com.asystemofcells.hyle.component

/**
 * Pure logic for [HyleTabStrip] (plan C4, W3a). Compose-free so it is JVM-tested
 * (`HyleTabStripLogicTest`). Windowing itself is [planTabWindow] (A6).
 */

/** Which end of a strip something sits on (not left/right, so RTL and the vertical rail read the same). */
enum class HyleSide { START, END }

enum class HyleStripOrientation { HORIZONTAL, VERTICAL }

/** The designs' numbers. Widths are for a 360 dp-wide strip; the composable shares leftover width equally. */
object HyleTabMetrics {
    /** Tab width in dp when the MORE button is showing (terminal design). */
    const val TAB_WIDTH_WITH_MORE_DP = 98
    /** Tab width in dp when everything fits and there is no MORE button. */
    const val TAB_WIDTH_WITHOUT_MORE_DP = 121
    const val OVERFLOW_BUTTON_DP = 48
    /** Rail item height in dp (terminal four-row session tab). */
    const val RAIL_ITEM_DP = 54
    const val MIN_TOUCH_DP = 48
    const val DEFAULT_MAX_VISIBLE = 3
    /** From this font scale up, one tab at a time (terminal C63). */
    const val LARGE_FONT_SCALE = 1.5f

    fun tabWidthDp(hasOverflow: Boolean): Int = if (hasOverflow) TAB_WIDTH_WITH_MORE_DP else TAB_WIDTH_WITHOUT_MORE_DP
}

/** How many tabs show at [fontScale]: 1 at >= 1.5 (rows grow, words wrap, nothing ellipsised), else [normal]. */
fun maxVisibleFor(fontScale: Float, normal: Int = HyleTabMetrics.DEFAULT_MAX_VISIBLE): Int =
    if (fontScale >= HyleTabMetrics.LARGE_FONT_SCALE) 1 else normal.coerceAtLeast(1)

/** Whole rail rows that fit in [heightDp] after [pinnedDp] of fixed controls. Never negative, never a cut row. */
fun rowsThatFit(heightDp: Float, itemDp: Float, pinnedDp: Float = 0f): Int {
    if (itemDp <= 0f) return 0
    return ((heightDp - pinnedDp) / itemDp).toInt().coerceAtLeast(0)
}

/** Fixed height the vertical rail reserves before rows: the MORE button when there are items, plus a trailing control. */
fun railPinnedDp(hasItems: Boolean, hasTrailing: Boolean): Int =
    (if (hasItems) HyleTabMetrics.OVERFLOW_BUTTON_DP else 0) + (if (hasTrailing) HyleTabMetrics.MIN_TOUCH_DP else 0)

/** Rail rows that fit in [heightDp] given the pinned controls; at least 1 so the active tab always shows. */
fun railRowsFit(heightDp: Float, hasItems: Boolean, hasTrailing: Boolean): Int =
    rowsThatFit(heightDp, HyleTabMetrics.RAIL_ITEM_DP.toFloat(), railPinnedDp(hasItems, hasTrailing).toFloat()).coerceAtLeast(1)

/**
 * Where the overflow button's chevron points. Hidden only before: START. Hidden after (alone or with
 * hidden before: the button is a single control, it opens the full list): END. Nothing hidden: null.
 */
fun overflowSide(window: HyleTabWindow): HyleSide? = when {
    window.hiddenAfter > 0 -> HyleSide.END
    window.hiddenBefore > 0 -> HyleSide.START
    else -> null
}

/** Overflow description handed to [HyleTabStrip]; the strip derives it from the window, core supplies the rest. */
data class HyleTabOverflow(
    /** Plural noun for the spoken label ("sessions", "files"). */
    val noun: String = "tabs",
    /** Words for what the hidden tabs carry ("bell", "unsaved"). Shown as marks by [flagMarks], spoken always. */
    val flags: Set<String> = emptySet(),
    val flagMarks: List<com.asystemofcells.hyle.cells.HyleMark> = emptyList(),
    val onOpen: () -> Unit,
)

/** TalkBack text: "3 more sessions, includes bell, unsaved". Pure. */
fun tabOverflowSpoken(hidden: Int, noun: String, flags: Set<String>): String {
    val base = if (hidden == 1) "1 more ${singular(noun)}" else "$hidden more $noun"
    return if (flags.isEmpty()) base else base + ", includes " + flags.sorted().joinToString(", ")
}

private fun singular(noun: String) = if (noun.endsWith("s") && noun.length > 1) noun.dropLast(1) else noun

/** Visible count text on the button: the hidden count, capped so it never outgrows 48 dp. */
fun tabOverflowCountText(hidden: Int): String = if (hidden > 99) "99+" else hidden.toString()

/** Effective max visible tabs: the stricter of the caller's and the font-scale rule. */
fun effectiveMaxVisible(requested: Int, fontScale: Float): Int =
    minOf(requested.coerceAtLeast(1), maxVisibleFor(fontScale, requested))

/** Minimum height of a tab cell holding [rows] text rows: never below the 48 dp touch rule; four rows = 54 (rail item). */
fun tabCellMinHeightDp(rows: Int): Int = when {
    rows >= 4 -> HyleTabMetrics.RAIL_ITEM_DP
    rows == 3 -> 52
    else -> HyleTabMetrics.MIN_TOUCH_DP
}
