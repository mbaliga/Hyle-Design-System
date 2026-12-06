package com.asystemofcells.hyle.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.theme.LocalHyleColors

/** How what the person typed relates to the phrase they must type. */
enum class HyleTypedMatch { EMPTY, PARTIAL, MATCH, MISMATCH }

/**
 * Pure classification (plan B7, owner question Q5 safe default): case-sensitive exact match,
 * with [typed] trimmed first when [trim] (default true; [expected] is never altered).
 * EMPTY = nothing typed; PARTIAL = a strict prefix of [expected] (keep typing);
 * MATCH = equal; MISMATCH = anything else. Compared as UTF-16 strings, no normalisation.
 */
fun classifyTyped(expected: String, typed: String, trim: Boolean = true): HyleTypedMatch {
    val t = if (trim) typed.trim() else typed
    return when {
        t.isEmpty() -> HyleTypedMatch.EMPTY
        t == expected -> HyleTypedMatch.MATCH
        t.length < expected.length && expected.startsWith(t) -> HyleTypedMatch.PARTIAL
        else -> HyleTypedMatch.MISMATCH
    }
}

/** The word that always accompanies the glyph (status is never colour alone). */
fun typedConfirmWord(match: HyleTypedMatch): String = when (match) {
    HyleTypedMatch.EMPTY -> "NOT TYPED YET"
    HyleTypedMatch.PARTIAL -> "KEEP TYPING"
    HyleTypedMatch.MATCH -> "MATCHES"
    HyleTypedMatch.MISMATCH -> "DOES NOT MATCH"
}

/** The mark paired with [typedConfirmWord], or null when there is nothing to show yet. */
fun typedConfirmMark(match: HyleTypedMatch): HyleMark? = when (match) {
    HyleTypedMatch.EMPTY -> null
    HyleTypedMatch.PARTIAL -> HyleMark.STARTING
    HyleTypedMatch.MATCH -> HyleMark.DONE_TICK
    HyleTypedMatch.MISMATCH -> HyleMark.FAILED_CROSS
}

/**
 * Type-to-confirm field for destructive or watched actions ("type the repo name", "type the
 * number of commits"). A thin wrapper over [HyleField]: the supporting text is the status word,
 * a trailing mark is its glyph, and a mismatch uses the field's error state (notched tick),
 * so there are three channels. [onMatchChange] fires when the classification changes.
 * IME behaviour and focus feel are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleTypedConfirmField(
    expected: String,
    value: String,
    onValueChange: (String) -> Unit,
    onMatchChange: (HyleTypedMatch) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    trim: Boolean = true,
    enabled: Boolean = true,
) {
    val match = remember(expected, value, trim) { classifyTyped(expected, value, trim) }
    val word = typedConfirmWord(match)
    val mark = typedConfirmMark(match)
    val c = LocalHyleColors.current
    LaunchedEffect(match) { onMatchChange(match) }
    com.asystemofcells.hyle.cells.HyleField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.semantics { stateDescription = word },
        label = label ?: "",
        placeholder = expected,
        supportingText = word,
        isError = match == HyleTypedMatch.MISMATCH,
        enabled = enabled,
        trailing = if (mark == null) null else ({
            HyleMarkCanvas(mark, if (match == HyleTypedMatch.MATCH) c.success else c.textMid, null)
        }),
    )
}
