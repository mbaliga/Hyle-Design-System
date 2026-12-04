package com.asystemofcells.hyle.component

/**
 * Pure swipe-row state machine (plan D1, W3a). `HyleSwipeActionRow` feeds it pointer facts and
 * draws its state; nothing here knows about Compose. Offsets are signed px of CONTENT travel:
 * positive = content moved right (reveals the START actions), negative = moved left (END actions).
 */
enum class HyleSwipePhase { REST, REVEALING, REVEALED, COMMITTED }

/** What a drag past the threshold does. Files rows REVEAL_ONLY; git stage ON_THRESHOLD(0.40). */
sealed interface HyleSwipeCommit {
    /** Never commits from a drag; a second tap on a revealed action does. */
    data object RevealOnly : HyleSwipeCommit
    /** Releasing past [fraction] of the row width commits the first action of that side. */
    data class OnThreshold(val fraction: Float = HyleGestureGuard.SWIPE_COMMIT_FRACTION) : HyleSwipeCommit
}

/** Per-side behaviour; a side with [actionCount] 0 does not respond to a drag that way. */
data class HyleSwipeSideConfig(val actionCount: Int, val commit: HyleSwipeCommit = HyleSwipeCommit.RevealOnly)

object HyleSwipeMetrics {
    const val MAX_ACTIONS = 2
    const val ACTION_WIDTH_DP = 72
    const val ACTION_HEIGHT_DP = 48
}

/** Actions allowed on a side: clamped to [HyleSwipeMetrics.MAX_ACTIONS]. */
fun clampSwipeActions(count: Int): Int = count.coerceIn(0, HyleSwipeMetrics.MAX_ACTIONS)

/** Geometry the machine needs; all px. [insetPx] is the system gesture inset (min 24 dp enforced via [density]). */
data class HyleSwipeGeometry(
    val widthPx: Float,
    val rowStartXInWindowPx: Float,
    val windowWidthPx: Float,
    val insetPx: Float,
    val density: Float,
    val actionWidthPx: Float,
)

data class HyleSwipeState(
    val phase: HyleSwipePhase = HyleSwipePhase.REST,
    val offsetPx: Float = 0f,
    /** Offset when the current drag began (a revealed row drags from its revealed position). */
    val anchorPx: Float = 0f,
    /** The current gesture began in a system gesture strip: ignore it until it ends. */
    val ignored: Boolean = false,
    /** Set only when [phase] is COMMITTED: index within the committed side's actions. */
    val committedIndex: Int? = null,
    val committedSide: HyleSide? = null,
)

sealed interface HyleSwipeEvent {
    /** [localX] is the touch x within the row. */
    data class Down(val localX: Float) : HyleSwipeEvent
    /** [totalDx] is the drag distance since Down. */
    data class Move(val totalDx: Float) : HyleSwipeEvent
    data object Up : HyleSwipeEvent
    /** Tap on a revealed action; [side] START/END and [index] within that side. */
    data class TapAction(val side: HyleSide, val index: Int) : HyleSwipeEvent
    /** Tap on the row body or Back: close a revealed row. */
    data object Close : HyleSwipeEvent
}

private fun sideOf(offset: Float): HyleSide? = when {
    offset > 0f -> HyleSide.START
    offset < 0f -> HyleSide.END
    else -> null
}

private fun HyleSwipeSideConfig.revealPx(g: HyleSwipeGeometry) = clampSwipeActions(actionCount) * g.actionWidthPx

fun reduceSwipe(
    state: HyleSwipeState,
    event: HyleSwipeEvent,
    geo: HyleSwipeGeometry,
    start: HyleSwipeSideConfig,
    end: HyleSwipeSideConfig,
): HyleSwipeState {
    fun cfg(s: HyleSide) = if (s == HyleSide.START) start else end
    val startReveal = start.revealPx(geo)
    val endReveal = end.revealPx(geo)
    return when (event) {
        is HyleSwipeEvent.Down -> {
            val windowX = geo.rowStartXInWindowPx + event.localX
            val blocked = HyleGestureGuard.startsInsideSystemGesture(windowX, geo.windowWidthPx, geo.insetPx, geo.density)
            if (state.phase == HyleSwipePhase.COMMITTED) {
                HyleSwipeState(ignored = blocked)
            } else state.copy(ignored = blocked, anchorPx = state.offsetPx)
        }
        is HyleSwipeEvent.Move -> {
            if (state.ignored || state.phase == HyleSwipePhase.COMMITTED) return state
            var o = state.anchorPx + event.totalDx
            val side = sideOf(o)
            val maxTravel = when (side) {
                HyleSide.START -> maxOf(startReveal, thresholdPx(start, geo) ?: 0f)
                HyleSide.END -> maxOf(endReveal, thresholdPx(end, geo) ?: 0f)
                null -> 0f
            }
            o = when {
                side == null -> 0f
                clampSwipeActions(cfg(side).actionCount) == 0 -> 0f
                else -> if (side == HyleSide.START) o.coerceAtMost(maxTravel) else o.coerceAtLeast(-maxTravel)
            }
            state.copy(phase = if (o == 0f && state.anchorPx == 0f) HyleSwipePhase.REST else HyleSwipePhase.REVEALING, offsetPx = o)
        }
        HyleSwipeEvent.Up -> {
            if (state.ignored) return state.copy(ignored = false)
            if (state.phase != HyleSwipePhase.REVEALING) return state
            val side = sideOf(state.offsetPx) ?: return HyleSwipeState()
            val c = cfg(side)
            val reveal = c.revealPx(geo)
            val travel = kotlin.math.abs(state.offsetPx)
            val commit = c.commit
            when {
                commit is HyleSwipeCommit.OnThreshold && travel >= commit.fraction * geo.widthPx ->
                    HyleSwipeState(HyleSwipePhase.COMMITTED, 0f, 0f, false, 0, side)
                reveal > 0f && travel >= reveal / 2f ->
                    HyleSwipeState(HyleSwipePhase.REVEALED, if (side == HyleSide.START) reveal else -reveal, if (side == HyleSide.START) reveal else -reveal)
                else -> HyleSwipeState()
            }
        }
        is HyleSwipeEvent.TapAction -> {
            if (state.phase != HyleSwipePhase.REVEALED) return state
            val side = sideOf(state.offsetPx) ?: return state
            if (side != event.side || event.index !in 0 until clampSwipeActions(cfg(side).actionCount)) return state
            HyleSwipeState(HyleSwipePhase.COMMITTED, 0f, 0f, false, event.index, side)
        }
        HyleSwipeEvent.Close -> if (state.phase == HyleSwipePhase.REVEALED) HyleSwipeState() else state
    }
}

private fun thresholdPx(c: HyleSwipeSideConfig, g: HyleSwipeGeometry): Float? =
    (c.commit as? HyleSwipeCommit.OnThreshold)?.let { it.fraction * g.widthPx }

/** Spoken name for an accessibility custom action; never relies on the swipe. */
fun swipeActionSpoken(label: String, rowLabel: String?): String =
    if (rowLabel.isNullOrBlank()) label else "$label, $rowLabel"

/**
 * X to feed [HyleSwipeEvent.Down] for the edge-exclusion test. The touch is measured inside the
 * content box, which is already shifted by [revealOffsetPx], while the geometry's row start is the
 * undisplaced one; add the offset back so a revealed row is tested at its real window position.
 */
fun swipeDownX(localX: Float, revealOffsetPx: Float): Float = localX + revealOffsetPx
