package com.asystemofcells.hyle.cells

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.verticalScrollAxisRange
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.asystemofcells.hyle.component.hyleFieldText
import com.asystemofcells.hyle.component.hyleFieldHeight
import com.asystemofcells.hyle.theme.LocalHyleColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import com.asystemofcells.hyle.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.error as semanticsError

/**
 * The keyboard focus ring: shown only while the keyboard (Tab) is driving, never after a touch or click,
 * where the wash already says "this is the field". Null when it should not draw.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun keyboardFocusRing(focused: Boolean, color: Color): Color? {
    val mode = LocalInputModeManager.current
    return if (focused && mode.inputMode == InputMode.Keyboard) color else null
}

/** That ring round anything pressable, just inside its edge. */
@Composable
internal fun Modifier.keyboardRing(source: androidx.compose.foundation.interaction.InteractionSource, radius: androidx.compose.ui.unit.Dp = 8.dp): Modifier {
    val focused by source.collectIsFocusedAsState()
    val ring = keyboardFocusRing(focused, LocalHyleColors.current.violet) ?: return this
    return drawWithContent {
        drawContent()
        val w = 2.dp.toPx()
        drawRoundRect(ring, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(radius.toPx()), Stroke(w))
    }
}

// Popover geometry, in pill heights (from the owner's popover states).
private const val ROW_H = 0.91f
private const val PAD_TOP_H = 0.02f
private const val PAD_BOTTOM_H = 0.105f
private const val FLAG_FOCUS_H = 0.53f
private const val FLAG_REST_H = 0.34f
private const val LOOP_ROWS = 4

private class PanelShape(val top: Float, val bottom: Float, val radius: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rounded(RoundRect(0f, top, size.width, bottom, CornerRadius(radius)))
}

private fun mod(a: Int, m: Int) = ((a % m) + m) % m

