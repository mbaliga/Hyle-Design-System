package com.asystemofcells.hyleprobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleButton
import com.asystemofcells.hyle.cells.HyleButtonStyle
import com.asystemofcells.hyle.cells.HyleButtonTone
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.cells.HyleSnackbarHost
import com.asystemofcells.hyle.cells.HyleSnackbarMessage
import com.asystemofcells.hyle.cells.HyleSnackbarState
import com.asystemofcells.hyle.component.HyleField
import com.asystemofcells.hyle.component.HyleTypedConfirmField
import com.asystemofcells.hyle.component.HyleTypedMatch
import com.asystemofcells.hyle.component.classifyTyped
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * Wave W1b probe: HyleButton CLASSIC vs FIELD x tones x enabled/disabled side by side (settles
 * owner question Q4), HyleField slots / minHeight / focus glow, HyleTypedConfirmField, HyleSnackbar.
 * Proves "composes and states switch"; press feel, focus ring, glow, IME and snackbar placement
 * are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun AtomsBProbe() {
    val c = LocalHyleColors.current
    val ink = com.asystemofcells.hyle.theme.LocalHyleColors.current.textHigh
    var typed by remember { mutableStateOf("") }
    var match by remember { mutableStateOf(HyleTypedMatch.EMPTY) }
    var search by remember { mutableStateOf("") }
    var taps by remember { mutableStateOf(0) }
    val snack = remember { HyleSnackbarState() }
    var undone by remember { mutableStateOf(0) }

    Column(
        Modifier.fillMaxSize().background(com.asystemofcells.hyle.theme.LocalHyleColors.current.ink).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Atoms B (W1b)", color = ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text("NEEDS-DEVICE-VALIDATION: press feel, focus ring, glow, IME, snackbar placement.", color = ink, fontSize = 12.sp)

        Text("Button: CLASSIC (left) vs FIELD (right). Taps: $taps", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        for (tone in HyleButtonTone.values()) {
            for (enabled in listOf(true, false)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (style in HyleButtonStyle.values()) {
                        HyleButton(
                            text = tone.name.take(10),
                            onClick = { taps++ },
                            enabled = enabled,
                            style = style,
                            tone = tone,
                            disabledReason = if (!enabled && tone == HyleButtonTone.PRIMARY) "NO CHANGES" else null,
                        )
                    }
                }
            }
        }

        Text("Field slots (search glyph leading, clear trailing), minHeight 48, focus glow", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        HyleField(
            value = search, onValueChange = { search = it }, placeholder = "Find in files",
            minHeight = 48.dp, focusGlow = true,
            leading = { HyleMarkCanvas(HyleMark.POINTER, c.textMid, null) },
            trailing = { if (search.isNotEmpty()) HyleButton("CLEAR", { search = "" }, tone = HyleButtonTone.TEXT) },
        )

        Text("Typed confirm: type \"my-repo\" (trim on). Match: $match", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        HyleTypedConfirmField("my-repo", typed, { typed = it }, { match = it }, label = "Type the repo name")
        HyleButton(
            "DELETE REPO", {}, enabled = match == HyleTypedMatch.MATCH, style = HyleButtonStyle.FIELD,
            tone = HyleButtonTone.DANGER_OUTLINE, glyph = HyleMark.CONFLICT_BOLT,
            disabledReason = "TYPE THE NAME FIRST",
        )
        Text("classify(\"3\", \" 3\") = ${classifyTyped("3", " 3")}", color = ink, fontSize = 12.sp)

        Text("Snackbar (docked, not floating)", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HyleButton("WITH UNDO", {
                snack.show(HyleSnackbarMessage(HyleMark.DONE_TICK, "DONE", "Committed e4f5a6b, 3 files", "Undo") { undone++ })
            }, style = HyleButtonStyle.FIELD, tone = HyleButtonTone.SECONDARY)
            HyleButton("PLAIN", {
                snack.show(HyleSnackbarMessage(HyleMark.DONE_TICK, "COPIED", "Path copied"))
            }, style = HyleButtonStyle.FIELD, tone = HyleButtonTone.SECONDARY)
        }
        Text("Undo pressed: $undone", color = ink, fontSize = 12.sp)
        HyleSnackbarHost(snack)
    }
}
