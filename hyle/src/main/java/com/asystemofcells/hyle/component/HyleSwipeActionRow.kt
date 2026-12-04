package com.asystemofcells.hyle.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.LocalHyleReducedMotion
import com.asystemofcells.hyle.cells.systemAnimationsOff
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.cells.HyleMarkSize
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import kotlin.math.roundToInt

/** An action behind a swipe: always a [label] word plus an optional [mark]; [destructive] only picks the colour. */
data class HyleSwipeAction(val label: String, val mark: HyleMark? = null, val destructive: Boolean = false)

/**
 * A row you can swipe to reveal up to two 72x48 actions. [endActions] appear when the content is
 * dragged left (files Rename / Trash, git Discard), [startActions] when dragged right (git Stage).
 * Plan name `actions` = [endActions]. Every action is ALSO a TalkBack custom action, so the swipe is
 * never required. Drags that start inside the system back-gesture strip ([edgeExclusionDp], at least
 * 24 dp) are ignored. A revealed action fires only on its own tap; ON_THRESHOLD sides commit on
 * release past the fraction (git stage). Gestures are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleSwipeActionRow(
    endActions: List<HyleSwipeAction>,
    onAction: (side: HyleSide, index: Int) -> Unit,
    modifier: Modifier = Modifier,
    startActions: List<HyleSwipeAction> = emptyList(),
    endCommit: HyleSwipeCommit = HyleSwipeCommit.RevealOnly,
    startCommit: HyleSwipeCommit = HyleSwipeCommit.RevealOnly,
    edgeExclusionDp: Dp = HyleGestureGuard.MIN_EDGE_DP.dp,
    rowLabel: String? = null,
    content: @Composable () -> Unit,
) {
    val c = LocalHyleColors.current
    val d = LocalDensity.current
    val endList = endActions.take(HyleSwipeMetrics.MAX_ACTIONS)
    val startList = startActions.take(HyleSwipeMetrics.MAX_ACTIONS)
    val startCfg = HyleSwipeSideConfig(startList.size, startCommit)
    val endCfg = HyleSwipeSideConfig(endList.size, endCommit)
    val windowWidthPx = with(d) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
    var widthPx by remember { mutableStateOf(0f) }
    var xInWindow by remember { mutableStateOf(0f) }
    var state by remember { mutableStateOf(HyleSwipeState()) }
    var dragging by remember { mutableStateOf(false) }
    val geo = HyleSwipeGeometry(
        widthPx = widthPx, rowStartXInWindowPx = xInWindow, windowWidthPx = windowWidthPx,
        insetPx = with(d) { edgeExclusionDp.toPx() }, density = d.density,
        actionWidthPx = with(d) { HyleSwipeMetrics.ACTION_WIDTH_DP.dp.toPx() },
    )
    fun dispatch(e: HyleSwipeEvent) { state = reduceSwipe(state, e, geo, startCfg, endCfg) }

    LaunchedEffect(state.phase, state.committedIndex) {
        val i = state.committedIndex
        val s = state.committedSide
        if (state.phase == HyleSwipePhase.COMMITTED && i != null && s != null) {
            onAction(s, i)
            state = HyleSwipeState()
        }
    }
    val reduced = LocalHyleReducedMotion.current || systemAnimationsOff()
    val shown by animateFloatAsState(state.offsetPx, if (dragging || reduced) snap() else tween(120), label = "swipe")
    val shownNow by rememberUpdatedState(shown)
    val a11y = (startList.mapIndexed { i, a -> HyleSide.START to (i to a) } + endList.mapIndexed { i, a -> HyleSide.END to (i to a) })

    Box(
        modifier
            .fillMaxWidth()
            .onGloballyPositioned { widthPx = it.size.width.toFloat(); xInWindow = it.positionInWindow().x }
            .semantics {
                customActions = a11y.map { (side, ia) ->
                    CustomAccessibilityAction(swipeActionSpoken(ia.second.label, rowLabel)) { onAction(side, ia.first); true }
                }
            },
    ) {
        if (shown != 0f) {
            // Underlay: only while the content is moved, hidden from TalkBack via clearAndSetSemantics (custom actions cover it).
            val side = if (shown > 0f) HyleSide.START else HyleSide.END
            val list = if (side == HyleSide.START) startList else endList
            Row(
                Modifier.matchParentSize().clearAndSetSemantics {},
                horizontalArrangement = if (side == HyleSide.START) Arrangement.Start else Arrangement.End,
            ) {
                list.forEachIndexed { i, a ->
                    val tint = if (a.destructive) LocalHyleRoles.current.dangerText else c.violet
                    Column(
                        Modifier
                            .width(HyleSwipeMetrics.ACTION_WIDTH_DP.dp)
                            .fillMaxHeight()
                            .background(c.raised)
                            .semantics { role = Role.Button }
                            .clickable { dispatch(HyleSwipeEvent.TapAction(side, i)) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        a.mark?.let { HyleMarkCanvas(it, tint, null, size = HyleMarkSize.MEDIUM) }
                        Text(a.label.uppercase(), color = tint, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }
        Box(
            Modifier
                .offset { IntOffset(shown.roundToInt(), 0) }
                .pointerInput(startCfg, endCfg, geo) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        dispatch(HyleSwipeEvent.Down(swipeDownX(down.position.x, shownNow)))
                        if (state.ignored) return@awaitEachGesture
                        var total = 0f
                        val slop = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                            change.consume(); total += over
                        }
                        if (slop != null) {
                            dragging = true
                            dispatch(HyleSwipeEvent.Move(total))
                            horizontalDrag(slop.id) { change ->
                                total += change.positionChange().x
                                change.consume()
                                dispatch(HyleSwipeEvent.Move(total))
                            }
                            dispatch(HyleSwipeEvent.Up)
                            dragging = false
                        } else {
                            // A plain tap on a revealed row's body closes it.
                            dispatch(HyleSwipeEvent.Close)
                        }
                    }
                },
        ) { content() }
    }
}
