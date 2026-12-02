package com.asystemofcells.hyle.component

/**
 * Pure logic of `HyleStepper` (plan Tier E): a number moved by minus/plus over a range, or over a
 * fixed ladder (the terminal text-size steps). Tests: `HyleStepperLogicTest`.
 */

/**
 * [current] moved by [delta] steps of [step], clamped to [min]..[max]. The grid is anchored at
 * [min]; a [current] off the grid snaps to the next grid point in the direction of travel (up
 * goes to the grid point above, down to the one below), then moves the remaining steps. [max] need
 * not be on the grid: raising from the last grid point lands on [max], never past it. [delta] 0
 * only clamps. Uses Long arithmetic, so a large value times a step cannot overflow.
 */
fun stepValue(current: Int, delta: Int, min: Int, max: Int, step: Int = 1): Int {
    require(step > 0) { "step must be positive, got $step" }
    require(min <= max) { "min $min is above max $max" }
    val cur = current.toLong().coerceIn(min.toLong(), max.toLong())
    if (delta == 0) return cur.toInt()
    val off = (cur - min) % step
    val moved = when {
        off == 0L -> cur + delta.toLong() * step
        delta > 0 -> cur + (step - off) + (delta - 1).toLong() * step
        else -> cur - off + (delta + 1).toLong() * step
    }
    return moved.coerceIn(min.toLong(), max.toLong()).toInt()
}

/** Index in a ladder of [size] moved by [delta], clamped. [index] outside the ladder is clamped first. Empty ladder is 0. */
fun stepIndex(index: Int, delta: Int, size: Int): Int =
    if (size <= 0) 0 else (index.coerceIn(0, size - 1).toLong() + delta).coerceIn(0L, (size - 1).toLong()).toInt()

/** Which way each button can still go. */
data class HyleStepperEdges(val canLower: Boolean, val canRaise: Boolean)

fun stepperEdges(current: Int, min: Int, max: Int): HyleStepperEdges =
    HyleStepperEdges(canLower = current > min, canRaise = current < max)

fun ladderEdges(index: Int, size: Int): HyleStepperEdges =
    HyleStepperEdges(canLower = index > 0, canRaise = index < size - 1)

/**
 * The word shown under the value so a dead button is never explained by dimming alone:
 * MIN / MAX at an end, FIXED when neither button can move, null in the middle.
 */
fun stepperEdgeWord(e: HyleStepperEdges): String? = when {
    !e.canLower && !e.canRaise -> "FIXED"
    !e.canLower -> "MIN"
    !e.canRaise -> "MAX"
    else -> null
}

/** TalkBack names of the two buttons: "Raise tokens limit" / "Lower tokens limit". */
fun stepperButtonSpoken(label: String, raise: Boolean): String = (if (raise) "Raise " else "Lower ") + label

/** Keys a focused stepper value understands. */
enum class HyleStepperKey { UP, DOWN, PAGE_UP, PAGE_DOWN, HOME, END }

/** Step count for [key] (arrows 1, page keys [pageSteps]); HOME/END are handled by the caller as jumps to the ends. */
fun stepperKeyDelta(key: HyleStepperKey, pageSteps: Int = 10): Int = when (key) {
    HyleStepperKey.UP -> 1
    HyleStepperKey.DOWN -> -1
    HyleStepperKey.PAGE_UP -> pageSteps
    HyleStepperKey.PAGE_DOWN -> -pageSteps
    HyleStepperKey.HOME, HyleStepperKey.END -> 0
}

/** Button and value-cell side: 48 dp touch, 32 dp docked (the shared action-button row). */
fun stepperCellDp(density: HyleDensity): Int = hyleRowHeight(HyleRowKind.ACTION_BUTTON, density).value.toInt()

/** Word shown (with a pointer glyph) while a stepper button holds keyboard focus. */
fun stepperFocusWord(raise: Boolean): String = if (raise) "RAISE" else "LOWER"
