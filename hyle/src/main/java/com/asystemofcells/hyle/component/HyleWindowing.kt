package com.asystemofcells.hyle.component

/**
 * Visible slice of a strip of tabs/rows. [first]..[last] inclusive; empty strip is first=0, last=-1.
 */
data class HyleTabWindow(val first: Int, val last: Int, val hiddenBefore: Int, val hiddenAfter: Int) {
    val size: Int get() = last - first + 1
}

/**
 * Pure windowing shared by terminal tabs, files editor tabs and the rail (plan A6): show at most
 * [maxVisible] whole items, always including [activeIndex]. [previousFirst] makes the window sticky
 * (it only moves as far as needed to include the active item), which is what "follows the active
 * tab" means without a jump on every selection. Never draws a cut item.
 */
fun planTabWindow(count: Int, activeIndex: Int, maxVisible: Int, previousFirst: Int = 0): HyleTabWindow {
    if (count <= 0) return HyleTabWindow(0, -1, 0, 0)
    val size = maxVisible.coerceAtLeast(1).coerceAtMost(count)
    val active = activeIndex.coerceIn(0, count - 1)
    var first = previousFirst.coerceIn(0, count - size)
    if (active < first) first = active
    if (active > first + size - 1) first = active - size + 1
    val last = first + size - 1
    return HyleTabWindow(first, last, hiddenBefore = first, hiddenAfter = count - 1 - last)
}

/**
 * Highest-priority candidate wins (larger Int = higher); ties keep the earlier entry. Generic
 * helper for tab markers (ACTIVE over BELL over NEW); the terminal-specific wiring is core's.
 */
fun <M> pickMarker(candidates: List<Pair<Int, M>>): M? {
    var best: Pair<Int, M>? = null
    for (c in candidates) if (best == null || c.first > best.first) best = c
    return best?.second
}
