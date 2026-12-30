package com.asystemofcells.hyle.component

import android.view.PointerIcon as AndroidPointerIcon
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.asystemofcells.hyle.R
import androidx.compose.ui.res.stringResource
import com.asystemofcells.hyle.cells.HyleGlowKind
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.cells.HyleMarkSize
import com.asystemofcells.hyle.cells.hyleGlow
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.tokens.HyleTokens
import kotlin.math.roundToInt

/**
 * A row (or column) of 1..4 panes with draggable dividers (plan D4). The CALLER owns [ratios]
 * (sum 1; repaired by [normaliseRatios] if not) and [focused]; every change is reported, nothing
 * is kept here. Each divider has a 28 dp hit area over a 4 dp bar, follows the pointer by drag,
 * equalises on double-click or Enter, and moves by arrow keys (Shift = big step) when focused. No
 * pane drops under [minSize]; if the panes cannot all fit at [minSize] the divider math pins them at
 * the midpoint of each pair and the container simply clips (the caller decides when to collapse
 * panes: use [splitFits]). F6 / Shift+F6 cycle [focused] through [onFocusedChange] when that is given.
 *
 * Math is JVM-proved (`HyleSplitMathTest`). Pointer hover, resize cursor, drag feel, double-click,
 * key repeat and a 5120 x 1440 docked display are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleSplitPane(
    ratios: List<Float>,
    onRatiosChange: (List<Float>) -> Unit,
    modifier: Modifier = Modifier,
    orientation: HyleSplitOrientation = HyleSplitOrientation.SIDE_BY_SIDE,
    minSize: Dp = 160.dp,
    maxPanes: Int = HYLE_SPLIT_MAX_PANES,
    focused: Int? = null,
    onFocusedChange: ((Int) -> Unit)? = null,
    pane: @Composable (index: Int) -> Unit,
) {
    val cap = maxPanes.coerceIn(1, HYLE_SPLIT_MAX_PANES)
    require(ratios.size in 1..cap) { "a split holds 1..$cap panes, got ${ratios.size}" }
    val r = remember(ratios) { normaliseRatios(ratios) }
    val horizontal = orientation == HyleSplitOrientation.SIDE_BY_SIDE
    val density = LocalDensity.current
    val currentRatios by rememberUpdatedState(r)
    val onChange by rememberUpdatedState(onRatiosChange)
    val focusCb by rememberUpdatedState(onFocusedChange)
    val focusNow by rememberUpdatedState(focused)

    BoxWithConstraints(
        modifier.onPreviewKeyEvent { e ->
            val cb = focusCb
            if (cb != null && e.type == KeyEventType.KeyDown && e.key == Key.F6) {
                focusCycle(currentRatios.size, focusNow, backwards = e.isShiftPressed)?.let(cb)
                true
            } else false
        },
    ) {
        val gutter = HYLE_SPLIT_GUTTER_DP.dp
        val hit = hitArea()
        val gutterPx = with(density) { gutter.toPx() }
        val totalPx = with(density) { (if (horizontal) maxWidth else maxHeight).toPx() }
        val usablePx = (totalPx - (r.size - 1) * gutterPx).coerceAtLeast(0f)
        val minPx = with(density) { minSize.toPx() }
        val sizes = paneSizesPx(r, totalPx, gutterPx)

        // Panes with empty gutters between them.
        val panes: @Composable (Int) -> Unit = { i ->
            val len = with(density) { sizes[i].toDp() }
            Box(if (horizontal) Modifier.width(len).fillMaxHeight() else Modifier.height(len).fillMaxWidth()) { pane(i) }
        }
        if (horizontal) {
            Row(Modifier.fillMaxSize()) {
                r.indices.forEach { i -> if (i > 0) Spacer(Modifier.width(gutter)); panes(i) }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                r.indices.forEach { i -> if (i > 0) Spacer(Modifier.height(gutter)); panes(i) }
            }
        }

        // Dividers overlay the gutters, 28 dp wide, so the hit area can exceed the 8 dp gutter.
        var edge = 0f
        for (i in 0 until r.size - 1) {
            edge += sizes[i]
            val centre = edge + i * gutterPx + gutterPx / 2f
            val start = centre - with(density) { hit.hitDp.dp.toPx() } / 2f
            val place = if (horizontal) Modifier.offset { IntOffset(start.roundToInt(), 0) }.width(hit.hitDp.dp).fillMaxHeight()
            else Modifier.offset { IntOffset(0, start.roundToInt()) }.height(hit.hitDp.dp).fillMaxWidth()
            val index = i
            HyleSplitDivider(
                orientation = orientation,
                spoken = dividerSpoken(r, index, orientation),
                percent = dividerPercent(r, index),
                onDragBy = { d -> onChange(dragDivider(currentRatios, index, d, usablePx, minPx)) },
                onKey = { key, big ->
                    val next = applyDividerKey(currentRatios, index, key, orientation, usablePx, minPx, stepPx = with(density) { 16.dp.toPx() }, big = big)
                    if (next != null) onChange(next)
                    next != null
                },
                modifier = place,
            )
        }
    }
}

/**
 * One divider: a 4 dp bar (grip) in a 28 dp hit area. Hover or drag lights the bar and widens it
 * to 6 dp; keyboard focus shows the glyph + word RESIZE in a tooltip as well as the lit bar, so
 * the state is never hue or width alone. Fills the size [modifier] gives it (HyleSplitPane
 * gives it the 28 dp strip). [onKey] returns true if it handled the key (so unhandled arrows keep
 * moving focus). TalkBack: both neighbours' shares as state, plus Grow / Shrink / Equalise actions.
 */
