package com.asystemofcells.hyle.cells

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.asystemofcells.hyle.theme.toHexRgb
import com.asystemofcells.hyle.theme.ThemeGrowth
import com.asystemofcells.hyle.theme.HyleBody
import com.asystemofcells.hyle.theme.HyleColors
import com.asystemofcells.hyle.theme.HyleRoles
import com.asystemofcells.hyle.theme.LocalHyleBody
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.theme.clampForContrast
import com.asystemofcells.hyle.theme.contrastRatio
import com.asystemofcells.hyle.tokens.HyleTokens
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import com.asystemofcells.hyle.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration

/** One cell of a group. [source] and [needsYou] put a light before the name: a disc, a ring or a broken ring. */
@Immutable
data class HyleCell(
    val label: String,
    val enabled: Boolean = true,
    /** Where this runs or came from, said before the press. */
    val source: HyleProvenanceSource? = null,
    val needsYou: Boolean = false,
)

/**
 * A button whose body shows what the press will do ([act]). Without an act it is a plain hard square. The act is
 * carried out once from the press, 300 ms in all, and [onClick] fires at once: it never waits for the motion.
 *
 * [working] splits the one cell in two while a job runs, and closes it when the job is done. A press does nothing until then.
 * [failed] says that it did not work, until the app sets it back: a broken carnelian edge and a point before the name.
 * TalkBack hears that it works, and how it ended.
 */
@Composable
fun HyleCellButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    act: HyleAct? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    working: Boolean = false,
    source: HyleProvenanceSource? = null,
    needsYou: Boolean = false,
    height: Dp = LocalHyleBody.current.height,
    organism: String = LocalHyleBody.current.organism,
    failed: Boolean = false,
) = Tissue(
    listOf(HyleCell(text, enabled, source, needsYou)), modifier, act = act, primary = primary, working = working, failed = failed && !working,
    height = height, organism = organism, use = Use.Press { onClick() },
)

/** Actions that belong together: one hard square, divided by seams that belong to the two names beside them. */
@Composable
fun HyleCellGroup(
    cells: List<HyleCell>,
    onPress: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    fill: Boolean = false,
    height: Dp = LocalHyleBody.current.height,
    organism: String = LocalHyleBody.current.organism,
) = Tissue(cells, modifier, label = label, fill = fill, height = height, organism = organism, use = Use.Press(onPress))

/**
 * One of several. The chosen cell is filled and its name set in contrast. A capsule by default, because a choice is
 * a value; pass [HyleCellsShape.SQUARE] when the cells are states.
 */
@Composable
fun HyleCellChoice(
    cells: List<HyleCell>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    shape: HyleCellsShape = HyleCellsShape.CAPSULE,
    fill: Boolean = false,
    height: Dp = LocalHyleBody.current.height,
    organism: String = LocalHyleBody.current.organism,
) = Tissue(cells, modifier, label = label, shape = shape, fill = fill, height = height, organism = organism, use = Use.One(selected, onSelect))

/** Any of several. Each chosen cell is filled. */
@Composable
fun HyleCellSwitches(
    cells: List<HyleCell>,
    selected: Set<Int>,
    onChange: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    shape: HyleCellsShape = HyleCellsShape.CAPSULE,
    fill: Boolean = false,
    height: Dp = LocalHyleBody.current.height,
    organism: String = LocalHyleBody.current.organism,
) = Tissue(cells, modifier, label = label, shape = shape, fill = fill, height = height, organism = organism, use = Use.Many(selected, onChange))

/**
 * A button that opens into choices. Its right end has one round outlet for each, and the menu it opens is joined to
 * it, because it came out of it.
 */
@Composable
fun HyleCellMenuButton(
    text: String,
    options: List<HyleCell>,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = LocalHyleBody.current.height,
    organism: String = LocalHyleBody.current.organism,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Tissue(
            listOf(HyleCell(text, enabled)), Modifier, act = HyleAct.SHARE, ways = options.size, height = height,
            organism = organism, use = Use.Press { open = !open }, opened = open,
        )
        if (open) {
            var placed by remember { mutableStateOf(MenuPlace(0, false)) }
            val place = remember { MenuPlacer { placed = it } }
            place.gap = with(LocalDensity.current) { MENU_GAP.roundToPx() }
            place.pad = with(LocalDensity.current) { MENU_PAD.roundToPx() }
            Popup(popupPositionProvider = place, onDismissRequest = { open = false }, properties = PopupProperties(focusable = true)) {
                HyleCellMenu(options, name = text, joinAt = placed.joinX, above = placed.above, height = height, organism = organism) { i -> open = false; onPick(i) }
            }
        }
    }
}

