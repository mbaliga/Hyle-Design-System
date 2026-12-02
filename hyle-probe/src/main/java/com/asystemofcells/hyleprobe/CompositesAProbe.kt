package com.asystemofcells.hyleprobe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleButton
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.component.HyleInlineNameRow
import com.asystemofcells.hyle.component.HyleNameError
import com.asystemofcells.hyle.component.HyleStripOrientation
import com.asystemofcells.hyle.component.HyleSide
import com.asystemofcells.hyle.component.HyleSwipeActionRow
import com.asystemofcells.hyle.component.HyleSwipeAction
import com.asystemofcells.hyle.component.HyleSwipeCommit
import com.asystemofcells.hyle.component.HyleTabCell
import com.asystemofcells.hyle.component.HyleTabOverflow
import com.asystemofcells.hyle.component.HyleTabStrip

/**
 * Wave W3a probe: HyleTabStrip (3 tabs, 8 tabs, vertical rail; use system font scale 1.5/2.0 to see
 * the one-tab rule), HyleSwipeActionRow (reveal-only files row, threshold-40% stage row; the system
 * gesture strip is the outer 24 dp or inset), HyleInlineNameRow (name "taken.kt" errors).
 * Slant clipping, windowing, swipe vs back-gesture vs scroll, IME Done and TalkBack are
 * NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun CompositesAProbe() {
    val ink = com.asystemofcells.hyle.theme.LocalHyleColors.current.textHigh
    var active by remember { mutableStateOf(0) }
    var many by remember { mutableStateOf(4) }
    var log by remember { mutableStateOf("nothing yet") }
    var showName by remember { mutableStateOf(true) }
    val three = listOf("main.kt", "Tide.kt", "notes.md")
    val eight = (1..8).map { "session $it" }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Composites A", color = ink, fontSize = 18.sp)
        Text("last: $log", color = ink, fontSize = 12.sp)

        Text("TAB STRIP, 3 tabs", color = ink, fontSize = 12.sp)
        HyleTabStrip(three, active.coerceAtMost(2), { it }, onSelect = { active = it }, overflow = HyleTabOverflow(noun = "files", onOpen = { log = "all files" }),
            spoken = { "$it" }) { t, sel -> HyleTabCell(sel, 2) { Text(t, color = ink, fontSize = 12.sp, maxLines = 1); Text(if (sel) "ACTIVE" else "OPEN", color = ink, fontSize = 11.sp) } }

        Text("TAB STRIP, 8 tabs, MORE with a flag", color = ink, fontSize = 12.sp)
        HyleTabStrip(eight, many, { it }, onSelect = { many = it },
            overflow = HyleTabOverflow(noun = "sessions", flags = setOf("bell"), flagMarks = listOf(HyleMark.RING), onOpen = { log = "all sessions" })) { t, sel ->
            HyleTabCell(sel, 2) { Text(t, color = ink, fontSize = 12.sp, maxLines = 1); Text(if (sel) "ACTIVE" else "IDLE", color = ink, fontSize = 11.sp) }
        }
        HyleButton("Next session", onClick = { many = (many + 1) % 8 })

        Text("RAIL (vertical, 230 dp tall)", color = ink, fontSize = 12.sp)
        HyleTabStrip(eight, many, { it }, onSelect = { many = it }, orientation = HyleStripOrientation.VERTICAL, modifier = Modifier.height(230.dp),
            overflow = HyleTabOverflow(noun = "sessions", onOpen = { log = "rail more" })) { t, sel ->
            HyleTabCell(sel, 4) { Text(t, color = ink, fontSize = 12.sp); Text("RUNNING", color = ink, fontSize = 11.sp); Text("ON DEVICE", color = ink, fontSize = 11.sp); Text("-", color = ink, fontSize = 11.sp) }
        }

        Text("SWIPE: files row (reveal only, swipe left)", color = ink, fontSize = 12.sp)
        HyleSwipeActionRow(
            endActions = listOf(HyleSwipeAction("Rename", HyleMark.MODIFIED_TILDE), HyleSwipeAction("Trash", HyleMark.DELETED_MINUS, destructive = true)),
            onAction = { s, i -> log = "files $s #$i" }, rowLabel = "Station.kt",
        ) { Text("Station.kt", color = ink, fontSize = 14.sp, modifier = Modifier.padding(16.dp)) }

        Text("SWIPE: git row (right = stage at 40%, left = reveal Discard)", color = ink, fontSize = 12.sp)
        HyleSwipeActionRow(
            startActions = listOf(HyleSwipeAction("Stage", HyleMark.ADDED_PLUS)), startCommit = HyleSwipeCommit.OnThreshold(0.40f),
            endActions = listOf(HyleSwipeAction("Discard", HyleMark.DELETED_MINUS, destructive = true)),
            onAction = { s, i -> log = "git $s #$i" }, rowLabel = "Tide.kt",
        ) { Text("Tide.kt", color = ink, fontSize = 14.sp, modifier = Modifier.padding(16.dp)) }

        Text("INLINE NAME ROW (try taken.kt, a/b)", color = ink, fontSize = 12.sp)
        if (showName) HyleInlineNameRow("", "src/tide", validate = { if (it == "taken.kt") HyleNameError("NAME EXISTS") else if ('/' in it) HyleNameError("ILLEGAL PATH") else null },
            onCommit = { log = "create $it"; showName = false }, onCancel = { log = "cancelled"; showName = false })
        else HyleButton("Show again", onClick = { showName = true })
    }
}