@Composable
fun HyleSplitDivider(
    orientation: HyleSplitOrientation,
    spoken: String,
    percent: Int,
    onDragBy: (deltaPx: Float) -> Unit,
    onKey: (key: HyleSplitKey, big: Boolean) -> Boolean,
    modifier: Modifier = Modifier,
) {
    val c = LocalHyleColors.current
    val horizontal = orientation == HyleSplitOrientation.SIDE_BY_SIDE
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focusedNow by interaction.collectIsFocusedAsState()
    var dragging by remember { mutableStateOf(false) }
    val hot = hovered || dragging || focusedNow
    val onDrag by rememberUpdatedState(onDragBy)
    val onKeyNow by rememberUpdatedState(onKey)
    val ctx = LocalContext.current
    val cursor = remember(horizontal) {
        PointerIcon(
            AndroidPointerIcon.getSystemIcon(
                ctx,
                if (horizontal) AndroidPointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW else AndroidPointerIcon.TYPE_VERTICAL_DOUBLE_ARROW,
            ),
        )
    }
    val grow = if (horizontal) HyleSplitKey.RIGHT else HyleSplitKey.DOWN
    val shrink = if (horizontal) HyleSplitKey.LEFT else HyleSplitKey.UP
    val resizeName = stringResource(R.string.hyle_resize_panes)
    val growName = stringResource(R.string.hyle_grow_first_pane)
    val shrinkName = stringResource(R.string.hyle_shrink_first_pane)
    val equalName = stringResource(R.string.hyle_equal_panes)

    Box(
        modifier
            .pointerHoverIcon(cursor)
            .hoverable(interaction)
            .draggable(
                state = rememberDraggableState { onDrag(it) },
                orientation = if (horizontal) Orientation.Horizontal else Orientation.Vertical,
                interactionSource = interaction,
                onDragStarted = { dragging = true },
                onDragStopped = { dragging = false },
            )
            .pointerInput(Unit) { detectTapGestures(onDoubleTap = { onKeyNow(HyleSplitKey.EQUALISE, false) }) }
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val k = when (e.key) {
                    Key.DirectionLeft -> HyleSplitKey.LEFT
                    Key.DirectionRight -> HyleSplitKey.RIGHT
                    Key.DirectionUp -> HyleSplitKey.UP
                    Key.DirectionDown -> HyleSplitKey.DOWN
                    Key.Enter, Key.NumPadEnter, Key.Home -> HyleSplitKey.EQUALISE
                    else -> return@onPreviewKeyEvent false
                }
                onKeyNow(k, e.isShiftPressed)
            }
            .focusable(interactionSource = interaction)
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = resizeName
                stateDescription = spoken
                progressBarRangeInfo = ProgressBarRangeInfo(percent.toFloat(), 0f..100f)
                customActions = listOf(
                    CustomAccessibilityAction(growName) { onKeyNow(grow, false) },
                    CustomAccessibilityAction(shrinkName) { onKeyNow(shrink, false) },
                    CustomAccessibilityAction(equalName) { onKeyNow(HyleSplitKey.EQUALISE, false) },
                )
            }
            .drawBehind {
                val bar = (if (hot) 6f else HYLE_SPLIT_VISIBLE_DP).dp.toPx()
                val grip = 40.dp.toPx()
                val colour = if (hot) c.violet else c.textMid
                if (hot) {
                    val line = 2.dp.toPx()
                    if (horizontal) drawRect(c.violet, Offset((size.width - line) / 2f, 0f), Size(line, size.height))
                    else drawRect(c.violet, Offset(0f, (size.height - line) / 2f), Size(size.width, line))
                }
                if (horizontal) {
                    drawRoundRect(colour, Offset((size.width - bar) / 2f, (size.height - grip) / 2f), Size(bar, grip), CornerRadius(bar / 2f))
                } else {
                    drawRoundRect(colour, Offset((size.width - grip) / 2f, (size.height - bar) / 2f), Size(grip, bar), CornerRadius(bar / 2f))
                }
            },
    ) {
        if (hovered || focusedNow) Popup(alignment = Alignment.TopCenter, offset = IntOffset(0, -96)) {
            Row(
                Modifier.clip(RoundedCornerShape(8.dp)).background(c.inset).padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (focusedNow) {
                    HyleMarkCanvas(HyleMark.POINTER, c.violet, null, size = HyleMarkSize.SMALL)
                    Text("RESIZE", color = c.violet, fontSize = HyleTokens.Dimension.fontSizeLabel.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                }
                Text(
                    "Drag, or arrows (Shift: bigger). Double-click equalises.",
                    color = c.textHigh, fontSize = HyleTokens.Dimension.fontSizeXs.sp,
                )
            }
        }
    }
}