private val MENU_GAP = 10.dp
private val MENU_PAD = 12.dp

/** The menu itself, joined at [joinAt] px along its near side. Apart from the popup so it can be pictured. */
@Composable
internal fun HyleCellMenu(
    options: List<HyleCell>,
    joinAt: Int,
    above: Boolean,
    height: Dp = LocalHyleBody.current.height,
    organism: String = LocalHyleBody.current.organism,
    settled: Boolean = false,
    /** Said when it opens: the button it came out of. */
    name: String = "",
    onPick: (Int) -> Unit,
) {
    val c = LocalHyleColors.current
    val still = LocalHyleReducedMotion.current || systemAnimationsOff() || LocalHyleBody.current.moves == 0
    val grown = remember { Animatable(if (still || settled) 1f else 0f) }
    LaunchedEffect(Unit) { if (grown.value < 1f) grown.animateTo(1f, tween(280, easing = LinearEasing)) }
    // A menu taller than the screen is scrolled.
    Box(Modifier.semantics { if (name.isNotBlank()) paneTitle = name }.verticalScroll(rememberScrollState()).padding(MENU_PAD)) {
        // The page behind steps back, so the menu needs no box round it.
        Box(Modifier.matchParentSize().blur(7.dp, BlurredEdgeTreatment.Unbounded).background(c.ink, RoundedCornerShape(24.dp)))
        Tissue(
            options, Modifier.drawBehind {
                val g = MENU_GAP.toPx()
                val y = g / 2 + 0.5f.dp.toPx()
                val half = 13.dp.toPx()
                val x = joinAt.toFloat().coerceIn(half + y, max(half + y, size.width - half - y))
                val steps = Trace().apply {
                    val far = -g - 1.dp.toPx()
                    val near = 1.dp.toPx()
                    m((x - half).toDouble(), far.toDouble()); a(y.toDouble(), (x - half).toDouble(), near.toDouble())
                    l((x + half).toDouble(), near.toDouble()); a(y.toDouble(), (x + half).toDouble(), far.toDouble()); z()
                }
                withTransform({ if (above) scale(1f, -1f) }) { drawPath(steps.toPath(), c.inset) }
            },
            height = height, organism = organism, grown = grown.asState(), anchor = 0.1, menu = true, use = Use.Press(onPick),
        )
    }
}

private data class MenuPlace(val joinX: Int, val above: Boolean)

/** Below the button, above it when there is no room, and never off the side of the screen. */
private class MenuPlacer(val tell: (MenuPlace) -> Unit) : PopupPositionProvider {
    var gap = 0
    var pad = 0
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val wide = popupContentSize.width - 2 * pad
        val start = if (layoutDirection == LayoutDirection.Rtl) anchorBounds.right - wide else anchorBounds.left
        val left = min(start, windowSize.width - pad - wide).coerceAtLeast(pad)
        val below = anchorBounds.bottom + gap - pad
        val above = below + popupContentSize.height > windowSize.height && anchorBounds.top - gap - popupContentSize.height + pad >= 0
        val meet = anchorBounds.left + (anchorBounds.width * if (layoutDirection == LayoutDirection.Rtl) 0.6f else 0.4f).roundToInt()
        tell(MenuPlace(meet - left, above))
        return IntOffset(left - pad, if (above) anchorBounds.top - gap - popupContentSize.height + pad else below)
    }
}

// ── the paint ─────────────────────────────────────────────────────────────────

/** Every colour a tissue uses, worked out from the app's palette so any accent stays readable. */
@Immutable
internal data class CellPaint(
    val ground: Color, val pane: Color, val control: Color, val pressed: Color, val edge: Color,
    val ink: Color, val ink2: Color, val ink3: Color,
    val lit: Color, val accent: Color, val shade: Color, val onAccent: Color,
    /** The accent as words, and the fill of a chosen cell: 4.5:1 against the ground it is read with. */
    val accentInk: Color,
    /** The bright top and deep foot of a filled shape, and the edge of one whose work runs on this device: dark only. */
    val top: Color, val foot: Color, val held: Color, val rim: Color?,
    val signal: Color, val mark: Color, val local: Color, val cloud: Color, val light: Boolean,
)

