package com.asystemofcells.hyle.cells

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.component.HyleSlantedSlab
import com.asystemofcells.hyle.theme.HyleRoles
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.tokens.HyleTokens

/**
 * Colour role of a status. COLOUR IS THE LAST CHANNEL: every status also carries a [HyleMark]
 * glyph and a WORD (owner is red-green colour-blind). Resolved against [HyleRoles] by [statusColor].
 */
enum class HyleStatusRole { ACCENT, SUCCESS, WARNING, DANGER, NEUTRAL, NATIVE, CLOUD }

/**
 * One status: glyph + uppercase word + role (plan B1). [shortWord] is used only when `compact`.
 * [spoken] is the TalkBack text.
 */
@Immutable
data class HyleStatusSpec(
    val mark: HyleMark,
    val word: String,
    val shortWord: String? = null,
    val role: HyleStatusRole,
    val spoken: String = word.lowercase(),
)

/**
 * The nine words that are identical on all five desktop-parity surfaces (design: one glyph, one
 * word, one colour each). Surface-specific words (UNSAVED, STOPPED, IN SYNC ...) are NOT here:
 * core builds them as [HyleStatusSpec]s and may check them with [checkStatusTable].
 */
object HyleStatuses {
    val RUNNING = HyleStatusSpec(HyleMark.RUNNING_TRIANGLE, "RUNNING", role = HyleStatusRole.ACCENT)
    val NEEDS_YOU = HyleStatusSpec(HyleMark.NEEDS_YOU_DASHED_RING, "NEEDS YOU", role = HyleStatusRole.WARNING)
    val DONE = HyleStatusSpec(HyleMark.DONE_TICK, "DONE", role = HyleStatusRole.SUCCESS)
    val FAILED = HyleStatusSpec(HyleMark.FAILED_CROSS, "FAILED", role = HyleStatusRole.DANGER)
    val PAUSED = HyleStatusSpec(HyleMark.PAUSED_BARS, "PAUSED", role = HyleStatusRole.NEUTRAL)
    val MODIFIED = HyleStatusSpec(HyleMark.MODIFIED_TILDE, "MODIFIED", role = HyleStatusRole.WARNING)
    val CONFLICT = HyleStatusSpec(HyleMark.CONFLICT_BOLT, "CONFLICT", role = HyleStatusRole.DANGER)
    val DELETED = HyleStatusSpec(HyleMark.DELETED_MINUS, "DELETED", role = HyleStatusRole.DANGER)
    val ADDED = HyleStatusSpec(HyleMark.ADDED_PLUS, "ADDED", role = HyleStatusRole.SUCCESS)

    val all: List<HyleStatusSpec> = listOf(RUNNING, NEEDS_YOU, DONE, FAILED, PAUSED, MODIFIED, CONFLICT, DELETED, ADDED)
}

/** Separator between a status word and its detail ("FAILED · EXIT 2"). */
const val STATUS_DETAIL_SEPARATOR = " · "

/** The visible text: word, then detail if any. Pure. */
fun formatWordDetail(word: String, detail: String? = null): String =
    if (detail.isNullOrBlank()) word else word + STATUS_DETAIL_SEPARATOR + detail

/** The TalkBack text: lowercase, comma-joined ("failed, exit 2"). Pure. */
fun statusSpoken(spec: HyleStatusSpec, detail: String? = null): String =
    if (detail.isNullOrBlank()) spec.spoken else spec.spoken + ", " + detail.lowercase()

/**
 * Integrity problems in a table of statuses (empty list = fine). Reusable by core over its own
 * surface tables, so the rule is not duplicated: unique glyph per word, uppercase non-blank
 * words, unique words, short form shorter and uppercase.
 */
fun checkStatusTable(specs: Collection<HyleStatusSpec>): List<String> {
    val problems = mutableListOf<String>()
    specs.groupBy { it.mark }.filter { it.value.size > 1 }.forEach { (m, v) ->
        problems += "mark $m shared by ${v.joinToString { it.word }}"
    }
    specs.groupBy { it.word }.filter { it.value.size > 1 }.forEach { (w, _) -> problems += "word '$w' duplicated" }
    for (s in specs) {
        if (s.word.isBlank()) problems += "blank word on ${s.mark}"
        else if (s.word != s.word.uppercase()) problems += "word '${s.word}' is not uppercase"
        val sw = s.shortWord
        if (sw != null) {
            if (sw.isBlank()) problems += "blank shortWord on '${s.word}'"
            else if (sw != sw.uppercase()) problems += "shortWord '$sw' is not uppercase"
            else if (sw.length >= s.word.length) problems += "shortWord '$sw' is not shorter than '${s.word}'"
        }
        if (s.spoken.isBlank()) problems += "blank spoken text on '${s.word}'"
    }
    return problems
}