/**
 * Header + body of one pane (plan D4; replaces the files PaneFrame, the terminal pane and the docked
 * pane). The header is [paneHeaderHeightDp] tall (48 touch, 40 docked) with the [title], the optional
 * [actions] row at the end, and, when [focused], the glyph + word [focusWord] (default FOCUS) next
 * to a lit top edge and an accent ring, so the focused pane is never marked by colour or glow alone.
 * The frame is a TalkBack pane landmark. Which word is final (FOCUS vs FOCUSED PANE) is owner
 * question Q6, hence the parameter. Glow render is NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HylePaneFrame(
    title: String,
    focused: Boolean,
    modifier: Modifier = Modifier,
    focusWord: String = HYLE_PANE_FOCUS_WORD,
    density: HyleDensity = LocalHyleDensity.current,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    val c = LocalHyleColors.current
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier
            .clip(shape)
            .background(c.raised, shape)
            .border(1.dp, if (focused) c.violet else c.hairline, shape)
            .then(if (focused) Modifier.hyleGlow(HyleGlowKind.ACCENT, 6.dp) else Modifier)
            .semantics(mergeDescendants = false) {
                paneTitle = title
                stateDescription = if (focused) "focused pane" else "not focused"
            },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(paneHeaderHeightDp(density).dp)
                .background(c.inset)
                .drawBehind {
                    if (focused) drawRect(c.violet, Offset(12.dp.toPx(), 0f), Size(size.width - 24.dp.toPx(), 2.dp.toPx()))
                }
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                title, color = c.textHigh, fontSize = HyleTokens.Dimension.fontSizeMd.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f),
            )
            if (focused) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                HyleMarkCanvas(HyleMark.POINTER, c.violet, null, size = HyleMarkSize.SMALL)
                Text(focusWord, color = c.violet, fontSize = HyleTokens.Dimension.fontSizeLabel.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, maxLines = 1)
            }
            actions()
        }
        Box(Modifier.weight(1f).fillMaxWidth(), content = content)
    }
}
