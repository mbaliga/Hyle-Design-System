package com.asystemofcells.hyle.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.cells.HyleMarkSize
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * One tab of a [HyleTabStrip]: the slanted shell only. Selected = violet-dim fill, violet border
 * AND a [HyleMark.POINTER] glyph, so selection is never colour alone. The four-row terminal and
 * two-row files contents are core's, passed as [content]. Min height from [tabCellMinHeightDp].
 */
@Composable
fun HyleTabCell(
    selected: Boolean,
    rows: Int,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalHyleColors.current
    val shape = HyleSlantedSlab()
    Row(
        modifier
            .heightIn(min = tabCellMinHeightDp(rows).dp)
            .clip(shape)
            .background(if (selected) c.violetDim else c.raised, shape)
            .border(1.dp, if (selected) c.violet else c.hairline, shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            HyleMarkCanvas(HyleMark.POINTER, c.violet, null, size = HyleMarkSize.SMALL)
            Spacer(Modifier.width(4.dp))
        }
        Column(Modifier.weight(1f), content = content)
    }
}

/**
 * MORE / "All open files" button: 48 dp tall, hidden count (word-free number plus a chevron glyph
 * on the side that holds hidden tabs) and one mark per flag the hidden tabs carry. Spoken text
 * from [tabOverflowSpoken]. The chevron is drawn as text so it needs no icon font.
 */
@Composable
fun HyleTabOverflowButton(
    count: Int,
    side: HyleSide,
    flags: List<HyleMark>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    spoken: String = tabOverflowSpoken(count, "tabs", emptySet()),
) {
    val c = LocalHyleColors.current
    Row(
        modifier
            .heightIn(min = HyleTabMetrics.OVERFLOW_BUTTON_DP.dp)
            .width(HyleTabMetrics.OVERFLOW_BUTTON_DP.dp)
            .clip(HyleSlantedSlab())
            .border(1.dp, c.hairline, HyleSlantedSlab())
            .semantics(mergeDescendants = true) { role = Role.Button; contentDescription = spoken }
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (side == HyleSide.START) Text("‹", color = c.violet, style = MaterialTheme.typography.labelSmall)
        Text(tabOverflowCountText(count), color = c.textHigh, style = MaterialTheme.typography.labelSmall)
        flags.take(2).forEach { HyleMarkCanvas(it, c.textMid, null, size = HyleMarkSize.SMALL) }
        if (side == HyleSide.END) Text("›", color = c.violet, style = MaterialTheme.typography.labelSmall)
    }
}

/**
 * Domain-free tab strip. Shows a sliding window of whole tabs that follows [activeIndex] (never a
 * cut tab), an overflow button when some are hidden, and an optional [trailing] control. At
 * font scale >= 1.5 only one tab shows. VERTICAL is the rail: the window is [rowsThatFit] the
 * available height. Tabs are `Role.Tab` in a `selectableGroup`; [spoken] gives each its TalkBack
 * label (core knows the session/file words). Never modifies `HyleBottomTabBar`.
 */
@Composable
fun <T> HyleTabStrip(
    items: List<T>,
    activeIndex: Int,
    key: (T) -> Any,
    onSelect: (Int) -> Unit,
    overflow: HyleTabOverflow,
    modifier: Modifier = Modifier,
    maxVisible: Int = HyleTabMetrics.DEFAULT_MAX_VISIBLE,
    onLongPress: ((Int) -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    orientation: HyleStripOrientation = HyleStripOrientation.HORIZONTAL,
    density: HyleDensity = LocalHyleDensity.current,
    spoken: ((T) -> String)? = null,
    tab: @Composable (T, Boolean) -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    var previousFirst by remember { mutableIntStateOf(0) }

    @Composable
    fun Strip(visibleMax: Int) {
        val window = planTabWindow(items.size, activeIndex, visibleMax, previousFirst)
        previousFirst = window.first
        val side = overflowSide(window)
        val hidden = window.hiddenBefore + window.hiddenAfter
        val vertical = orientation == HyleStripOrientation.VERTICAL
        val body: @Composable (Modifier) -> Unit = { fill ->
            for (i in window.first..window.last) {
                val item = items[i]
                key(key(item)) {
                    val sel = i == activeIndex
                    val tabMod = Modifier
                        .then(fill)
                        .semantics(mergeDescendants = true) {
                            role = Role.Tab
                            selected = sel
                            spoken?.let { contentDescription = it(item) }
                        }
                        .combinedClickable(
                            onClick = { onSelect(i) },
                            onLongClick = onLongPress?.let { f -> { f(i) } },
                        )
                    androidx.compose.foundation.layout.Box(tabMod) { tab(item, sel) }
                }
            }
            if (side != null) {
                HyleTabOverflowButton(
                    count = hidden, side = side, flags = overflow.flagMarks, onClick = overflow.onOpen,
                    spoken = tabOverflowSpoken(hidden, overflow.noun, overflow.flags),
                )
            }
            trailing?.invoke()
        }
        if (vertical) Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) { body(Modifier.fillMaxWidth()) }
        else Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) { body(Modifier.weight(1f, fill = true)) }
    }

    if (orientation == HyleStripOrientation.VERTICAL) {
        BoxWithConstraints(modifier) {
            val pinned = (if (items.size > 0) HyleTabMetrics.OVERFLOW_BUTTON_DP else 0) +
                (if (trailing != null) HyleTabMetrics.MIN_TOUCH_DP else 0)
            val fit = rowsThatFit(maxHeight.value, HyleTabMetrics.RAIL_ITEM_DP.toFloat(), pinned.toFloat())
            Strip(effectiveMaxVisible(minOf(maxVisible, fit.coerceAtLeast(1)), fontScale))
        }
    } else {
        androidx.compose.foundation.layout.Box(modifier) { Strip(effectiveMaxVisible(maxVisible, fontScale)) }
    }
}
