package com.asystemofcells.hyle.cells

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * The bottom bar for an app laid out in tabs: up to five places, each an equal share of the width, so
 * the last one can never fall off a narrow screen. The current place is heavier and violet; the rest
 * are quiet. [HyleBottomTabBar] stays the file-tab strip of a room; this is the way between rooms.
 */
@Composable
fun HyleRoomBar(tabs: List<HyleTabSpec>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalHyleColors.current
    val haptics = rememberHyleHaptics()
    Row(modifier.fillMaxWidth().background(c.ink).height(64.dp)) {
        tabs.forEachIndexed { i, tab ->
            val on = i == selected
            val tint = if (on) c.violet else c.textMid
            Column(
                Modifier.weight(1f).fillMaxHeight()
                    .semantics { this.selected = on; contentDescription = tab.label }
                    .clickable(role = Role.Tab) { haptics.tap(); onSelect(i) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            ) {
                Canvas(Modifier.size(22.dp)) { tab.glyph(this, tint) }
                Text(
                    tab.label, style = MaterialTheme.typography.labelMedium, color = tint,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