internal fun cellPaint(c: HyleColors, r: HyleRoles, body: HyleBody = HyleBody()): CellPaint {
    val light = c.inset.luminance() >= 0.5f
    val on = c.onViolet
    // The lit and shaded edges only stay when the name still reads on them.
    fun edge(want: Color) = if (contrastRatio(on, want) >= 4.5f) want else c.violet
    val own = if (light) null else ThemeGrowth.ramp(c.violet.toHexRgb().lowercase(), true)
    val violet = c.violet == Color(HyleTokens.Color.themeDarkAccent)
    fun hue(h: String) = Color(0xFF000000 or h.drop(1).toLong(16))
    val said = body.accentInk ?: clampForContrast(if (light) c.violet else c.violetHover, c.inset, 4.5f)
    return CellPaint(
        ground = c.ink, pane = c.raised, control = c.inset,
        pressed = body.pressed ?: Color(if (light) HyleTokens.Color.themeLightPressed else HyleTokens.Color.themeDarkPressed),
        edge = r.controlEdge, ink = c.textHigh, ink2 = r.inkMid,
        ink3 = body.ink3 ?: Color(if (light) HyleTokens.Color.themeLightInk3 else HyleTokens.Color.themeDarkInk3),
        lit = edge(c.violetHover), accent = c.violet, shade = edge(c.violetPressed), onAccent = on,
        accentInk = said, held = if (contrastRatio(c.violet, c.ink) < 4.5f) said else c.violet,
        top = body.accentTop ?: when { own == null -> edge(c.violetHover); violet -> Color(HyleTokens.Color.themeDarkAccentTop); else -> hue(own.top) },
        foot = body.accentFoot ?: when { own == null -> edge(c.violetPressed); violet -> Color(HyleTokens.Color.themeDarkAccentFoot); else -> hue(own.foot) },
        rim = (body.localRim ?: Color(if (light) HyleTokens.Color.themeLightLocalRim else HyleTokens.Color.themeDarkLocalRim)).takeIf { it.alpha > 0f },
        signal = Color(HyleTokens.Color.colorPaletteSignalDanger),
        mark = Color(HyleTokens.Color.colorPaletteMatterBlackSilicon),
        local = Color(HyleTokens.Color.colorPaletteProvenanceNative), cloud = Color(HyleTokens.Color.colorPaletteProvenanceCloud),
        light = light,
    )
}

/** Fractions of the cell height left before and after the name. The act takes the room it needs. */
internal fun actPadding(act: HyleAct?, light: Boolean): Pair<Float, Float> = when (act) {
    HyleAct.SEND -> 0.42f to 0.5f
    HyleAct.BACK -> 0.5f to 0.42f
    HyleAct.REDUCE -> 0.42f to 0.58f
    HyleAct.JOIN, HyleAct.KEEP, HyleAct.REMOVE -> 0.42f to 0.84f
    HyleAct.SHARE -> 0.42f to 0.54f
    HyleAct.FIND -> (if (light) 0.5f - 7f / 48f else 1.14f) to 0.3f
    HyleAct.COPY, null -> 0.42f to 0.42f
}

// ── the tissue ────────────────────────────────────────────────────────────────

private sealed interface Use {
    class Press(val press: (Int) -> Unit) : Use
    class One(val at: Int, val choose: (Int) -> Unit) : Use
    class Many(val on: Set<Int>, val change: (Int, Boolean) -> Unit) : Use
}

/** Where the cells ended up, in px. A column is the same tissue turned on its side. */
private data class Plan(val col: Boolean, val ends: List<Int>, val along: Int, val across: Int)

internal fun Trace.toPath(): Path {
    val nodes = steps.map { s ->
        when (s) {
            is Step.Move -> PathNode.MoveTo(s.x.toFloat(), s.y.toFloat())
            is Step.Line -> PathNode.LineTo(s.x.toFloat(), s.y.toFloat())
            is Step.Quad -> PathNode.QuadTo(s.cx.toFloat(), s.cy.toFloat(), s.x.toFloat(), s.y.toFloat())
            is Step.Arc -> PathNode.ArcTo(s.rx.toFloat(), s.ry.toFloat(), 0f, s.large, s.sweep, s.x.toFloat(), s.y.toFloat())
            Step.Close -> PathNode.Close
        }
    }
    return PathParser().addPathNodes(nodes).toPath()
}