@Composable
internal fun HyleSelectField(
    value: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
    label: String,
    modifier: Modifier,
    mandatory: Boolean,
    placeholder: String,
    looped: Boolean,
    optionPainter: (@Composable (Int) -> Painter?)?,
    enabled: Boolean,
    error: String?,
) {
    val c = LocalHyleColors.current
    val density = LocalDensity.current
    val needed = stringResource(R.string.hyle_needed)
    val scope = rememberCoroutineScope()
    val labels = remember(options, placeholder) { listOf(placeholder) + options }
    val n = labels.size
    val committed = if (value.isEmpty()) 0 else (options.indexOf(value) + 1).coerceAtLeast(0)

    val tall = hyleFieldHeight()
    val hPx = with(density) { tall.toPx() }
    val rowPx = hPx * ROW_H
    val upMax = (LOOP_ROWS + 0.5f) * rowPx + PAD_TOP_H * hPx
    val downMax = (LOOP_ROWS + 0.5f) * rowPx + PAD_BOTTOM_H * hPx

    var shown by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    val openT = remember { Animatable(0f) }
    var pos by remember { mutableFloatStateOf(0f) }
    var targetIdx by remember { mutableIntStateOf(0) }
    var anim by remember { mutableStateOf<Job?>(null) }
    var widthPx by remember { mutableIntStateOf(0) }

    fun clampPos(p: Float) = if (looped) p else p.coerceIn(0f, (n - 1).toFloat())
    fun clampIdx(i: Int) = if (looped) i else i.coerceIn(0, n - 1)

    fun glide(to: Int, millis: Int = 220) {
        anim?.cancel()
        targetIdx = to
        anim = scope.launch {
            val a = Animatable(pos)
            a.animateTo(to.toFloat(), tween(millis, easing = FastOutSlowInEasing)) { pos = this.value }
        }
    }

    fun close(commitIdx: Int?) {
        if (closing || !shown) return
        closing = true
        val v = commitIdx ?: if (looped) committed + n * ((pos - committed) / n).roundToInt() else committed
        scope.launch {
            if (commitIdx != null) onSelect(mod(commitIdx, n) - 1)
            glide(v, 200)
            openT.animateTo(0f, tween(200, easing = LinearEasing))
            shown = false
            closing = false
        }
    }

    fun open() {
        if (shown || closing || !enabled) return
        pos = committed.toFloat(); targetIdx = committed
        shown = true
        scope.launch { openT.snapTo(0f); openT.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
    }

    // Switched off while its list is open: the list goes, and nothing is chosen.
    LaunchedEffect(enabled) { if (!enabled) close(null) }

    // The closed field.
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val ring = keyboardFocusRing(focused && enabled, c.violet)
    val hasPictures = optionPainter != null
    val closedFlag = if (committed > 0) optionPainter?.invoke(committed) else null
    val closedGlyph = when {
        !enabled -> FieldGlyph.Off
        error != null -> FieldGlyph.Alert
        committed == 0 && mandatory -> FieldGlyph.Star
        else -> FieldGlyph.Dot
    }
    val closedPaint = rememberCapsuleAnim(capsulePaint(c, closedGlyph, if (error != null) CapsuleWash.Error else CapsuleWash.None, enabled = enabled, chevrons = true, flag = closedFlag, ring = ring))

    Column(modifier) {
        if (label.isNotBlank()) HyleLabelRow(label)
        Box(
            Modifier
                .fillMaxWidth()
                .height(tall)
                .onSizeChanged { widthPx = it.width }
                .hyleContainer(closedPaint)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.DropdownList) { open() }
                .semantics {
                    contentDescription = label
                    stateDescription = value.ifEmpty { if (mandatory) "$placeholder, $needed" else placeholder }
                    if (error != null) semanticsError(error)
                }
                .padding(start = tall * FieldGeometry.TEXT_START_H, end = tall * 1.1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                value.ifEmpty { placeholder },
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = hyleFieldText()),
                color = if (!enabled) c.textDisabled else if (value.isEmpty()) c.textMid else c.textHigh,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (shown) {
                // Near an edge of the screen the whole list moves away from it. The extents are those of the row it opens on.
                val rowsUp = if (looped) LOOP_ROWS else min(LOOP_ROWS, committed)
                val rowsDown = if (looped) LOOP_ROWS else min(LOOP_ROWS, n - 1 - committed)
                val above = (rowsUp + 0.5f) * rowPx + PAD_TOP_H * hPx
                val below = (rowsDown + 0.5f) * rowPx + PAD_BOTTOM_H * hPx
                val provider = remember(upMax, above, below) {
                    object : PopupPositionProvider {
                        override fun calculatePosition(
                            anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize,
                        ): IntOffset {
                            val centre = anchorBounds.center.y.toFloat()
                            val edge = hPx * 0.2f
                            val under = centre + below - (windowSize.height - edge)
                            val over = edge - (centre - above)
                            val lift = when {
                                under > 0f -> min(under, max(0f, -over))
                                over > 0f -> -min(over, max(0f, -under))
                                else -> 0f
                            }
                            return IntOffset(anchorBounds.left, (centre - lift - upMax).roundToInt())
                        }
                    }
                }
                Popup(
                    popupPositionProvider = provider,
                    onDismissRequest = { close(null) },
                    properties = PopupProperties(focusable = true, clippingEnabled = false),
                ) {
                    PopoverBody(
                        name = label, labels = labels, looped = looped, mandatory = mandatory, committed = committed,
                        optionPainter = optionPainter, hasPictures = hasPictures,
                        hPx = hPx, rowPx = rowPx, upMax = upMax, downMax = downMax, widthPx = widthPx,
                        pos = { pos }, onPos = { pos = clampPos(it) }, openT = { openT.value },
                        targetIdx = targetIdx, clampIdx = ::clampIdx, clampPos = ::clampPos,
                        onGlide = { glide(it) }, onStopAnim = { anim?.cancel() },
                        onCommit = { close(it) }, onCancel = { close(null) },
                    )
                }
            }
        }
        if (error != null) {
            Text(
                error,
                style = MaterialTheme.typography.bodyMedium,
                color = c.textHigh,
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics {}.padding(top = 6.dp, start = tall * FieldGeometry.TEXT_START_H),
            )
        }
    }
}

