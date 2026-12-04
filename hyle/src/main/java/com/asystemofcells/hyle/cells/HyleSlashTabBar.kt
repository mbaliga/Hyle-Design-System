package com.asystemofcells.hyle.cells

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * A view-switcher, not a room-navigator — a lighter register than [HyleTabBar]'s filled seam-
 * grammar chips. [HyleTabBar] answers "which top-level room am I in" (Settings/Models/Dev/About)
 * and earns a filled selection register for that weight; this answers "which view of the same
 * thing am I looking at" (Chat vs Terminal on one conversation, a Summary vs Graph vs Map view of
 * one document) — text + glyph only, no fill, tabs threaded by a literal "/" the way this app's
 * seam grammar already reads everywhere else (nav-chip slants, field silhouettes). [leading] is a
 * fixed slot before the first tab for whatever this screen's "back out of this whole switcher"
 * affordance is — a caller passes its own (e.g. "‹ Chats"), never a generic overflow icon.
 *
 * Selection is colour only here (violet vs muted), which is legible precisely because there is no
 * per-tab fill to compete with it — the flat register earns simplicity, the filled one
 * ([HyleTabBar]) earns unambiguous "current room."
 */
@Composable
fun HyleSlashTabBar(
    tabs: List<HyleTabSpec>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {},
    /** W2b: when true the selected tab gets a [HyleMark.POINTER] before its label, so selection is
     *  not colour only. Default false keeps the shipped look; the plan wanted true (deviation noted). */
    showPointerOnSelected: Boolean = false,
    /** W2b: bar height (raised to 48 dp minimum). null = shipped content-sized bar. */
    height: Dp? = null,
    /** W2b: lean of the "/" seam. Default is the shipped [HyleSeam.SLOPE]; pass
     *  `HyleSlope.SHARED` to opt into 0.2 (owner question Q2). */
    seamSlope: Float = HyleSeam.SLOPE,
) {
    val c = LocalHyleColors.current
    val haptics = rememberHyleHaptics()
    val barHeight = slashBarHeight(height)
    Row(
        modifier = modifier.then(if (barHeight != null) Modifier.height(barHeight) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        leading()
        tabs.forEachIndexed { i, tab ->
            if (i > 0) SlashSeparator(seamSlope)
            val isSelected = i == selected
            val tint = if (isSelected) c.violet else c.textMid
            Column(
                modifier = Modifier
                    .then(if (barHeight != null) Modifier.fillMaxHeight() else Modifier)
                    .semantics(mergeDescendants = true) { role = Role.Tab; this.selected = isSelected }
                    .clickable { haptics.tap(); onSelect(i) }
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (barHeight != null) Arrangement.Center else Arrangement.Top,
            ) {
                Canvas(Modifier.size(18.dp)) { tab.glyph(this, tint) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showPointerOnSelected && isSelected) {
                        HyleMarkCanvas(HyleMark.POINTER, tint, null, size = HyleMarkSize.SMALL)
                        Spacer(Modifier.width(3.dp))
                    }
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * The literal "/" thread between tabs — the same slant every seam in this app leans.
 *
 * The endpoints used to be `0.8w → 0.2w` over an 8x22dp canvas, which is 4.8 of run
 * over 22 of rise = slope 0.218: a third hand-typed near-miss of [HyleSeam.SLOPE]
 * (0.271428), alongside Segments.kt's and Aeon.kt's two 0.25s. Derive the run from
 * the slope and centre it, so this thread stays parallel to the field silhouette and
 * to the tab-bar seams it sits beside no matter what the canvas is sized to.
 */
@Composable
private fun SlashSeparator(slope: Float) {
    val c = LocalHyleColors.current
    Canvas(Modifier.size(width = 8.dp, height = 22.dp)) {
        val run = slashSeamRun(size.height, slope)
        val cx = size.width / 2f
        drawLine(
            color = c.hairline,
            start = Offset(cx + run / 2f, 0f),
            end = Offset(cx - run / 2f, size.height),
            strokeWidth = size.width * 0.22f,
        )
    }
}