/** Colour of [role] from the semantic roles; [accent] is the theme accent. Pure. */
fun statusColor(role: HyleStatusRole, roles: HyleRoles, accent: Color): Color = when (role) {
    HyleStatusRole.ACCENT -> accent
    HyleStatusRole.SUCCESS -> roles.successText
    HyleStatusRole.WARNING -> roles.warningText
    HyleStatusRole.DANGER -> roles.dangerText
    HyleStatusRole.NEUTRAL -> roles.inkMid
    HyleStatusRole.NATIVE -> roles.nativeText
    HyleStatusRole.CLOUD -> roles.cloudText
}

/** Glyph and word on one line; RUNNING pulses by default. Never carries meaning by colour alone. */
@Composable
fun HyleStatusLabel(
    spec: HyleStatusSpec,
    modifier: Modifier = Modifier,
    detail: String? = null,
    compact: Boolean = false,
    live: Boolean = false,
    pulse: Boolean = spec == HyleStatuses.RUNNING,
) {
    val roles = LocalHyleRoles.current
    val colour = statusColor(spec.role, roles, LocalHyleColors.current.violet)
    val word = if (compact) (spec.shortWord ?: spec.word) else spec.word
    val spoken = statusSpoken(spec, detail)
    Row(
        modifier.clearAndSetSemantics {
            contentDescription = spoken
            if (live) liveRegion = LiveRegionMode.Polite
        },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val markMod = if (pulse) Modifier.hyleStatusPulse() else Modifier
        HyleMarkCanvas(
            spec.mark, colour, null, markMod,
            size = if (compact) HyleMarkSize.SMALL else HyleMarkSize.MEDIUM,
        )
        Text(
            formatWordDetail(word, detail),
            color = colour,
            fontSize = HyleTokens.Dimension.fontSizeLabel.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
        )
    }
}

// ---- file-change mark (bare = working tree, plated = staged) ----

/** Plate geometry for the staged variant (plan B2). */
object HyleFileChangeMarkMetrics {
    const val PLATE_W_DP = 22
    const val PLATE_H_DP = 20
    val SUPPORTED: Set<HyleMark> = setOf(
        HyleMark.MODIFIED_TILDE, HyleMark.ADDED_PLUS, HyleMark.DELETED_MINUS, HyleMark.CONFLICT_BOLT,
    )
}

/** Renamed and ignored have no mark yet (engine work), so they are NOT supported here. */
fun fileChangeMarkSupported(kind: HyleMark): Boolean = kind in HyleFileChangeMarkMetrics.SUPPORTED

/** Role of a supported file-change mark, else null. */
fun fileChangeRole(kind: HyleMark): HyleStatusRole? = when (kind) {
    HyleMark.MODIFIED_TILDE -> HyleStatusRole.WARNING
    HyleMark.ADDED_PLUS -> HyleStatusRole.SUCCESS
    HyleMark.DELETED_MINUS, HyleMark.CONFLICT_BOLT -> HyleStatusRole.DANGER
    else -> null
}

/** "added, staged" / "added". Null for an unsupported mark. The row label adds the file name. */
fun fileChangeSpoken(kind: HyleMark, staged: Boolean): String? {
    val word = HyleStatuses.all.firstOrNull { it.mark == kind && fileChangeMarkSupported(kind) }?.spoken ?: return null
    return if (staged) "$word, staged" else word
}

/**
 * The glyph of a file's change: bare glyph = working tree, glyph on a filled leaning plate
 * ([HyleSlantedSlab]) = staged. Carries no word: the row label says it ("File Station.kt, added,
 * staged"). Unsupported marks draw nothing. The plate lean is the shipped slab's (0.2 = HyleSlope.SHARED).
 */
@Composable
fun HyleFileChangeMark(kind: HyleMark, staged: Boolean, modifier: Modifier = Modifier) {
    val role = fileChangeRole(kind) ?: return
    val spoken = fileChangeSpoken(kind, staged) ?: return
    val roles = LocalHyleRoles.current
    val c = LocalHyleColors.current
    val colour = statusColor(role, roles, c.violet)
    val box = modifier.size(HyleFileChangeMarkMetrics.PLATE_W_DP.dp, HyleFileChangeMarkMetrics.PLATE_H_DP.dp)
    Box(
        (if (staged) box.clip(remember { HyleSlantedSlab(4f) }).background(colour) else box)
            .clearAndSetSemantics { contentDescription = spoken },
        contentAlignment = Alignment.Center,
    ) {
        HyleMarkCanvas(kind, if (staged) c.ink else colour, null, size = HyleMarkSize.MEDIUM)
    }
}
