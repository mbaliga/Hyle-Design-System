package com.asystemofcells.hyle.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.cells.keyboardRing
import com.asystemofcells.hyle.cells.rememberHyleHaptics
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * HyleTree — desktop-class kit §1D: a generic hierarchical tree. The caller owns the data
 * (nodes + labels + icon kind + hasChildren), the expand-state (a set of expanded ids) and the
 * selection; this component only flattens, lays out, and dispatches the three tap targets a
 * row exposes — chevron (toggle expand), row body (select/open), long-press (context menu
 * hook). See [flattenHyleTree] for the pure flattening/expand-state/guide-depth logic, tested
 * independently of Compose in `HyleTreeTest`.
 */

/** What a row's leading glyph looks like. CUSTOM defers entirely to the caller's [HyleTree]
 *  `icon` slot — this component draws no default glyph for it. */
enum class HyleTreeIconKind { FOLDER, FILE, CUSTOM }

/** The tree as the caller supplies it: a forest of nodes, each optionally holding children.
 *  [hasChildren] is a genuine property of [HyleTreeItem] (not derived from [children].isNotEmpty())
 *  so a caller doing **lazy** loading can mark a node expandable before its children are fetched. */
data class HyleTreeItem(
    val id: String,
    val label: String,
    val iconKind: HyleTreeIconKind = HyleTreeIconKind.FILE,
    val hasChildren: Boolean = false,
    val children: List<HyleTreeItem> = emptyList(),
    /** W2b: styled label (e.g. a filter-match underline). When non-null it is drawn instead of [label];
     *  [label] stays the plain-text source of truth (keys, spoken text). */
    val labelAnnotated: AnnotatedString? = null,
    /** W2b: de-emphasised row (e.g. ignored file). Drawn with the disabled text role AND spoken
     *  as "dimmed", so the state is never only a colour. */
    val dimmed: Boolean = false,
    /** W2b: caller-supplied state word spoken after the label (e.g. "added, staged"). */
    val spokenState: String? = null,
)

/** One flattened, renderable row: everything [HyleTree] needs to lay it out, with no tree
 *  traversal left to do at render time. [depth] doubles as the indentation-guide count — see
 *  [flattenHyleTree]'s doc for why one full-height guide per row, at the same depth, is
 *  sufficient to read as one continuous line down a whole expanded subtree. */
data class HyleTreeRow(
    val id: String,
    val label: String,
    val iconKind: HyleTreeIconKind,
    val depth: Int,
    val hasChildren: Boolean,
    val expanded: Boolean,
    val labelAnnotated: AnnotatedString? = null,
    val dimmed: Boolean = false,
    val spokenState: String? = null,
)

/**
 * Pure depth-first flatten, gated by [expandedIds]: a node's children are only emitted when
 * its id is a member of [expandedIds] AND it [HyleTreeItem.hasChildren]. No Compose/Android
 * dependency — JVM-unit-tested.
 *
 * Guide-depth: each row's [HyleTreeRow.depth] is exactly the number of ancestor indentation
 * guides it should draw (one hairline per ancestor level, per the spec). Rendering each row's
 * guides at full row height and at a fixed per-depth x-offset is sufficient to make them read
 * as one continuous line "spanning the full height of the expanded span" without the renderer
 * tracking span boundaries itself: consecutive rows sharing an ancestor draw that ancestor's
 * guide at the same x on every row between the ancestor and the last row still inside its
 * subtree, and flattening naturally stops emitting that depth the moment the subtree ends.
 */
fun flattenHyleTree(roots: List<HyleTreeItem>, expandedIds: Set<String>): List<HyleTreeRow> {
    val out = mutableListOf<HyleTreeRow>()
    fun visit(items: List<HyleTreeItem>, depth: Int) {
        for (item in items) {
            val expanded = item.hasChildren && item.id in expandedIds
            out += HyleTreeRow(
                id = item.id,
                label = item.label,
                iconKind = item.iconKind,
                depth = depth,
                hasChildren = item.hasChildren,
                expanded = expanded,
                labelAnnotated = item.labelAnnotated,
                dimmed = item.dimmed,
                spokenState = item.spokenState,
            )
            if (expanded) visit(item.children, depth + 1)
        }
    }
    visit(roots, 0)
    return out
}

private val ROW_HEIGHT = 44.dp

/** The shipped row height, kept as the default so existing call sites do not move. */
internal val HYLE_TREE_LEGACY_ROW_HEIGHT: Dp = ROW_HEIGHT