@Composable
private fun PopoverBody(
    name: String,
    labels: List<String>,
    looped: Boolean,
    mandatory: Boolean,
    committed: Int,
    optionPainter: (@Composable (Int) -> Painter?)?,
    hasPictures: Boolean,
    hPx: Float,
    rowPx: Float,
    upMax: Float,
    downMax: Float,
    widthPx: Int,
    pos: () -> Float,
    onPos: (Float) -> Unit,
    openT: () -> Float,
    targetIdx: Int,
    clampIdx: (Int) -> Int,
    clampPos: (Float) -> Float,
    onGlide: (Int) -> Unit,
    onStopAnim: () -> Unit,
    onCommit: (Int) -> Unit,
    onCancel: () -> Unit,
) {
    val c = LocalHyleColors.current
    val density = LocalDensity.current
    val n = labels.size
    val light = c.inset.luminance() >= 0.5f
    val panelColor = if (light) Color(com.asystemofcells.hyle.tokens.HyleTokens.Color.themeLightPane) else c.inset
    val rowDp = with(density) { rowPx.toDp() }
    val hDp = with(density) { hPx.toDp() }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    // Panel extents around the frame row (frame centre is at [upMax] from the popup top).
    fun upExt(p: Float): Float {
        val rows = if (looped) LOOP_ROWS.toFloat() else min(LOOP_ROWS.toFloat(), p)
        return max(hPx / 2f, (rows + 0.5f) * rowPx + PAD_TOP_H * hPx)
    }
    fun downExt(p: Float): Float {
        val rows = if (looped) LOOP_ROWS.toFloat() else min(LOOP_ROWS.toFloat(), (n - 1) - p)
        return max(hPx / 2f, (rows + 0.5f) * rowPx + PAD_BOTTOM_H * hPx)
    }
    fun ease(t: Float): Float { val u = 1f - t; return 1f - u * u * u }

    val base by remember { derivedStateOf { floor(pos()).toInt() - 5 } }
    val sel by remember { derivedStateOf { pos().roundToInt() } }

    // What the frame shows: the focused row's picture, or the field's own badge when there are no pictures.
    val selIdx = mod(sel, n)
    val frameFlag = if (hasPictures && selIdx > 0) optionPainter?.invoke(selIdx) else null
    val frameGlyph = when {
        hasPictures -> if (selIdx == 0) (if (mandatory) FieldGlyph.Star else FieldGlyph.Dot) else FieldGlyph.Dot
        committed == 0 && mandatory -> FieldGlyph.Star
        else -> FieldGlyph.Dot
    }
    val frame = rememberCapsuleAnim(capsulePaint(c, frameGlyph, CapsuleWash.None, chevrons = true, flag = frameFlag))

    val widthDp = with(density) { widthPx.toDp() }
    val heightDp = with(density) { (upMax + downMax).toDp() }

    // The size of the text or the options can change while the list is open, so a tap reads them as they are then.
    val tapped by rememberUpdatedState<(Float) -> Unit> { y ->
        // The window is as tall as the longest list, so a tap past a short one is a tap outside it.
        val on = y > upMax - upExt(pos()) && y < upMax + downExt(pos())
        if (on) onCommit(clampIdx(pos().roundToInt() + ((y - upMax) / rowPx).roundToInt())) else onCancel()
    }

    Box(
        Modifier
            .size(widthDp, heightDp)
            .graphicsLayer {
                val k = ease(openT())
                val p = pos()
                val top = upMax - (hPx / 2f + (upExt(p) - hPx / 2f) * k)
                val bottom = upMax + (hPx / 2f + (downExt(p) - hPx / 2f) * k)
                shape = PanelShape(top, bottom, hPx / 2f)
                clip = true
                shadowElevation = 8.dp.toPx() * k
                ambientShadowColor = Color.Black.copy(alpha = 0.25f)
                spotShadowColor = Color.Black.copy(alpha = 0.25f)
            }
            .background(panelColor)
            // A list of [n] with one chosen. A long one goes round, so it can always be scrolled both ways.
            .semantics {
                if (name.isNotBlank()) paneTitle = name
                stateDescription = labels[selIdx]
                selectableGroup()
                collectionInfo = CollectionInfo(rowCount = n, columnCount = 1)
                verticalScrollAxisRange = if (looped) ScrollAxisRange({ 1f }, { 2f }) else ScrollAxisRange({ pos() }, { (n - 1).toFloat() })
                scrollBy { _, y -> onGlide(clampIdx(targetIdx + (y / rowPx).roundToInt())); true }
                dismiss { onCancel(); true }
            }
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (e.key) {
                    Key.DirectionDown -> { onGlide(clampIdx(targetIdx + 1)); true }
                    Key.DirectionUp -> { onGlide(clampIdx(targetIdx - 1)); true }
                    Key.MoveHome -> { onGlide(if (looped) targetIdx - targetIdx.mod(n) else 0); true }
                    Key.MoveEnd -> { onGlide(if (looped) targetIdx - targetIdx.mod(n) + n - 1 else n - 1); true }
                    Key.Enter, Key.NumPadEnter, Key.DirectionCenter, Key.Spacebar, Key.Tab -> { onCommit(targetIdx); true }
                    Key.Escape -> { onCancel(); true }
                    else -> false
                }
            }
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { dy -> onPos(pos() - dy / rowPx) },
                onDragStarted = { onStopAnim() },
                onDragStopped = { v ->
                    val proj = pos() - v / rowPx * 0.16f
                    onGlide(clampIdx(proj.roundToInt()))
                },
            )
            .pointerInput(Unit) {
                detectTapGestures { o -> tapped(o.y) }
            },
    ) {
        for (j in 0 until 12) {
            val v = base + j
            if (!looped && (v < 0 || v > n - 1)) continue
            val idx = mod(v, n)
            // Known by its row, so that a screen reader's place stays on the same words as the list moves.
            key(v) {
            val painter = if (idx > 0) optionPainter?.invoke(idx) else null
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(rowDp)
                    .graphicsLayer {
                        translationY = upMax + (v - pos()) * rowPx - rowPx / 2f
                        alpha = if (pos().roundToInt() == v) 1f else ease(openT())
                    }
                    .semantics(mergeDescendants = true) {
                        role = Role.RadioButton
                        selected = idx == committed
                        collectionItemInfo = CollectionItemInfo(rowIndex = idx, rowSpan = 1, columnIndex = 0, columnSpan = 1)
                        onClick { onCommit(clampIdx(v)); true }
                    },
            ) {
                Text(
                    labels[idx],
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = hyleFieldText()),
                    color = if (idx == 0) c.textMid else c.textHigh,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = hDp * FieldGeometry.TEXT_START_H, end = hDp * 1.1f),
                )
                if (painter != null) {
                    val d = hDp * FLAG_FOCUS_H
                    Image(
                        painter, null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset(x = hDp * 0.5f - d / 2f)
                            .size(d)
                            .graphicsLayer {
                                // Rows away from the frame show their picture smaller.
                                val dist = min(1f, kotlin.math.abs(v - pos()))
                                val s = (FLAG_REST_H + (FLAG_FOCUS_H - FLAG_REST_H) * (1f - dist)) / FLAG_FOCUS_H
                                scaleX = s; scaleY = s
                            },
                    )
                }
            }
            }
        }
        // The frame: badge and chevron disc stay put while the list scrolls under them.
        Canvas(Modifier.fillMaxSize()) {
            translate(top = upMax - hPx / 2f) { drawCapsuleChrome(frame, size.width, hPx) }
        }
    }
}