@Composable
private fun Tissue(
    cells: List<HyleCell>,
    modifier: Modifier,
    use: Use,
    label: String? = null,
    shape: HyleCellsShape = HyleCellsShape.SQUARE,
    act: HyleAct? = null,
    ways: Int = 3,
    primary: Boolean = false,
    working: Boolean = false,
    failed: Boolean = false,
    opened: Boolean? = null,
    fill: Boolean = false,
    height: Dp = 48.dp,
    organism: String = "hyle",
    grown: State<Float>? = null,
    anchor: Double = 0.5,
    menu: Boolean = false,
) {
    if (cells.isEmpty()) return
    val lone = cells.size == 1
    val body = LocalHyleBody.current
    val colours = LocalHyleColors.current
    val roles = LocalHyleRoles.current
    val p = remember(colours, roles, body) { cellPaint(colours, roles, body) }
    val haptics = rememberHyleHaptics()
    val still = LocalHyleReducedMotion.current || systemAnimationsOff() || LocalHyleBody.current.moves == 0
    val scope = rememberCoroutineScope()
    val names = cells.map { it.label }

    fun on(i: Int) = when (use) { is Use.Press -> false; is Use.One -> use.at == i; is Use.Many -> i in use.on }

    val touch = cells.indices.map { i -> key(i) { remember { MutableInteractionSource() } } }
    val down = touch.map { it.collectIsPressedAsState().value }
    val focused = touch.map { it.collectIsFocusedAsState().value }
    val ring = focused.map { keyboardFocusRing(it, p.accentInk) != null }

    // A pressed cell gives a little: its seams lean away, and a cell on its own draws in.
    val shifts = (0 until cells.size - 1).map { k ->
        key(k) { animateFloatAsState((if (down[k + 1]) 2f else 0f) - (if (down[k]) 2f else 0f), tween(if (still) 0 else 110, easing = EaseOutCubic), label = "seam") }
    }
    val squeeze = animateFloatAsState(if (lone && down[0] && !working) 1f else 0f, tween(if (still) 0 else 110, easing = EaseOutCubic), label = "squeeze")
    val acting = remember { Animatable(0f) }
    // The act first, then the work.
    val split = animateFloatAsState(if (working && lone && !acting.isRunning) 1f else 0f, tween(if (still) 0 else 140, easing = EaseOutCubic), label = "split")
    var plan by remember { mutableStateOf<Plan?>(null) }
    // Work that was here and is over, until the next press.
    var began by remember { mutableStateOf(false) }
    var ended by remember { mutableStateOf(false) }
    LaunchedEffect(working) { if (working) { began = true; ended = false } else if (began) { began = false; ended = true } }

    val press by rememberUpdatedState<(Int) -> Unit> { i ->
        ended = false
        if (!working) when (use) {
            is Use.One -> if (use.at != i) { haptics.play(HyleEvent.DETENT); use.choose(i) }
            is Use.Many -> (i !in use.on).let { haptics.play(if (it) HyleEvent.TOGGLE_ON else HyleEvent.TOGGLE_OFF); use.change(i, it) }
            is Use.Press -> {
                haptics.play(
                    when {
                        primary || menu -> HyleEvent.COMMIT
                        act == HyleAct.COPY || (opened == false) -> HyleEvent.CELL_DIVIDES
                        else -> HyleEvent.PRESS
                    },
                )
                if (act != null && !still && !acting.isRunning) {
                    scope.launch { acting.snapTo(0f); acting.animateTo(1f, tween(300, easing = LinearEasing)); acting.snapTo(0f) }
                }
                use.press(i)
            }
        }
    }

    val style = MaterialTheme.typography.labelLarge.copy(fontSize = (height.value * 0.18f + 6.4f).sp)
    Layout(
        modifier = modifier
            .then(if (use is Use.One) Modifier.selectableGroup() else Modifier)
            .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)
            .drawBehind {
                val at = plan ?: return@drawBehind
                val dp = density
                // Right to left, the whole tissue is seen in a mirror, acts and all.
                val turn = layoutDirection == LayoutDirection.Rtl && !at.col
                withTransform({ if (turn) scale(-1f, 1f); scale(dp, dp, Offset.Zero) }) {
                    drawCells(
                        cells, names, at.copyDp(dp), p, failed, shape, organism, act.takeIf { lone && split.value < 0.02f && at.across / dp < height.value * 1.3f }, ways, primary,
                        unit = height.value.toDouble().coerceAtMost((at.across / dp).toDouble()),
                        on = ::on, ring = ring, shifts = shifts.map { it.value.toDouble() }, squeeze = squeeze.value,
                        u = acting.value.toDouble(), split = split.value.toDouble(), grown = grown?.value?.toDouble() ?: 1.0, anchor = anchor, lean = body.lean,
                    )
                }
            },
        content = {
            cells.forEachIndexed { i, cell ->
                key(i) {
                    val said = listOfNotNull(
                        when (cell.source) {
                            HyleProvenanceSource.ON_DEVICE -> stringResource(R.string.hyle_on_device)
                            HyleProvenanceSource.CLOUD -> stringResource(R.string.hyle_cloud)
                            HyleProvenanceSource.NETWORK -> stringResource(R.string.hyle_network)
                            null -> null
                        },
                        if (cell.needsYou) stringResource(R.string.hyle_needs_you) else null,
                    )
                    val state = when {
                        working -> stringResource(R.string.hyle_working)
                        failed -> stringResource(R.string.hyle_failed)
                        ended -> stringResource(R.string.hyle_done)
                        opened != null -> stringResource(if (opened) R.string.hyle_open else R.string.hyle_closed)
                        else -> null
                    }
                    val name = Modifier.semantics {
                        text = AnnotatedString(cell.label)
                        if (said.isNotEmpty()) contentDescription = (listOf(cell.label) + said).joinToString(", ")
                        if (state != null) stateDescription = state
                        if (working || failed || ended) liveRegion = LiveRegionMode.Polite
                    }
                    val hit = when (use) {
                        is Use.Press -> Modifier.clickable(touch[i], null, cell.enabled, role = if (opened != null) Role.DropdownList else Role.Button) { press(i) }
                        is Use.One -> Modifier.selectable(use.at == i, touch[i], null, cell.enabled, Role.RadioButton) { press(i) }
                        is Use.Many -> Modifier.toggleable(i in use.on, touch[i], null, cell.enabled, Role.Checkbox) { press(i) }
                    }
                    Box(hit.then(name))
                }
            }
            cells.forEachIndexed { i, cell ->
                key(-1 - i) {
                    Row(
                        // The names wait until there are cells to hold them, and step out while the cell is split.
                        Modifier.clearAndSetSemantics {}.graphicsLayer {
                            alpha = if ((grown?.value ?: 1f) < 0.72f || split.value > 0.3f) 0f else 1f
                        },
                        horizontalArrangement = Arrangement.spacedBy(if (act == HyleAct.FIND) (height.value * 0.64f - 7f).dp else 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CellLight(cell, p, dark = on(i) && cell.enabled, failed = failed)
                        Text(
                            cell.label, style = style, overflow = TextOverflow.Ellipsis,
                            // On its own, or standing in a column, a cell takes as many lines as its name needs.
                            maxLines = if (lone || plan?.col == true) 6 else 1,
                            fontWeight = if (on(i)) FontWeight.SemiBold else FontWeight.Medium,
                            // Chosen and asleep: no fill, so the name is underlined, as on the web.
                            textDecoration = if (on(i) && !cell.enabled) TextDecoration.Underline else null,
                            color = when { on(i) && !cell.enabled -> p.ink; on(i) -> p.ground; !cell.enabled -> p.ink3; primary -> p.onAccent; else -> p.ink2 },
                        )
                    }
                }
            }
        },
    ) { found, box ->
        val n = cells.size
        val tall = height.roundToPx()
        val (a, b) = if (lone) actPadding(act, cells[0].source != null || cells[0].needsYou || failed) else 0.42f to 0.42f
        var start = (tall * a).roundToInt()
        var end = (tall * b).roundToInt()
        val least = 52.dp.roundToPx()
        val inner = found.drop(n).map { it.maxIntrinsicWidth(tall) }
        fun natural() = inner.map { max(least, it + start + end) }
        val room = if (box.hasBoundedWidth) box.maxWidth else Int.MAX_VALUE
        // On a narrow screen a row draws in; if that is not enough, it stands up.
        var wide = natural()
        if (!lone && wide.sum() > room) { start = 13.dp.roundToPx(); end = start; wide = natural() }
        val col = !lone && wide.sum() > room
        if (col) { start = (tall * 0.42f).roundToInt(); end = start; wide = natural() }
        val w = when {
            col -> (if (fill) room else wide.max()).coerceIn(min(box.minWidth, room), room)
            fill && box.hasBoundedWidth -> room
            else -> wide.sum().coerceIn(min(box.minWidth, room), room)
        }
        if (!col) {
            // Filling a width, all are as wide as each other, unless a name would be cut for it: then only what is left over is shared.
            wide = if (fill && inner.max() + 16.dp.roundToPx() <= w / n) List(n) { i -> (w * (i + 1)) / n - (w * i) / n } else {
                val extra = w - wide.sum()
                if (extra >= 0) wide.mapIndexed { i, v -> v + (extra * (i + 1)) / n - (extra * i) / n } else listOf(w)
            }
        }
        val grows = lone || col
        val said = found.drop(n).mapIndexed { i, m ->
            m.measure(Constraints(maxWidth = max(0, (if (col) w else wide[i]) - (if (fill && !col) 16.dp.roundToPx() else start + end)), maxHeight = if (grows) Constraints.Infinity else tall))
        }
        val each = said.map { if (grows) max(tall, it.height + 14.dp.roundToPx()) else tall }
        val h = if (col) each.sum() else each.max()
        val ends = (if (col) each else wide).runningReduce(Int::plus).dropLast(1)
        plan = Plan(col, ends, if (col) h else w, if (col) w else h)
        val hits = found.take(n).mapIndexed { i, m -> m.measure(Constraints.fixed(if (col) w else wide[i], each[i])) }
        layout(w, h) {
            repeat(n) { i ->
                val from = if (i == 0) 0 else ends[i - 1]
                val x = if (col) 0 else from
                val y = if (col) from else 0
                val cw = if (col) w else wide[i]
                hits[i].placeRelative(x, y)
                val slack = cw - start - end - said[i].width
                said[i].placeRelative(x + if (fill && !col) (cw - said[i].width) / 2 else start + if (col) 0 else max(0, slack) / 2, y + (each[i] - said[i].height) / 2)
            }
        }
    }
}

