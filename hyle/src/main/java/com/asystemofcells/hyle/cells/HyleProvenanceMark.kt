package com.asystemofcells.hyle.cells

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.Provenance
import com.asystemofcells.hyle.tokens.HyleTokens
import com.asystemofcells.hyle.theme.LocalHyleRoles

/** Where something came from. Mirrors [Provenance] but needs no `Argb`/`Finish` to construct. */
enum class HyleProvenanceSource { ON_DEVICE, CLOUD, NETWORK;

    /** The shipped [Provenance] value of this source. */
    fun toProvenance(): Provenance = when (this) {
        ON_DEVICE -> Provenance.OnDevice
        CLOUD -> Provenance.Cloud
        NETWORK -> Provenance.Network
    }
}

/** Pure text builders for [HyleProvenanceMark]. */
object HyleProvenanceText {
    const val SEP = " · "
    const val WATCHED = "WATCHED"

    /** The source word. */
    fun sourceWord(source: HyleProvenanceSource): String = when (source) {
        HyleProvenanceSource.ON_DEVICE -> "ON-DEVICE"
        HyleProvenanceSource.CLOUD -> "CLOUD"
        HyleProvenanceSource.NETWORK -> "NETWORK"
    }

    /**
     * Visible label. Full: `NETWORK · SSH · WATCHED`, `CLOUD · WATCHED`, `ON-DEVICE`. An on-device
     * source is never WATCHED (the flag is ignored for it). Compact drops the detail and, for a
     * watched source, shortens to `WATCHED` (the ring beside it is the cloud/network mark and the
     * spoken form stays full); an unwatched off-device source keeps its source word.
     */
    fun label(source: HyleProvenanceSource, detail: String?, watched: Boolean, compact: Boolean): String {
        val isWatched = watched && source != HyleProvenanceSource.ON_DEVICE
        if (compact) return if (isWatched) WATCHED else sourceWord(source)
        val parts = mutableListOf(sourceWord(source))
        if (!detail.isNullOrBlank()) parts += detail
        if (isWatched) parts += WATCHED
        return parts.joinToString(SEP)
    }

    /** Spoken form, always full: "Network, SSH, watched". */
    fun spoken(source: HyleProvenanceSource, detail: String?, watched: Boolean): String {
        val isWatched = watched && source != HyleProvenanceSource.ON_DEVICE
        val parts = mutableListOf(sourceWord(source).lowercase().replaceFirstChar { it.uppercase() })
        if (!detail.isNullOrBlank()) parts += detail
        if (isWatched) parts += WATCHED.lowercase()
        return parts.joinToString(", ")
    }

    /** Disc for on-device, ring for anything that leaves the device. */
    fun mark(source: HyleProvenanceSource): HyleMark =
        HyleMark.fromProvenance(source.toProvenance().glyph)
}

/**
 * Drawn disc (on-device) or ring (cloud / network) with its WORD. `watched` is a CALLER input
 * (terminal owner question Q10: whether own-host SSH counts as watched is undecided), never
 * hard-coded here. [pulse] gives the ring the shipped WATCHED breath; the word never relies on it.
 */
@Composable
fun HyleProvenanceMark(
    source: HyleProvenanceSource,
    modifier: Modifier = Modifier,
    detail: String? = null,
    watched: Boolean,
    compact: Boolean = false,
    pulse: Boolean = false,
) {
    val roles = LocalHyleRoles.current
    val colour = if (source == HyleProvenanceSource.ON_DEVICE) roles.nativeText else roles.cloudText
    val spoken = HyleProvenanceText.spoken(source, detail, watched)
    Row(
        modifier.clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val markMod = if (pulse && source != HyleProvenanceSource.ON_DEVICE) Modifier.hylePulse() else Modifier
        HyleMarkCanvas(
            HyleProvenanceText.mark(source), colour, null, markMod,
            size = if (compact) HyleMarkSize.SMALL else HyleMarkSize.MEDIUM,
        )
        Text(
            HyleProvenanceText.label(source, detail, watched, compact),
            color = colour,
            fontSize = HyleTokens.Dimension.fontSizeLabel.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
        )
    }
}
