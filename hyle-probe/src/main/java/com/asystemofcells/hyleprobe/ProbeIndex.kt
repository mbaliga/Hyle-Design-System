package com.asystemofcells.hyleprobe

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.theme.LocalHyleColors

/** One probe screen in the home index. [components] names every Hyle component it shows. */
class ProbeEntry(
    val wave: String,
    val title: String,
    val components: String,
    val content: @Composable () -> Unit,
)

/**
 * The two-level index (plan section 6, W4-1a): every new component by wave, each pointing at the
 * screen that shows its states with sample data. Screens are per wave FAMILY (one file each),
 * not one file per component; the `components` line is the per-component map.
 */
val PROBE_ENTRIES: List<ProbeEntry> = listOf(
    ProbeEntry("Foundations (W0)", "Foundations",
        "HyleMark glyph set, hyleGlow + status pulse, HyleRoles (contrast, light PROPOSED), HyleSlope vs HyleSeam.SLOPE, HyleDensity row heights",
        { FoundationsProbe() }),
    ProbeEntry("Atoms (W1)", "Atoms A",
        "HyleStatusLabel, HyleFileChangeMark, HyleProvenanceMark, HyleCheckbox, toggle words, HyleOptionToggle, HyleSegmentedMeter, HyleKey (modifier machine, repeat)",
        { AtomsAProbe() }),
    ProbeEntry("Atoms (W1)", "Atoms B",
        "HyleButton style/tone (CLASSIC vs FIELD), HyleField slots + glow, HyleTypedConfirmField, HyleSnackbar",
        { AtomsBProbe() }),
    ProbeEntry("Layout (W2)", "Layout A",
        "HyleConfirmDialog + plan, HyleBanner, HyleChoiceCard, HyleCard tones",
        { LayoutAProbe() }),
    ProbeEntry("Layout (W2)", "Layout B",
        "HyleTree (density, trailing, annotated, dimmed), HyleContextMenu keycap + density, HyleSlashTabBar pointer + height, HyleSegmentedToggle height + pointer + container",
        { LayoutBProbe() }),
    ProbeEntry("Composites (W3)", "Composites A",
        "HyleTabStrip + rail, HyleSwipeActionRow, HyleInlineNameRow",
        { CompositesAProbe() }),
    ProbeEntry("Composites (W3)", "Composites B",
        "HyleSplitPane + divider + pane frame, HyleMatchText, HyleWrapGutter, HyleStepper + ladder",
        { CompositesBProbe() }),
    ProbeEntry("Existing (legacy)", "Legacy pager",
        "The original 10 probes: radiant glow, glass + sand, ferrofluid bead, lens, atoms, field, toggle, keycap, tree, context menu",
        { LegacyProbePager() }),
)

@Composable
fun ProbeHome(onOpen: (ProbeEntry) -> Unit) {
    val c = LocalHyleColors.current
    val waves = PROBE_ENTRIES.map { it.wave }.distinct()
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                "Probes prove that each component composes and its states switch. They say nothing about " +
                    "feel, glow, gestures, IME or TalkBack phrasing: those are NEEDS-DEVICE-VALIDATION.",
                color = c.textMid, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp),
            )
        }
        waves.forEach { wave ->
            item(key = "h-$wave") {
                Text(wave, color = c.textHigh, fontSize = 14.sp, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
            }
            items(PROBE_ENTRIES.filter { it.wave == wave }, key = { it.title }) { e ->
                Column(
                    Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        .clickable { onOpen(e) }
                        .semantics { role = Role.Button; contentDescription = "${e.title}. ${e.components}" }
                        .padding(vertical = 8.dp),
                ) {
                    Text("> " + e.title, color = c.textHigh, fontSize = 16.sp)
                    Text(e.components, color = c.textMid, fontSize = 12.sp)
                }
            }
        }
    }
}