/**
 * W2b: tree row height. [density] null (the default of [HyleTree]) keeps the shipped 44 dp so
 * existing call sites are unchanged; a non-null density uses the plan's A5 table (TOUCH 48,
 * POINTER 30). Pure, JVM-tested.
 */
fun hyleTreeRowHeight(density: HyleDensity?): Dp =
    if (density == null) HYLE_TREE_LEGACY_ROW_HEIGHT else hyleRowHeight(HyleRowKind.TREE, density)

/** What a tap on the row body does. */
enum class HyleTreeBodyAction { SELECT, TOGGLE }

/**
 * W2b pure rule. With [rowTogglesFolders] false (default) the body always selects and the chevron
 * is a separate target (shipped behaviour). With it true a row that has children toggles
 * expansion on body tap and the chevron stops being a separate target (phone: one big target).
 * Leaves always select.
 */
fun hyleTreeBodyAction(hasChildren: Boolean, rowTogglesFolders: Boolean): HyleTreeBodyAction =
    if (hasChildren && rowTogglesFolders) HyleTreeBodyAction.TOGGLE else HyleTreeBodyAction.SELECT

/** Whether the chevron is its own tap target. */
fun hyleTreeChevronIsTarget(hasChildren: Boolean, rowTogglesFolders: Boolean): Boolean =
    hasChildren && !rowTogglesFolders

/** Spoken row text: label, optional caller state, "dimmed" when dimmed. Never colour-only. */
fun hyleTreeSpokenLabel(row: HyleTreeRow): String =
    listOfNotNull(row.label, row.spokenState?.takeIf { it.isNotBlank() }, if (row.dimmed) "dimmed" else null)
        .joinToString(", ")
private val INDENT_UNIT = 18.dp
private val CHEVRON_SLOT = 28.dp
private val ICON_SIZE = 18.dp

/**
 * Renders [roots] flattened by [expandedIds] as a scrolling list of rows. Chevron tap and row
 * tap are separate targets per the spec's clickability rule — a row with children still opens
 * on body-tap (caller decides what "open" means for a container; toggling expand from the
 * chevron is independent so keyboard/pointer users have a small, precise target too).
 *
 * [icon] lets a caller fully override the leading glyph (required for [HyleTreeIconKind.CUSTOM]
 * rows; optional otherwise) — default renders a simple outline folder/file glyph.
 */
@Composable
fun HyleTree(
    roots: List<HyleTreeItem>,
    expandedIds: Set<String>,
    selectedId: String?,
    onToggleExpand: (String) -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    onLongPress: ((String) -> Unit)? = null,
    icon: @Composable (HyleTreeRow) -> Unit = { HyleTreeDefaultIcon(it.iconKind) },
    /** W2b: null keeps the shipped 44 dp rows; set to opt into the density table. */
    density: HyleDensity? = null,
    /** W2b: optional slot at the row's trailing edge (git status, size, ...). */
    trailing: (@Composable (HyleTreeRow) -> Unit)? = null,
    /** W2b: whole folder row toggles expansion (see [hyleTreeBodyAction]). */
    rowTogglesFolders: Boolean = false,
) {
    val rows = remember(roots, expandedIds) { flattenHyleTree(roots, expandedIds) }
    LazyColumn(modifier.fillMaxWidth()) {
        items(rows, key = { it.id }) { row ->
            HyleTreeRowView(
                row = row,
                selected = row.id == selectedId,
                onToggleExpand = { onToggleExpand(row.id) },
                onSelect = { onSelect(row.id) },
                onLongPress = onLongPress?.let { { it(row.id) } },
                icon = icon,
                rowHeight = hyleTreeRowHeight(density),
                trailing = trailing,
                rowTogglesFolders = rowTogglesFolders,
            )
        }
    }
}

