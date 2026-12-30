package com.asystemofcells.hyle.cells

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * A room's sections as words set apart by space: no cells, no icons, no divider. The chosen word is
 * violet, heavier and underlined, so it reads without colour. Scrolls sideways when the words don't
 * fit (large text, many sections) instead of shrinking them.
 */
@Composable
fun HyleWordTabs(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    edge: Dp = 24.dp,
) {
    val c = LocalHyleColors.current
    val haptics = rememberHyleHaptics()
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = edge - 12.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { i, label ->
            val on = i == selected
            val interaction = remember { MutableInteractionSource() }
            val focused by interaction.collectIsFocusedAsState()
            val ring = keyboardFocusRing(focused, c.violet)
            Box(
                Modifier
                    .semantics { this.selected = on }
                    .heightIn(min = 48.dp)
                    .clickable(
                        role = Role.Tab,
                        interactionSource = interaction,
                        indication = null,
                        onClick = { haptics.tap(); onSelect(i) },
                    )
                    .drawBehind {
                        ring?.let { drawRoundRect(it, Offset(4.dp.toPx(), 6.dp.toPx()), Size(size.width - 8.dp.toPx(), size.height - 12.dp.toPx()), CornerRadius(8.dp.toPx()), Stroke(2.dp.toPx())) }
                    }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (on) c.violet else c.textMid,
                    maxLines = 1,
                    modifier = Modifier.drawBehind {
                        if (on) {
                            val y = size.height + 6.dp.toPx()
                            drawLine(c.violet, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                        }
                    },
                )
            }
        }
    }
}
