package com.asystemofcells.hyle.cells

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.component.HyleDensity
import com.asystemofcells.hyle.component.LocalHyleDensity
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles

/**
 * Persistent, non-modal notice (plan D6): a status (glyph + word, from [HyleStatusLabel]), a
 * sentence, and up to three actions. The counterpart of the snackbar: a failure stays here
 * until resolved. Tone only tints the edge; the status glyph and word carry the meaning.
 * Announcement: ERROR is an assertive live region (alert), others polite; the status word is
 * spoken first, then the sentence. Action height follows [LocalHyleDensity] (48 dp / 32 dp docked).
 *
 * Render, announcement timing and the docked 32 dp action height are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleBanner(
    tone: HyleBannerTone,
    status: HyleStatusSpec,
    body: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    actions: List<HyleBannerAction> = emptyList(),
    live: HyleLive = bannerLive(tone),
) {
    val checked = checkBannerActions(actions)
    val c = LocalHyleColors.current
    val roles = LocalHyleRoles.current
    val density = LocalHyleDensity.current
    val edge = when (bannerEdge(tone)) {
        HyleBannerEdge.HAIRLINE -> c.hairline
        HyleBannerEdge.WARNING -> roles.warningText
        HyleBannerEdge.DANGER -> roles.dangerText
    }
    val ground = if (tone == HyleBannerTone.WARNING) roles.warningBg else c.raised
    val shape = RoundedCornerShape(10.dp)
    val spoken = bannerSpoken(status, detail, body)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ground, shape)
            .border(1.dp, edge, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Status + sentence merge into ONE announced node; the actions stay separate nodes.
        Column(
            Modifier.semantics(mergeDescendants = true) {
                contentDescription = spoken
                liveRegion = if (live == HyleLive.ASSERTIVE) LiveRegionMode.Assertive else LiveRegionMode.Polite
            },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HyleStatusLabel(status, detail = detail)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = c.textHigh)
        }
        if (checked.isNotEmpty()) {
            val h = bannerActionHeightDp(density)
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides h.dp) {
                if (bannerActionsStacked(density)) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        checked.forEach { BannerButton(it, Modifier.fillMaxWidth()) }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        checked.forEach { BannerButton(it, Modifier) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerButton(a: HyleBannerAction, modifier: Modifier) {
    HyleButton(
        text = a.label,
        onClick = a.onClick,
        modifier = modifier.semantics { contentDescription = a.spoken },
        style = HyleButtonStyle.FIELD,
        tone = HyleButtonTone.SECONDARY,
    )
}