private class DpPlan(val col: Boolean, val ends: List<Double>, val along: Double, val across: Double)
private fun Plan.copyDp(density: Float) = DpPlan(col, ends.map { it / density.toDouble() }, along / density.toDouble(), across / density.toDouble())

/** A light before a name. The shape carries it; the colour repeats it. On a light ground it sits in a dark mark. */
@Composable
private fun CellLight(cell: HyleCell, p: CellPaint, dark: Boolean, failed: Boolean = false) {
    if (cell.source == null && !cell.needsYou && !failed) return
    Box(
        Modifier.size(14.dp).drawBehind {
            val c = Offset(size.width / 2, size.height / 2)
            val u = size.width / 100f
            if (dark) drawCircle(p.mark, size.width / 2 + 4.dp.toPx(), c)
            if (failed) { drawCircle(p.signal, 17f * u, c); return@drawBehind }
            if (cell.needsYou) {
                val r = 31f * u
                drawArc(
                    p.signal, -20f, 118f / (2f * Math.PI.toFloat() * 31f) * 360f, false, Offset(c.x - r, c.y - r),
                    Size(2 * r, 2 * r), style = Stroke(17f * u, cap = StrokeCap.Round),
                )
                return@drawBehind
            }
            val here = cell.source == HyleProvenanceSource.ON_DEVICE
            val tint = if (here) p.local else p.cloud
            val glow = 92f * u
            drawCircle(Brush.radialGradient(0.3f to tint.copy(alpha = if (here) 0.6f else 0.52f), 1f to tint.copy(alpha = 0f), center = c, radius = glow), glow, c)
            if (p.light || dark) drawCircle(p.mark, 50f * u, c)
            if (here) drawCircle(tint, 35f * u, c) else drawCircle(tint, 31f * u, c, style = Stroke(17f * u))
        },
    )
}

