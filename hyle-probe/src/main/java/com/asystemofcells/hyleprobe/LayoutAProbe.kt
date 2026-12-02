package com.asystemofcells.hyleprobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleBanner
import com.asystemofcells.hyle.cells.HyleBannerAction
import com.asystemofcells.hyle.cells.HyleBannerTone
import com.asystemofcells.hyle.cells.HyleButton
import com.asystemofcells.hyle.cells.HyleButtonStyle
import com.asystemofcells.hyle.cells.HyleButtonTone
import com.asystemofcells.hyle.cells.HyleCard
import com.asystemofcells.hyle.cells.HyleCardTone
import com.asystemofcells.hyle.cells.HyleChoiceCard
import com.asystemofcells.hyle.cells.HyleChoiceGroup
import com.asystemofcells.hyle.cells.HyleConfirmAction
import com.asystemofcells.hyle.cells.HyleConfirmContent
import com.asystemofcells.hyle.cells.HyleConfirmDialog
import com.asystemofcells.hyle.cells.HyleConfirmGate
import com.asystemofcells.hyle.cells.HyleConfirmGateKind
import com.asystemofcells.hyle.cells.HyleConfirmLayout
import com.asystemofcells.hyle.cells.HyleConfirmSpec
import com.asystemofcells.hyle.cells.HyleProvenanceMark
import com.asystemofcells.hyle.cells.HyleProvenanceSource
import com.asystemofcells.hyle.cells.HyleStatuses
import com.asystemofcells.hyle.component.HyleDensity
import com.asystemofcells.hyle.component.LocalHyleDensity

/**
 * Wave W2a probe: HyleConfirmDialog (danger / watched / gated / neutral, stacked and docked
 * side-by-side, plus the real dialog host), HyleBanner (three tones, 0..3 actions, touch and docked
 * density), HyleChoiceCard (unselected / selected / unavailable) and HyleCard tones.
 * Proves "composes and states switch"; blur scrim, IME with the typed gate, focus restoration,
 * Back, TalkBack phrasing and the docked 32 dp actions are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun LayoutAProbe() {
    val ink = com.asystemofcells.hyle.theme.LocalHyleColors.current.textHigh
    var showDialog by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf("nothing yet") }
    var choice by remember { mutableStateOf(0) }

    val danger = HyleConfirmSpec(
        title = "Discard changes?", body = "3 files will go back to the last commit. This cannot be undone.",
        safe = HyleConfirmAction("Keep editing"), risky = HyleConfirmAction("Discard 3 files"),
        riskyTone = HyleButtonTone.DANGER_OUTLINE,
        facts = listOf("Station.kt, Units.kt, README.md"),
        neutral = HyleConfirmAction("Save a copy first"),
    )
    val watched = HyleConfirmSpec(
        title = "Send to a cloud model?", body = "The file list and the selected text leave this phone.",
        safe = HyleConfirmAction("Deny"), risky = HyleConfirmAction("Allow once, send 2 files"),
        riskyTone = HyleButtonTone.WATCHED_OUTLINE,
        gate = HyleConfirmGate("I have read what is sent", HyleConfirmGateKind.TICK),
    )
    val typed = HyleConfirmSpec(
        title = "Delete the repository?", body = "All 14 commits are removed from this phone.",
        safe = HyleConfirmAction("Cancel"), risky = HyleConfirmAction("Delete my-repo"),
        riskyTone = HyleButtonTone.DANGER_OUTLINE,
        gate = HyleConfirmGate("Type my-repo", HyleConfirmGateKind.TYPED, "my-repo"),
    )

    Column(
        Modifier.fillMaxSize().background(com.asystemofcells.hyle.theme.LocalHyleColors.current.ink).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Layout A (W2a)", color = ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text("NEEDS-DEVICE-VALIDATION: scrim, IME, focus restore, Back, TalkBack, docked 32 dp actions.", color = ink, fontSize = 12.sp)
        Text("Last answer: $last", color = ink, fontSize = 13.sp)

        Text("Confirm dialog (real host)", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        HyleButton("Open: discard (neutral + facts)", { showDialog = true }, style = HyleButtonStyle.FIELD)
        HyleConfirmDialog(
            spec = danger, visible = showDialog,
            onSafe = { showDialog = false; last = "safe (Back/Esc maps here)" },
            onNeutral = { showDialog = false; last = "neutral" },
            onRisky = { showDialog = false; last = "risky" },
        )

        Text("Confirm content, stacked: danger / watched + tick gate / typed gate", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        for (s in listOf(danger, watched, typed)) {
            HyleCard { HyleConfirmContent(s, { last = "safe" }, { last = "neutral" }, { last = "risky" }) }
        }
        Text("Confirm content, docked side by side", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        HyleCard {
            HyleConfirmContent(danger, { last = "safe" }, { last = "neutral" }, { last = "risky" }, HyleConfirmLayout.SIDE_BY_SIDE)
        }

        Text("Banner: neutral / warning / error, touch density", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        HyleBanner(HyleBannerTone.NEUTRAL, HyleStatuses.PAUSED, "Read-only: this file is opened from a tag.")
        HyleBanner(
            HyleBannerTone.WARNING, HyleStatuses.MODIFIED, "Units.kt changed on disk while you were editing.",
            actions = listOf(HyleBannerAction("Reload", { last = "reload" }), HyleBannerAction("Keep mine", { last = "keep" })),
        )
        HyleBanner(
            HyleBannerTone.ERROR, HyleStatuses.FAILED, "Could not save Station.kt. Nothing was written.", detail = "DISK FULL",
            actions = listOf(
                HyleBannerAction("Retry", { last = "retry" }), HyleBannerAction("Save elsewhere", { last = "elsewhere" }),
                HyleBannerAction("Dismiss", { last = "dismiss" }),
            ),
        )
        Text("Banner, docked density (32 dp actions, one row)", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        CompositionLocalProvider(LocalHyleDensity provides HyleDensity.POINTER) {
            HyleBanner(
                HyleBannerTone.ERROR, HyleStatuses.FAILED, "Could not save Station.kt.",
                actions = listOf(HyleBannerAction("Retry", { last = "retry" }), HyleBannerAction("Dismiss", { last = "dismiss" })),
            )
        }

        Text("Choice card: selected / unselected / unavailable", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        HyleChoiceGroup {
            HyleChoiceCard(
                "On-device model", "Runs on this phone. No network.", choice == 0, { choice = 0 },
                provenance = { HyleProvenanceMark(HyleProvenanceSource.ON_DEVICE, watched = false) },
            )
            HyleChoiceCard(
                "Cloud model", "Sends the prompt to a provider.", choice == 1, { choice = 1 },
                provenance = { HyleProvenanceMark(HyleProvenanceSource.CLOUD, watched = true) },
            )
            HyleChoiceCard(
                "Local shell", null, choice == 2, { choice = 2 },
                enabled = false, disabledReason = "No shell is installed on this phone yet.",
            )
        }

        Text("Card tones (each also needs its own word from the caller)", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        for (t in HyleCardTone.values()) {
            HyleCard(tone = t) { Text("${t.name}" + if (t == HyleCardTone.PENDING_DASHED) " · SUGGESTION · NOT APPLIED" else "", color = ink, fontSize = 13.sp) }
        }
    }
}
