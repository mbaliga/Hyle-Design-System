package com.asystemofcells.hyleprobe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import com.asystemofcells.hyle.cells.LocalHyleReducedMotion
import com.asystemofcells.hyle.component.HyleDensity
import com.asystemofcells.hyle.component.LocalHyleDensity
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.theme.darkHyleColors
import com.asystemofcells.hyle.theme.darkHyleRoles
import com.asystemofcells.hyle.theme.lightHyleColors
import com.asystemofcells.hyle.theme.lightHyleRoles

/** The probe-wide view settings (plan section 6, item 2). Hoisted so they survive navigation. */
@Stable
class ProbeSettings {
    var light by mutableStateOf(false)
    var pointer by mutableStateOf(false)
    var fontScale by mutableFloatStateOf(1f)
    var reducedMotion by mutableStateOf(false)
    var rtl by mutableStateOf(false)
}

/** Font scale steps offered by the scaffold. A SIMULATION: see [FONT_SCALE_NOTE]. */
val PROBE_FONT_SCALES = listOf(1.0f, 1.5f, 2.0f)

const val FONT_SCALE_NOTE =
    "Font scale here only rescales sp text inside the probe (a simulation). Android's real " +
        "system font scale also changes other things; judge 200% with the system setting too."

val LocalProbeSettings = compositionLocalOf { ProbeSettings() }

/**
 * Wraps one probe screen: a title row with Back, the five global toggles (theme, density, font
 * scale 100/150/200, reduced motion, RTL), then the screen. The toolbar is drawn at the real
 * density so it stays usable at 200%. Every toggle states its value as a WORD, never colour alone.
 * Light values are the PROPOSED light roles (owner has not accepted them).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProbeScaffold(
    title: String,
    settings: ProbeSettings,
    onBack: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    val colors = if (settings.light) lightHyleColors() else darkHyleColors()
    val roles = if (settings.light) lightHyleRoles() else darkHyleRoles()
    val base = LocalDensity.current
    CompositionLocalProvider(
        LocalProbeSettings provides settings,
        LocalHyleColors provides colors,
        LocalHyleRoles provides roles,
        LocalHyleDensity provides if (settings.pointer) HyleDensity.POINTER else HyleDensity.TOUCH,
        LocalHyleReducedMotion provides settings.reducedMotion,
        LocalLayoutDirection provides if (settings.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        // statusBarsPadding keeps titles clear of the status bar / notch (targetSdk 36 is edge-to-edge).
        Column(Modifier.fillMaxSize().background(colors.ink).statusBarsPadding().navigationBarsPadding()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (onBack != null) {
                        ProbeChip("< BACK", colors.textHigh, colors.outline, onClick = onBack, description = "Back to probe index")
                    }
                    Text(title, color = colors.textHigh, fontSize = 18.sp, modifier = Modifier.semantics { contentDescription = title })
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ProbeChip(
                        if (settings.light) "THEME: LIGHT (PROPOSED)" else "THEME: DARK",
                        colors.textHigh, colors.outline, { settings.light = !settings.light },
                        description = "Theme, currently ${if (settings.light) "light proposed" else "dark"}",
                    )
                    ProbeChip(
                        if (settings.pointer) "DENSITY: POINTER" else "DENSITY: TOUCH",
                        colors.textHigh, colors.outline, { settings.pointer = !settings.pointer },
                        description = "Density, currently ${if (settings.pointer) "pointer" else "touch"}",
                    )
                    ProbeChip(
                        "FONT: ${(settings.fontScale * 100).toInt()}%",
                        colors.textHigh, colors.outline,
                        {
                            val i = PROBE_FONT_SCALES.indexOf(settings.fontScale)
                            settings.fontScale = PROBE_FONT_SCALES[(i + 1) % PROBE_FONT_SCALES.size]
                        },
                        description = "Font scale simulation, currently ${(settings.fontScale * 100).toInt()} percent",
                    )
                    ProbeChip(
                        if (settings.reducedMotion) "MOTION: REDUCED" else "MOTION: NORMAL",
                        colors.textHigh, colors.outline, { settings.reducedMotion = !settings.reducedMotion },
                        description = "Motion, currently ${if (settings.reducedMotion) "reduced" else "normal"}",
                    )
                    ProbeChip(
                        if (settings.rtl) "LAYOUT: RTL" else "LAYOUT: LTR",
                        colors.textHigh, colors.outline, { settings.rtl = !settings.rtl },
                        description = "Layout direction, currently ${if (settings.rtl) "right to left" else "left to right"}",
                    )
                }
                if (settings.fontScale != 1f) {
                    Text(FONT_SCALE_NOTE, color = colors.textMid, fontSize = 11.sp)
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                CompositionLocalProvider(LocalDensity provides Density(base.density, settings.fontScale)) {
                    content()
                }
            }
        }
    }
}

/** Plain 48 dp toggle chip: the value is always spelled out in the label (glyph + word). */
@Composable
fun ProbeChip(
    label: String,
    ink: androidx.compose.ui.graphics.Color,
    edge: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    description: String = label,
) {
    Box(
        Modifier
            .defaultMinSize(minHeight = 48.dp)
            .border(BorderStroke(1.dp, edge))
            .clickable(onClick = onClick)
            .semantics { role = Role.Button; contentDescription = description; stateDescription = label }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = ink, fontSize = 12.sp) }
}