/** A gradient that runs the way the web's does, whatever the size of the body it fills. A column is drawn turned, so its light is turned back. */
private fun sweep(path: Path, lean: Float, col: Boolean, vararg stops: Pair<Float, Color>): Brush {
    val b = path.getBounds()
    val w = max(1f, b.width)
    val h = max(1f, b.height)
    val m = lean * lean + 1f
    val gx = (if (col) 1f else lean) / w / m
    val gy = (if (col) lean else 1f) / h / m
    val k = gx * gx + gy * gy
    return Brush.linearGradient(*stops, start = Offset(b.left, b.top), end = Offset(b.left + gx / k, b.top + gy / k))
}

private fun CellPaint.body(path: Path, col: Boolean = false) = sweep(path, 0.25f, col, 0f to pressed, 0.55f to control, 1f to pane)
/** A cell of several lines keeps its deep foot under the words, not behind the last of them. */
private fun tall(path: Path, col: Boolean, unit: Double) = path.getBounds().let { if (col) it.width else it.height } > unit * 1.3
private fun CellPaint.glad(path: Path, unit: Double, col: Boolean = false) =
    if (tall(path, col, unit)) sweep(path, 0.05f, col, 0f to top, 0.1f to lit, 0.9f to accent, 0.96f to shade, 1f to foot)
    else sweep(path, 0.22f, col, 0f to top, 0.2f to lit, 0.62f to accent, 0.84f to shade, 1f to foot)
