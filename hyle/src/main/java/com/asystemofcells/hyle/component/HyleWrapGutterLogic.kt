package com.asystemofcells.hyle.component

/**
 * Pure logic of `HyleWrapGutter` (plan D5): which visual rows of a soft-wrapped text are
 * continuations of the line above. The Compose-bound `TextLayoutResult.lineCount` stays in the
 * caller, which hands over `layoutLineCounts` (visual rows per logical line).
 */

/** One visual row of the gutter. [number] is the 1-based line number, null on a continuation row. */
data class HyleGutterRow(val visualRow: Int, val logicalLine: Int, val continuation: Boolean, val number: Int?)

/** A logical line always takes at least one visual row (an empty line is still a row); missing counts are 1. */
private fun rowsOf(counts: List<Int>, line: Int): Int = (counts.getOrNull(line) ?: 1).coerceAtLeast(1)

/**
 * Total visual rows for [logicalLines] lines. Extra entries in [layoutLineCounts] beyond
 * [logicalLines] are ignored.
 */
fun visualRowCount(logicalLines: Int, layoutLineCounts: List<Int>): Int =
    (0 until logicalLines.coerceAtLeast(0)).sumOf { rowsOf(layoutLineCounts, it) }

/** Visual row indices (0-based, ascending) that continue the logical line above and get the wrap mark. */
fun continuationRows(logicalLines: Int, layoutLineCounts: List<Int>): List<Int> {
    val out = ArrayList<Int>()
    var row = 0
    for (line in 0 until logicalLines.coerceAtLeast(0)) {
        val n = rowsOf(layoutLineCounts, line)
        for (k in 1 until n) out += row + k
        row += n
    }
    return out
}

/**
 * Every visual row with its role. [firstLineNumber] is the number of logical line 0, so a caller
 * that windows a long file passes only the visible slice and its first number.
 */
fun wrapGutterRows(logicalLines: Int, layoutLineCounts: List<Int>, firstLineNumber: Int = 1): List<HyleGutterRow> {
    val out = ArrayList<HyleGutterRow>()
    var row = 0
    for (line in 0 until logicalLines.coerceAtLeast(0)) {
        val n = rowsOf(layoutLineCounts, line)
        for (k in 0 until n) {
            out += HyleGutterRow(row, line, continuation = k > 0, number = if (k == 0) firstLineNumber + line else null)
            row++
        }
    }
    return out
}

/** Digits the number column must hold: at least 2 so a short file does not jitter its text edge. */
fun gutterDigits(lastLineNumber: Int): Int = maxOf(2, lastLineNumber.coerceAtLeast(1).toString().length)

/** Gutter width in dp for [digits] at a monospace [fontSizeSp] (0.6 em advance) plus the mark column and padding. */
fun gutterWidthDp(digits: Int, fontSizeSp: Float, markDp: Float = 14f, paddingDp: Float = 8f): Float =
    digits * fontSizeSp * 0.6f + markDp + paddingDp * 2f

/** TalkBack summary of the whole gutter (the rows themselves are not read one by one). */
fun wrapGutterSpoken(rows: List<HyleGutterRow>): String {
    val lines = rows.count { !it.continuation }
    val wrapped = rows.count { it.continuation }
    return if (wrapped == 0) "Line numbers, $lines lines" else "Line numbers, $lines lines, $wrapped wrapped rows"
}
