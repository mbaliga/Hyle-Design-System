package com.asystemofcells.hyleprobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleSegmentedToggle
import com.asystemofcells.hyle.cells.HyleSlashTabBar
import com.asystemofcells.hyle.cells.HyleTabSpec
import com.asystemofcells.hyle.component.HyleContextMenuCard
import com.asystemofcells.hyle.component.HyleContextMenuItem
import com.asystemofcells.hyle.component.HyleDensity
import com.asystemofcells.hyle.component.HyleTree
import com.asystemofcells.hyle.component.HyleTreeIconKind
import com.asystemofcells.hyle.component.HyleTreeItem
import com.asystemofcells.hyle.theme.HyleSlope
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * Wave W2b probe: tree (density, trailing, annotated, dimmed, row-toggles-folders), context menu
 * (keycap, density), slash tab bar (pointer, height), segmented toggle (height, pointer,
 * container). Proves "composes and states switch" only. NEEDS-DEVICE-VALIDATION: render, tap
 * targets, long-press, hardware-keyboard keycaps, TalkBack phrasing.
 */
@Composable
fun LayoutBProbe() {
    val c = LocalHyleColors.current
    var pointer by remember { mutableStateOf(false) }
    var density by remember { mutableStateOf<HyleDensity?>(null) }
    var keycaps by remember { mutableStateOf(true) }
    var rowToggles by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(setOf("src")) }
    var selected by remember { mutableStateOf<String?>("Station.kt") }
    var tab by remember { mutableStateOf(0) }
    var seg1 by remember { mutableStateOf(1) }
    var seg2 by remember { mutableStateOf(0) }
    var seg3 by remember { mutableStateOf(2) }

    val filter = buildAnnotatedString {
        withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) { append("Stat") }
        append("ion.kt")
    }
    val roots = listOf(
        HyleTreeItem("src", "src", HyleTreeIconKind.FOLDER, hasChildren = true, children = listOf(
            HyleTreeItem("Station.kt", "Station.kt", labelAnnotated = filter, spokenState = "added, staged"),
            HyleTreeItem("build.log", "build.log", dimmed = true, spokenState = "ignored"),
        )),
        HyleTreeItem("README.md", "README.md"),
    )
    val tabs = listOf(
        HyleTabSpec("Chat") { _ -> }, HyleTabSpec("Terminal") { _ -> }, HyleTabSpec("Files") { _ -> },
    )

    Column(
        Modifier.fillMaxSize().background(c.ink).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("Layout B (W2b)", color = c.textHigh, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Toggles: density ${density ?: "default (shipped)"}, pointer glyphs $pointer, keycaps $keycaps, row toggles folders $rowToggles",
            color = c.textMid, fontSize = 12.sp,
        )
        HyleSegmentedToggle(
            listOf("default", "TOUCH", "POINTER"),
            selected = when (density) { null -> 0; HyleDensity.TOUCH -> 1; else -> 2 },
            onSelect = { density = listOf(null, HyleDensity.TOUCH, HyleDensity.POINTER)[it] },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HyleSegmentedToggle(listOf("pointer off", "pointer on"), if (pointer) 1 else 0, { pointer = it == 1 })
            HyleSegmentedToggle(listOf("keycaps off", "on"), if (keycaps) 1 else 0, { keycaps = it == 1 })
        }
        HyleSegmentedToggle(listOf("chevron target", "row toggles"), if (rowToggles) 1 else 0, { rowToggles = it == 1 })

        Text("HyleTree", color = c.textDisabled, fontSize = 11.sp)
        HyleTree(
            roots = roots, expandedIds = expanded, selectedId = selected,
            onToggleExpand = { id -> expanded = if (id in expanded) expanded - id else expanded + id },
            onSelect = { selected = it },
            density = density,
            rowTogglesFolders = rowToggles,
            trailing = { row -> if (row.id == "Station.kt") Text("A  ADDED", color = c.textMid, fontSize = 11.sp) },
            modifier = Modifier.height(200.dp),
        )

        Text("HyleContextMenu (card)", color = c.textDisabled, fontSize = 11.sp)
        HyleContextMenuCard(
            items = listOf(
                HyleContextMenuItem("copy", "Copy", trailingKeycap = "Ctrl+C"),
                HyleContextMenuItem("rename", "Rename", trailingKeycap = "F2"),
                HyleContextMenuItem("delete", "Delete", destructive = true, trailingKeycap = "Del"),
            ),
            onItemClick = {}, showKeycaps = keycaps, density = density,
        )

        Text("HyleSlashTabBar: shipped, then opt-in pointer + 56 dp + 0.2 slope", color = c.textDisabled, fontSize = 11.sp)
        HyleSlashTabBar(tabs, tab, { tab = it })
        HyleSlashTabBar(
            tabs, tab, { tab = it },
            showPointerOnSelected = pointer, height = 56.dp, seamSlope = HyleSlope.SHARED,
            modifier = Modifier.fillMaxWidth(),
        )

        Text("HyleSegmentedToggle: shipped / 48 dp + pointer / no container", color = c.textDisabled, fontSize = 11.sp)
        HyleSegmentedToggle(listOf("All", "Text", "Image"), seg1, { seg1 = it })
        HyleSegmentedToggle(listOf("All", "Text", "Image"), seg2, { seg2 = it }, height = 48.dp, pointerOnSelected = pointer)
        HyleSegmentedToggle(listOf("All", "Text", "Image"), seg3, { seg3 = it }, container = false, pointerOnSelected = pointer)
    }
}