private fun CellPaint.chosen(path: Path, unit: Double, col: Boolean = false) =
    if (tall(path, col, unit)) sweep(path, 0.05f, col, 0f to top, 0.3f to accentInk, 0.9f to accentInk, 0.96f to held, 1f to foot)
    else sweep(path, 0.22f, col, 0f to top, 0.45f to accentInk, 0.84f to held, 1f to foot)

/** Radium round a violet shape whose work runs here: a lit edge and the light it throws, in three rings. */
private fun DrawScope.localRim(path: Path, p: CellPaint, cell: HyleCell) {
    if (p.rim == null || cell.source != HyleProvenanceSource.ON_DEVICE) return
    for ((wide, a) in listOf(14f to 0.07f, 9f to 0.12f, 5f to 0.2f)) drawPath(path, p.rim, alpha = a, style = Stroke(wide))
    drawPath(path, p.rim, style = Stroke(2f))
}

/** Draws in dp, so the points here are the points the tests check. */
private fun DrawScope.drawCells(
    cells: List<HyleCell>, names: List<String>, at: DpPlan, p: CellPaint, failed: Boolean, shape: HyleCellsShape, organism: String,
    act: HyleAct?, ways: Int, primary: Boolean, unit: Double, on: (Int) -> Boolean, ring: List<Boolean>,
    shifts: List<Double>, squeeze: Float, u: Double, split: Double, grown: Double, anchor: Double, lean: Double,
) {
    val w = at.along
    val h = at.across
    val lone = cells.size == 1
    val first = cells[0]
    val f = (1 - (squeeze * 2.4) / h).toFloat()
    val edge = p.edge
    val dash = PathEffect.dashPathEffect(floatArrayOf(3f, 4f))
    val broken = Stroke(1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f)))
    val focus = Stroke(2f)
    // One cell on its own can be a choice too.
    val picked = lone && on(0) && first.enabled
    val bright = primary || picked
    fun CellPaint.fill(path: Path) = if (picked) chosen(path, unit) else if (primary) glad(path, unit) else body(path)
    // Round a violet button the ring stands off, because violet on violet cannot be seen.
    fun halo(path: Path) { drawPath(path, p.ink, style = Stroke(8f)); drawPath(path, p.ground, style = Stroke(4f)) }
    withTransform({
        translate((w / 2 * (1 - f)).toFloat(), (h / 2 * (1 - f)).toFloat())
        scale(f, f, Offset.Zero)
        // A column is the same tissue with its two directions swapped.
        if (at.col) transform(Matrix(floatArrayOf(0f, 1f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f)))
    }) {
        if (act != null) {
            for (part in HyleTissue.act(act, w, h, u, ways)) {
                val path = part.line.toPath()
                val a = part.opacity.toFloat()
                if (!first.enabled) { drawPath(path, edge, alpha = 0.8f * a, style = Stroke(1f, pathEffect = dash)); continue }
                when (part.kind) {
                    PartKind.TWIN -> { drawPath(path, p.pane); drawPath(path, edge, alpha = 0.8f, style = Stroke(1f)) }
                    PartKind.GLASS -> { drawPath(path, p.ground); drawPath(path, edge, alpha = 0.8f, style = Stroke(1f)) }
                    PartKind.HELD -> drawPath(path, if (picked) p.ground else if (primary) p.onAccent else p.ink3)
                    PartKind.LOOSE -> drawPath(path, p.signal, alpha = a, style = Stroke(1.5f))
                    PartKind.BODY, PartKind.PART -> {
                        if (bright && ring[0] && part.kind == PartKind.BODY) halo(path)
                        drawPath(path, p.fill(path))
                        if (part.kind == PartKind.BODY && ring[0] && !bright) drawPath(path, p.accentInk, style = focus)
                        else if (failed && part.kind == PartKind.BODY) drawPath(path, p.signal, style = broken)
                        else if (bright && part.kind == PartKind.BODY) localRim(path, p, first)
                        else if (!bright) drawPath(path, edge, alpha = 0.55f, style = Stroke(1f))
                    }
                }
            }
            return@withTransform
        }
        val st = HyleTissue.stand(w, h, grown, anchor)
        val line = HyleTissue.frame(st.now, h, shape, unit, st.left)
        val outer = line.line.toPath()
        if (lone && split < 0.02) {
            if (first.enabled && bright && ring[0]) halo(outer)
            if (first.enabled) drawPath(outer, p.fill(outer))
            // A break in the outline: it needs you.
            val nick = line.length.toFloat().let { PathEffect.dashPathEffect(floatArrayOf(it - 11f, 11f), it * 0.8f) }
            when {
                ring[0] && !bright -> drawPath(outer, p.accentInk, style = focus)
                !first.enabled -> drawPath(outer, edge, alpha = 0.8f, style = Stroke(1f, pathEffect = dash))
                failed -> drawPath(outer, p.signal, style = broken)
                first.needsYou -> drawPath(outer, edge, alpha = 0.85f, style = Stroke(1f, pathEffect = nick))
                !bright -> drawPath(outer, edge, alpha = 0.55f, style = Stroke(1f))
                else -> localRim(outer, p, first)
            }
            return@withTransform
        }
        drawPath(outer, p.ground)
        val bodies = HyleTissue.tissue(
            names, at.ends, w, h, shape, organism, variance = lean, shift = shifts, grown = grown, anchor = anchor, dividing = split, unit = unit,
        )
        var chosen = false
        var lit: Path? = null
        var here: Pair<Int, Path>? = null
        for (b in bodies) {
            val i = min(b.from, cells.size - 1)
            val one = lone || b.from == b.to
            val path = b.line.toPath()
            when {
                one && on(i) && cells[i].enabled -> { drawPath(path, p.chosen(path, unit, at.col)); here = i to path }
                one && !cells[i].enabled -> Unit
                primary -> drawPath(path, p.glad(path, unit, at.col))
                else -> drawPath(path, p.body(path, at.col))
            }
            if (one && ring.getOrElse(i) { false }) { lit = path; chosen = on(i) || primary }
        }
        if (lone) for (x in listOf(0.27, 0.73)) {
            val c = Offset((w * x).toFloat(), (h / 2).toFloat())
            val r = (4.5 * split).toFloat()
            val away = first.source != null && first.source != HyleProvenanceSource.ON_DEVICE
            if (p.light && !bright) drawCircle(p.mark, r * 1.5f, c)
            if (away) drawCircle(p.cloud, r, c, style = Stroke(2f)) else drawCircle(if (picked) p.ground else if (primary) p.onAccent else p.local, r, c)
        }
        drawPath(outer, edge, alpha = 0.8f, style = Stroke(1f))
        here?.let { (i, path) -> if (cells[i].enabled) localRim(path, p, cells[i]) }
        lit?.let { drawPath(it, if (chosen) p.ink else p.accentInk, style = focus) }
    }
}
