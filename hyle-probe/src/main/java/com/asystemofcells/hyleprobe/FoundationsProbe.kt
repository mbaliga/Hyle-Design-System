package com.asystemofcells.hyleprobe

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleGlowKind
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.cells.HyleMarkSize
import com.asystemofcells.hyle.cells.LocalHyleReducedMotion
import com.asystemofcells.hyle.cells.hyleGlow
import com.asystemofcells.hyle.cells.hyleStatusPulse
import com.asystemofcells.hyle.component.HyleDensity
import com.asystemofcells.hyle.component.HyleRowKind
import com.asystemofcells.hyle.component.hyleRowHeight
import com.asystemofcells.hyle.theme.HyleRoles
import com.asystemofcells.hyle.theme.HyleSlope
import com.asystemofcells.hyle.theme.LSurface1
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.theme.contrastRatio
import com.asystemofcells.hyle.theme.darkHyleRoles
import com.asystemofcells.hyle.theme.lightHyleRoles

/**
 * Wave W0 foundations probe: marks (10/14/20 dp, with a greyscale switch so distinctness can be
 * judged without hue), glow, status pulse, role swatches with computed contrast, slope, density.
 * Proves "composes and states switch"; says nothing about feel. Judge glow, pulse and mark
 * legibility on the phone. The spoken-label line prints the exact text TalkBack would read.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun FoundationsProbe() {
    var light by remember { mutableStateOf(false) }
    var grey by remember { mutableStateOf(false) }
    var reduced by remember { mutableStateOf(false) }
    val roles = if (light) lightHyleRoles() else darkHyleRoles()
    val bg = if (light) LSurface1 else Color(0xFF16161A)
    val ink = if (light) Color(0xFF1A1C1F) else Color(0xFFECE8E4)

    CompositionLocalProvider(LocalHyleRoles provides roles, LocalHyleReducedMotion provides reduced) {
        Column(Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Foundations (W0)", color = ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text("NEEDS-DEVICE-VALIDATION: glow, pulse, mark legibility, light theme are owner-judged.",
                color = ink, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProbeToggle("THEME: " + if (light) "LIGHT (PROPOSED)" else "DARK", ink) { light = !light }
                ProbeToggle("GREYSCALE: " + if (grey) "ON" else "OFF", ink) { grey = !grey }
                ProbeToggle("MOTION: " + if (reduced) "REDUCED" else "NORMAL", ink) { reduced = !reduced }
            }

            Text("Marks at 10 / 14 / 20 dp", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Box {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HyleMark.values().forEach { m ->
                        Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(HyleMarkSize.SMALL, HyleMarkSize.MEDIUM, HyleMarkSize.LARGE).forEach { s ->
                                    HyleMarkCanvas(m, if (grey) ink else markTint(m, roles), contentDescription = null, size = s)
                                }
                            }
                            Text(m.name, color = ink, fontSize = 10.sp)
                        }
                    }
                }
            }
            Text("Greyscale ON draws every mark in ink: judge the silhouettes without hue.", color = ink, fontSize = 11.sp)

            Text("Glow (still) and status pulse", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp), modifier = Modifier.padding(12.dp)) {
                HyleGlowKind.values().forEach { k ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.hyleGlow(k, 10.dp).size(40.dp).background(roles.surface3))
                        Text(k.name, color = ink, fontSize = 11.sp)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.hyleStatusPulse()) {
                        HyleMarkCanvas(HyleMark.RUNNING_TRIANGLE, markTint(HyleMark.RUNNING_TRIANGLE, roles), "Running", size = HyleMarkSize.LARGE)
                    }
                    Text("RUNNING " + if (reduced) "(static)" else "(pulse)", color = ink, fontSize = 11.sp)
                    Text("spoken: running", color = ink, fontSize = 10.sp)
                }
            }

            Text("Role contrast (WCAG ratio, computed)", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            val swatches = listOf(
                Triple("dangerText", roles.dangerText, 4.5f), Triple("warningText", roles.warningText, 4.5f),
                Triple("successText", roles.successText, 4.5f), Triple("nativeText", roles.nativeText, 4.5f),
                Triple("cloudText", roles.cloudText, 4.5f), Triple("inkMid", roles.inkMid, 4.5f),
                Triple("controlEdge", roles.controlEdge, 3f),
            )
            swatches.forEach { (name, c, min) ->
                val r = contrastRatio(c.compositeOver(roles.surface3), roles.surface3)
                val pass = r >= min
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(20.dp).background(c))
                    Text("$name  %.2f:1 on surface3 (need %.1f)  ".format(r, min) + if (pass) "PASS" else "FAIL",
                        color = ink, fontSize = 12.sp, modifier = Modifier.weight(1f, fill = false))
                    HyleMarkCanvas(if (pass) HyleMark.DONE_TICK else HyleMark.FAILED_CROSS, ink, null)
                }
            }
            if (light) Text("Light values are PROPOSALS. cloudText on surface3 is a known gap.", color = ink, fontSize = 12.sp)

            Text("Slope", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("HyleSlope.SHARED = ${HyleSlope.SHARED}; shipped seam slope unchanged (Q2).", color = ink, fontSize = 12.sp)

            Text("Row heights (touch / pointer)", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            HyleRowKind.values().forEach { k ->
                Text("$k  ${hyleRowHeight(k, HyleDensity.TOUCH).value.toInt()} / ${hyleRowHeight(k, HyleDensity.POINTER).value.toInt()} dp",
                    color = ink, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ProbeToggle(label: String, ink: Color, onClick: () -> Unit) {
    Box(
        Modifier.padding(0.dp).background(Color(0x22888888)).then(
            Modifier.clickable(onClick = onClick)).padding(horizontal = 10.dp, vertical = 14.dp),
    ) { Text(label, color = ink, fontSize = 11.sp) }
}

private fun markTint(m: HyleMark, r: HyleRoles): Color = when (m) {
    HyleMark.FAILED_CROSS, HyleMark.DELETED_MINUS, HyleMark.CONFLICT_BOLT -> r.dangerText
    HyleMark.DONE_TICK, HyleMark.ADDED_PLUS, HyleMark.TICK_IN_RING -> r.successText
    HyleMark.NEEDS_YOU_DASHED_RING, HyleMark.MODIFIED_TILDE -> r.warningText
    HyleMark.RING, HyleMark.UNREACHABLE_RING_X, HyleMark.OFFLINE -> r.cloudText
    HyleMark.DISC, HyleMark.RUNNING_TRIANGLE -> r.nativeText
    else -> r.inkMid
}
