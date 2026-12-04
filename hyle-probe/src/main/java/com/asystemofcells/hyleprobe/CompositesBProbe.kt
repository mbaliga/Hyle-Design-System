package com.asystemofcells.hyleprobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleButton
import com.asystemofcells.hyle.component.HyleCodeTextSize
import com.asystemofcells.hyle.component.HyleDensity
import com.asystemofcells.hyle.component.HyleLadderStepper
import com.asystemofcells.hyle.component.HyleMatchText
import com.asystemofcells.hyle.component.HylePaneFrame
import com.asystemofcells.hyle.component.HyleSplitOrientation
import com.asystemofcells.hyle.component.HyleSplitPane
import com.asystemofcells.hyle.component.HyleStepper
import com.asystemofcells.hyle.component.HyleWrapGutter
import com.asystemofcells.hyle.component.canAddPane
import com.asystemofcells.hyle.component.equalise
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * Wave W3b probe: split pane (drag, equalise, arrow keys, 2..4 panes, both orientations, focus),
 * match text, wrap gutter, stepper (range and ladder, touch and pointer). Proves "composes and
 * states switch" only. NEEDS-DEVICE-VALIDATION: drag feel, hover cursor, double-click, hardware
 * keys, F6, glow, TalkBack phrasing, gutter alignment at font scales.
 */
@Composable
fun CompositesBProbe() {
    val c = LocalHyleColors.current
    var ratios by remember { mutableStateOf(equalise(2)) }
    var stacked by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf<Int?>(0) }
    var pointer by remember { mutableStateOf(false) }
    val density = if (pointer) HyleDensity.POINTER else HyleDensity.TOUCH
    var steps by remember { mutableStateOf(12) }
    var tokens by remember { mutableStateOf(300_000) }
    var size by remember { mutableStateOf(HyleCodeTextSize.DEFAULT) }
    val counts = listOf(1, 3, 1, 2, 1)

    Column(
        Modifier.fillMaxSize().background(c.ink).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Composites B", color = c.textHigh, fontSize = 20.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HyleButton("Panes: ${ratios.size}", { ratios = if (canAddPane(ratios.size)) equalise(ratios.size + 1) else equalise(1) }, secondary = true)
            HyleButton(if (stacked) "Stacked" else "Side by side", { stacked = !stacked }, secondary = true)
            HyleButton(if (pointer) "Pointer" else "Touch", { pointer = !pointer }, secondary = true)
        }
        Text("Drag a divider; double-click or Enter equalises; arrows move (Shift bigger); F6 cycles focus.", color = c.textMid, fontSize = 12.sp)
        Box(Modifier.fillMaxWidth().height(280.dp)) {
            HyleSplitPane(
                ratios = ratios, onRatiosChange = { ratios = it },
                orientation = if (stacked) HyleSplitOrientation.STACKED else HyleSplitOrientation.SIDE_BY_SIDE,
                minSize = 72.dp, focused = focused, onFocusedChange = { focused = it },
            ) { i ->
                HylePaneFrame(
                    title = "Pane ${i + 1}", focused = focused == i, density = density,
                    actions = { HyleButton("X", { }, secondary = true) },
                ) { Text("${(ratios[i] * 100).toInt()} %", color = c.textMid, modifier = Modifier.padding(12.dp)) }
            }
        }

        Text("Match text", color = c.textHigh, fontSize = 14.sp)
        HyleMatchText("TideTable.kt", listOf(0, 4, 5))
        HyleMatchText("src/tide/Station.kt", listOf(0, 1, 2, 9, 10, 11, 12))
        HyleMatchText("no match", emptyList())

        Text("Wrap gutter (rows 2 and 3 continue line 2; row 6 continues line 4)", color = c.textHigh, fontSize = 14.sp)
        Row(Modifier.background(c.inset)) {
            HyleWrapGutter(counts)
            Column {
                counts.forEachIndexed { i, n -> repeat(n) { k -> Text("line ${i + 1} row ${k + 1}", color = c.textHigh, fontSize = 12.sp, lineHeight = 18.sp) } }
            }
        }

        Text("Stepper", color = c.textHigh, fontSize = 14.sp)
        HyleStepper(steps, { steps = it }, min = 1, max = 30, label = "steps limit", unit = "steps", density = density)
        HyleStepper(tokens, { tokens = it }, min = 50_000, max = 1_000_000, step = 50_000, label = "tokens limit", unit = "tokens", density = density)
        HyleLadderStepper(size, HyleCodeTextSize.LADDER, { size = it }, label = "text size", unit = "sp", density = density)
        HyleStepper(5, { }, min = 5, max = 5, label = "fixed value", density = density)
    }
}
