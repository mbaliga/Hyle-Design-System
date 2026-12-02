package com.asystemofcells.hyle.cells

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * W2b pure logic for [HyleSlashTabBar] and [HyleSegmentedToggle]. No Compose runtime needed,
 * JVM-tested in `HyleLayoutBTest`.
 */

/** Minimum touch height a slash bar may be given (owner's 48 dp rule). */
val HYLE_SLASH_MIN_HEIGHT: Dp = 48.dp

/**
 * Bar height to apply. null (default) = shipped content-sized bar. A requested height is raised
 * to 48 dp, never below (designs ask 49 to 56).
 */
fun slashBarHeight(requested: Dp?): Dp? = requested?.let { if (it < HYLE_SLASH_MIN_HEIGHT) HYLE_SLASH_MIN_HEIGHT else it }

/** Horizontal run of the "/" seam between tabs for a seam of [height] at [slope]. */
fun slashSeamRun(height: Float, slope: Float): Float = height * slope

/**
 * Which ends of segment [index] of [count] lean: first slants only its end, last only its start,
 * middle both, a single segment neither. Extracted unchanged from the shipped toggle.
 */
fun segmentSlants(index: Int, count: Int): Pair<Boolean, Boolean> =
    (index > 0) to (index < count - 1)