@Composable
private fun HyleTreeRowView(
    row: HyleTreeRow,
    selected: Boolean,
    onToggleExpand: () -> Unit,
    onSelect: () -> Unit,
    onLongPress: (() -> Unit)?,
    icon: @Composable (HyleTreeRow) -> Unit,
    rowHeight: Dp,
    trailing: (@Composable (HyleTreeRow) -> Unit)?,
    rowTogglesFolders: Boolean,
) {
    val c = LocalHyleColors.current
    val bodyAction = hyleTreeBodyAction(row.hasChildren, rowTogglesFolders)
    val chevronTarget = hyleTreeChevronIsTarget(row.hasChildren, rowTogglesFolders)
    val onBody = if (bodyAction == HyleTreeBodyAction.TOGGLE) onToggleExpand else onSelect
    val haptics = rememberHyleHaptics()
    val bodyInteraction = remember { MutableInteractionSource() }
    val pressed by bodyInteraction.collectIsPressedAsState()
    // Full-width highlight: selected wins over pressed so the current selection never
    // disappears mid-press.
    val highlight = when {
        selected -> c.violetDim
        pressed -> c.inset
        else -> Color.Transparent
    }
    val chevronRotation by animateFloatAsState(targetValue = if (row.expanded) 90f else 0f, label = "hyleTreeChevron")

    Box(
        Modifier
            .fillMaxWidth()
            .height(rowHeight)
            .keyboardRing(bodyInteraction)
            .semantics(mergeDescendants = true) {
                contentDescription = hyleTreeSpokenLabel(row)
                if (row.hasChildren) stateDescription = if (row.expanded) "expanded" else "collapsed"
            }
            .background(highlight)
            .drawBehind { drawIndentGuides(depth = row.depth, indentUnit = INDENT_UNIT, color = c.outline) }
            .then(
                if (onLongPress != null) {
                    Modifier.combinedClickable(
                        interactionSource = bodyInteraction,
                        indication = null,
                        onClick = { haptics.tap(); onBody() },
                        onLongClick = { haptics.tap(); onLongPress() },
                    )
                } else {
                    Modifier.clickable(interactionSource = bodyInteraction, indication = null) {
                        haptics.tap()
                        onBody()
                    }
                },
            )
            .padding(start = INDENT_UNIT * row.depth, end = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            // Chevron: its own tap target, separate from the row body (the spec's binding
            // clickability rule — every interactive affordance also has an ordinary tappable
            // path, and here the chevron and the body are two DIFFERENT ordinary taps rather
            // than one gesture standing in for both).
            val chevronInteraction = remember { MutableInteractionSource() }
            Box(
                Modifier.keyboardRing(chevronInteraction).width(CHEVRON_SLOT).height(rowHeight).then(
                    if (chevronTarget) {
                        Modifier.clickable(
                            interactionSource = chevronInteraction,
                            indication = null,
                        ) { haptics.tap(); onToggleExpand() }
                    } else {
                        Modifier
                    },
                ),
                contentAlignment = Alignment.Center,
            ) {
                if (row.hasChildren) {
                    Text(
                        "›", // '›' — rotates 90° open, reading like '⌄'
                        color = c.textMid,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.rotate(chevronRotation),
                    )
                }
            }
            Box(Modifier.size(ICON_SIZE), contentAlignment = Alignment.Center) { icon(row) }
            Spacer(Modifier.width(8.dp))
            val labelColor = when {
                row.dimmed -> c.textDisabled
                selected -> c.textHigh
                else -> c.textMid
            }
            Text(
                row.labelAnnotated ?: AnnotatedString(row.label),
                color = labelColor,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                modifier = if (trailing != null) Modifier.weight(1f) else Modifier,
            )
            if (trailing != null) trailing(row)
        }
    }
}

/** One thin vertical hairline per ancestor depth, spanning the row's full height — see
 *  [flattenHyleTree]'s doc for why per-row full-height segments are enough to read as one
 *  continuous guide down an expanded subtree. */
private fun DrawScope.drawIndentGuides(depth: Int, indentUnit: Dp, color: Color) {
    if (depth <= 0) return
    val unit = indentUnit.toPx()
    for (level in 0 until depth) {
        val x = unit * level + unit / 2f
        drawLine(
            color = color,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1.dp.toPx(),
        )
    }
}

/** Default outline folder/file glyph — a plain drawn silhouette, no icon-pack dependency. */
@Composable
private fun HyleTreeDefaultIcon(kind: HyleTreeIconKind, modifier: Modifier = Modifier) {
    val c = LocalHyleColors.current
    when (kind) {
        HyleTreeIconKind.FOLDER -> Canvas(modifier.size(ICON_SIZE)) {
            val w = size.width
            val h = size.height
            val tabW = w * 0.45f
            val tabH = h * 0.2f
            val path = Path().apply {
                moveTo(0f, tabH)
                lineTo(tabW * 0.5f, tabH)
                lineTo(tabW, 0f)
                lineTo(w, 0f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path, color = c.textMid, style = Stroke(width = 1.4.dp.toPx()))
        }
        HyleTreeIconKind.FILE -> Canvas(modifier.size(ICON_SIZE)) {
            val w = size.width
            val h = size.height
            val fold = w * 0.3f
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(w - fold, 0f)
                lineTo(w, fold)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path, color = c.textMid, style = Stroke(width = 1.4.dp.toPx()))
        }
        HyleTreeIconKind.CUSTOM -> {
            // No default: a CUSTOM row is expected to arrive via HyleTree's `icon` slot.
        }
    }
}
