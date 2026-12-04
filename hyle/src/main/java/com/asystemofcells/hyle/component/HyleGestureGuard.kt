package com.asystemofcells.hyle.component

/**
 * Edge-gesture protection shared by swipe rows, tab strips and side-by-side diff (plan A6).
 * A drag that starts inside the system back-gesture strip belongs to the system, not to us.
 */
object HyleGestureGuard {
    /** A swipe commits at 40 % of travel (git stage; files rows reveal only). */
    const val SWIPE_COMMIT_FRACTION = 0.40f
    const val MIN_EDGE_DP = 24f

    /** Width of the excluded strip in px: the larger of the system inset and [minDp]. */
    fun edgePx(insetPx: Float, density: Float, minDp: Float = MIN_EDGE_DP): Float =
        maxOf(insetPx, minDp * density)

    /** True when a touch at [x] (px, 0..[width]) starts inside either edge strip. */
    fun startsInsideSystemGesture(
        x: Float, width: Float, insetPx: Float, density: Float, minDp: Float = MIN_EDGE_DP,
    ): Boolean {
        val e = edgePx(insetPx, density, minDp)
        return x < e || x > width - e
    }
}
