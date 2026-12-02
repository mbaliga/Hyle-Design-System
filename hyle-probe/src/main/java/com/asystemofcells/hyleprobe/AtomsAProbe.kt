package com.asystemofcells.hyleprobe

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleFileChangeMark
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMeterMode
import com.asystemofcells.hyle.cells.HyleProvenanceMark
import com.asystemofcells.hyle.cells.HyleProvenanceSource
import com.asystemofcells.hyle.cells.HyleSegmentedMeter
import com.asystemofcells.hyle.cells.HyleStatusLabel
import com.asystemofcells.hyle.cells.HyleStatusSpec
import com.asystemofcells.hyle.cells.HyleStatuses
import com.asystemofcells.hyle.cells.HyleMeterLogic
import com.asystemofcells.hyle.cells.LocalHyleReducedMotion
import com.asystemofcells.hyle.component.HyleCheckState
import com.asystemofcells.hyle.component.HyleCheckbox
import com.asystemofcells.hyle.component.HyleCheckboxLogic
import com.asystemofcells.hyle.component.HyleKey
import com.asystemofcells.hyle.component.HyleKeyModifierState
import com.asystemofcells.hyle.component.HyleModifierMachine
import com.asystemofcells.hyle.component.HyleOptionOrientation
import com.asystemofcells.hyle.component.HyleOptionToggle
import com.asystemofcells.hyle.component.HyleToggle
import com.asystemofcells.hyle.component.HyleToggleWords
import com.asystemofcells.hyle.theme.LSurface1
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.theme.darkHyleRoles
import com.asystemofcells.hyle.theme.lightHyleRoles

