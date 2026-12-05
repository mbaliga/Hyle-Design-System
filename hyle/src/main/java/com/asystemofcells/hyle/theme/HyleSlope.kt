package com.asystemofcells.hyle.theme

import com.asystemofcells.hyle.component.HyleSlant

/**
 * One named source for the lean of NEW slanted geometry (plan A1).
 *
 * Three slopes coexist in Hyle today: `HyleSeam.SLOPE` (0.2714, a Figma transcription used by
 * the shipped seam cells), [HyleSlant] (0.2, the slanted tab / slab / field tick), and an older
 * 14 degree tick. The five desktop-parity designs say "0.2 everywhere". Flipping the shipped
 * `HyleSeam.SLOPE` changes tab and field edges that the owner has not yet seen on a phone, so it
 * is deliberately NOT done here (owner question Q2). New shapes read [SHARED] and nothing else,
 * so Q2 becomes a one-line change later. `HyleSlopeTest` pins `HyleSeam.SLOPE` so the flip is a
 * conscious diff.
 */
object HyleSlope {
    /** The lean new geometry uses: horizontal run per unit of height. Equals [HyleSlant] (0.2). */
    const val SHARED: Float = HyleSlant

    /**
     * Horizontal run of a leaning edge of [height] at [slope]. Convention is the same as
     * [HyleSlant]: the top edge sits further right than the bottom by this amount ("/").
     */
    fun run(height: Float, slope: Float = SHARED): Float = height * slope
}
