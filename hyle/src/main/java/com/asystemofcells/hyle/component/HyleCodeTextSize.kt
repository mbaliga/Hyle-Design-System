package com.asystemofcells.hyle.component

import com.asystemofcells.hyle.tokens.HyleTokens

/**
 * The one code/terminal text-size setting shared by terminal, editor, git diff and agent diff
 * (plan A6): a five-step ladder in sp, taken from the Hyle type scale (Xs..Xl).
 */
object HyleCodeTextSize {
    val LADDER: List<Int> = listOf(
        HyleTokens.Dimension.fontSizeXs, HyleTokens.Dimension.fontSizeSm, HyleTokens.Dimension.fontSizeMd,
        HyleTokens.Dimension.fontSizeLg, HyleTokens.Dimension.fontSizeXl,
    )
    const val DEFAULT: Int = 14

    private fun nearestIndex(sp: Float): Int =
        LADDER.indices.minByOrNull { Math.abs(LADDER[it] - sp) } ?: 0

    /** [current] moved [delta] ladder steps, clamped at both ends. [current] need not be on the ladder. */
    fun step(current: Int, delta: Int): Int =
        LADDER[(nearestIndex(current.toFloat()) + delta).coerceIn(0, LADDER.lastIndex)]

    /**
     * Ladder step for a pinch: [startSize] times [scale], rounded to the nearest rung.
     * (The plan sketch had `scale` alone; a pinch ratio is meaningless without the size it
     * started from, so the base is a parameter.) Non-finite or non-positive scale keeps the start.
     */
    fun nearestFromPinch(startSize: Int, scale: Float): Int {
        if (!scale.isFinite() || scale <= 0f) return LADDER[nearestIndex(startSize.toFloat())]
        return LADDER[nearestIndex(startSize * scale)]
    }
}