/**
 * Wave W1a probe: status labels, file-change marks, provenance marks, checkbox, toggle words,
 * option toggles, segmented meter, soft keys. Proves "composes and states switch"; says nothing
 * about feel. NEEDS-DEVICE-VALIDATION: glow/pulse, key repeat and haptics, TalkBack phrasing, light theme.
 * Each group prints the exact spoken text so it can be compared with TalkBack.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun AtomsAProbe() {
    var light by remember { mutableStateOf(false) }
    var reduced by remember { mutableStateOf(false) }
    val roles = if (light) lightHyleRoles() else darkHyleRoles()
    val bg = if (light) LSurface1 else Color(0xFF16161A)
    val ink = if (light) Color(0xFF1A1C1F) else Color(0xFFECE8E4)

    CompositionLocalProvider(LocalHyleRoles provides roles, LocalHyleReducedMotion provides reduced) {
        Column(
            Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Atoms A (W1a)", color = ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text("NEEDS-DEVICE-VALIDATION: pulse, key repeat, haptics, TalkBack, light theme.", color = ink, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("THEME: " + if (light) "LIGHT (PROPOSED)" else "DARK", ink) { light = !light }
                Chip("MOTION: " + if (reduced) "REDUCED" else "NORMAL", ink) { reduced = !reduced }
            }

            Section("Status labels (nine shared words)", ink)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HyleStatuses.all.forEach { HyleStatusLabel(it) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                HyleStatusLabel(HyleStatuses.FAILED, detail = "EXIT 2")
                HyleStatusLabel(HyleStatuses.DONE, compact = true)
                HyleStatusLabel(HyleStatusSpec(HyleMark.STOPPED_ARROW, "STOPPED", shortWord = "STOP", role = com.asystemofcells.hyle.cells.HyleStatusRole.NEUTRAL), compact = true)
            }
            Spoken("failed, exit 2 / done / stopped", ink)

            Section("File-change marks: bare = working tree, plate = staged", ink)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(HyleMark.MODIFIED_TILDE, HyleMark.ADDED_PLUS, HyleMark.DELETED_MINUS, HyleMark.CONFLICT_BOLT).forEach {
                    HyleFileChangeMark(it, staged = false)
                    HyleFileChangeMark(it, staged = true)
                }
            }
            Spoken("modified / modified, staged / added / added, staged ...", ink)

            Section("Provenance marks", ink)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HyleProvenanceMark(HyleProvenanceSource.ON_DEVICE, watched = false)
                HyleProvenanceMark(HyleProvenanceSource.CLOUD, watched = true, pulse = true)
                HyleProvenanceMark(HyleProvenanceSource.NETWORK, detail = "SSH", watched = true, pulse = true)
                HyleProvenanceMark(HyleProvenanceSource.NETWORK, detail = "SSH", watched = false)
                HyleProvenanceMark(HyleProvenanceSource.NETWORK, detail = "SSH", watched = true, compact = true)
            }
            Spoken("On-device / Cloud, watched / Network, SSH, watched", ink)

            Section("Checkbox", ink)
            var cs by remember { mutableStateOf(HyleCheckState.UNCHECKED) }
            Column {
                HyleCheckbox(cs, { cs = HyleCheckboxLogic.next(cs) }, label = "Include this file (live)")
                HyleCheckbox(HyleCheckState.CHECKED, {}, label = "Checked")
                HyleCheckbox(HyleCheckState.MIXED, {}, label = "Mixed", checkedCount = 2, total = 3)
                HyleCheckbox(HyleCheckState.UNCHECKED, {}, label = "Disabled", enabled = false, disabledReason = "NO UPSTREAM")
                HyleCheckbox(HyleCheckState.CHECKED, {}, enabled = false)
            }
            Spoken("partly checked, 2 of 3", ink)

            Section("Toggle words", ink)
            var t1 by remember { mutableStateOf(true) }
            var t2 by remember { mutableStateOf(false) }
            var t3 by remember { mutableStateOf(true) }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                HyleToggle(t1, { t1 = it }, words = HyleToggleWords.ON_OFF)
                HyleToggle(t2, { t2 = it }, words = HyleToggleWords.ALLOWED_ASK)
                HyleToggle(t3, { t3 = it }, words = HyleToggleWords.STAGE_LEAVE)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                HyleToggle(true, null, words = HyleToggleWords.APPLIED_SKIPPED, enabled = false)
                HyleToggle(true, {}, enabled = true) // classic: no word (unchanged)
            }

            Section("Option toggles", ink)
            var o1 by remember { mutableStateOf(true) }
            var o2 by remember { mutableStateOf(false) }
            var o3 by remember { mutableStateOf(false) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HyleOptionToggle("Aa", "CASE", o1, { o1 = it }, description = "Match case")
                HyleOptionToggle("ab", "WORD", o2, { o2 = it }, description = "Whole word")
                HyleOptionToggle(".*", "REGEX", o3, { o3 = it }, orientation = HyleOptionOrientation.INLINE, description = "Regex")
            }
            Spoken("Match case: ${if (o1) "on" else "off"}", ink)

            Section("Segmented meter", ink)
            var done by remember { mutableStateOf(3) }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HyleSegmentedMeter(done, 7, HyleMeterLogic.meterTwin(done, 7, "regions resolved"))
                HyleSegmentedMeter(17, 40, HyleMeterLogic.meterTwin(17, 40, "files"))
                HyleSegmentedMeter(0, 0, "", mode = HyleMeterMode.UNKNOWN)
                Chip("done + 1 (of 7)", ink) { done = (done + 1) % 8 }
            }

            Section("Soft keys", ink)
            var ctrl by remember { mutableStateOf(HyleKeyModifierState.OFF) }
            var presses by remember { mutableStateOf(0) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HyleKey(
                    "Ctrl", null,
                    onPress = { ctrl = HyleModifierMachine.onTap(ctrl) },
                    onDoubleTap = { ctrl = HyleModifierMachine.onDoubleTap(ctrl) },
                    modifierState = ctrl, wide = true,
                )
                HyleKey("Esc", null, onPress = { presses++; ctrl = HyleModifierMachine.afterKey(ctrl) })
                HyleKey("Tab", null, onPress = { presses++; ctrl = HyleModifierMachine.afterKey(ctrl) })
                HyleKey(null, HyleMark.POINTER, onPress = { presses++ }, tooltip = "Right arrow", repeatOnHold = true)
                HyleKey("Save", null, onPress = { presses++ }, wide = true, enabled = false)
            }
            Text("keys pressed: $presses (arrow repeats on hold; Ctrl: tap = NEXT, double-tap = LOCK)", color = ink, fontSize = 12.sp)
        }
    }
}

@Composable
private fun Section(text: String, ink: Color) =
    Text(text, color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

@Composable
private fun Spoken(text: String, ink: Color) =
    Text("spoken: $text", color = ink.copy(alpha = 0.7f), fontSize = 11.sp)

@Composable
private fun Chip(text: String, ink: Color, onClick: () -> Unit) {
    Text(
        text, color = ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 14.dp),
    )
}
