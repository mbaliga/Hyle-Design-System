package com.asystemofcells.hyle.component

/**
 * Pure logic of `HyleMatchText` (plan D5): a name with its matched characters emphasised.
 * Positions are UTF-16 indices into the string, as a fuzzy matcher over a Kotlin `String` reports.
 */

/**
 * Sorted, de-duplicated, in-range [positions] merged into inclusive ranges: adjacent indices
 * (3,4,5) become one range 3..5. Negative or `>= textLength` indices are dropped, not errors
 * (a stale match list after the text changed must not crash a list row).
 */
fun matchRanges(positions: List<Int>, textLength: Int): List<IntRange> {
    val sorted = positions.filter { it in 0 until textLength }.distinct().sorted()
    if (sorted.isEmpty()) return emptyList()
    val out = ArrayList<IntRange>()
    var start = sorted[0]
    var prev = start
    for (i in 1 until sorted.size) {
        val p = sorted[i]
        if (p == prev + 1) { prev = p; continue }
        out += start..prev
        start = p; prev = p
    }
    out += start..prev
    return out
}

/** One run of the text: [matched] runs get the emphasis (bold + underline + accent). */
data class HyleMatchSegment(val text: String, val matched: Boolean)

/** [text] cut into alternating plain and matched runs covering it exactly once, in order. */
fun matchSegments(text: String, positions: List<Int>): List<HyleMatchSegment> {
    if (text.isEmpty()) return emptyList()
    val ranges = matchRanges(positions, text.length)
    if (ranges.isEmpty()) return listOf(HyleMatchSegment(text, false))
    val out = ArrayList<HyleMatchSegment>()
    var at = 0
    for (r in ranges) {
        if (r.first > at) out += HyleMatchSegment(text.substring(at, r.first), false)
        out += HyleMatchSegment(text.substring(r.first, r.last + 1), true)
        at = r.last + 1
    }
    if (at < text.length) out += HyleMatchSegment(text.substring(at), false)
    return out
}
