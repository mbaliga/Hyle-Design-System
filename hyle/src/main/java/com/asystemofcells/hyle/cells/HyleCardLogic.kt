package com.asystemofcells.hyle.cells

/**
 * Border channel of a card (plan D7). The border is the "state" channel for cards, and a dashed
 * edge means "not applied / not available": a SHAPE difference, so it never relies on hue.
 * Additive enum: consumers with an exhaustive `when` over it (new type) are unaffected.
 */
enum class HyleCardTone {
    /** The shipped look: hairline, or accent when selected. */
    DEFAULT,
    /** Dashed accent edge = "suggested, not applied yet" (the suggestion-card shell; caller adds the word). */
    PENDING_DASHED,
    WARNING,
    DANGER,
    CLOUD,
}

enum class HyleCardLine { HAIRLINE, ACCENT, WARNING, DANGER, CLOUD, MID }

data class HyleCardBorder(val dashed: Boolean, val line: HyleCardLine)

/** A non-default [tone] wins over [selected] for the edge (the selection still tints the fill). */
fun resolveHyleCardBorder(tone: HyleCardTone, selected: Boolean): HyleCardBorder = when (tone) {
    HyleCardTone.DEFAULT -> HyleCardBorder(false, if (selected) HyleCardLine.ACCENT else HyleCardLine.HAIRLINE)
    HyleCardTone.PENDING_DASHED -> HyleCardBorder(true, HyleCardLine.ACCENT)
    HyleCardTone.WARNING -> HyleCardBorder(false, HyleCardLine.WARNING)
    HyleCardTone.DANGER -> HyleCardBorder(false, HyleCardLine.DANGER)
    HyleCardTone.CLOUD -> HyleCardBorder(false, HyleCardLine.CLOUD)
}

/** Which tone words the UI must add: PENDING_DASHED needs a word ("SUGGESTION · NOT APPLIED") from the caller. */
fun cardToneNeedsWord(tone: HyleCardTone): Boolean = tone != HyleCardTone.DEFAULT

/** The three states of a [HyleChoiceCard]. */
enum class HyleChoiceKind { UNSELECTED, SELECTED, UNAVAILABLE }

/**
 * Fully decided choice card state (plan D7). [word] is shown (SELECTED / NOT AVAILABLE; the
 * unselected card has none), [mark] is the glyph before it, [reason] the text under an
 * unavailable card. Never hue alone: tick-in-ring + word, or lock + word + reason + dashed edge.
 */
data class HyleChoiceState(
    val kind: HyleChoiceKind,
    val word: String?,
    val mark: HyleMark?,
    val border: HyleCardBorder,
    val reason: String?,
    val selectable: Boolean,
) {
    /** TalkBack state description. */
    fun spokenState(): String = when (kind) {
        HyleChoiceKind.UNSELECTED -> "not selected"
        HyleChoiceKind.SELECTED -> "selected"
        HyleChoiceKind.UNAVAILABLE -> "not available, $reason"
    }
}

const val CHOICE_SELECTED_WORD = "SELECTED"
const val CHOICE_UNAVAILABLE_WORD = "NOT AVAILABLE"

/**
 * Pure state resolution. A disabled choice MUST say why: [reason] blank with `enabled = false`
 * fails fast. A disabled choice is never shown as selected (unavailable wins).
 */
fun choiceState(selected: Boolean, enabled: Boolean, reason: String?): HyleChoiceState {
    if (!enabled) {
        require(!reason.isNullOrBlank()) { "a disabled HyleChoiceCard needs a reason" }
        return HyleChoiceState(
            HyleChoiceKind.UNAVAILABLE, CHOICE_UNAVAILABLE_WORD, HyleMark.LOCK,
            HyleCardBorder(dashed = true, line = HyleCardLine.MID), reason, selectable = false,
        )
    }
    return if (selected) HyleChoiceState(
        HyleChoiceKind.SELECTED, CHOICE_SELECTED_WORD, HyleMark.TICK_IN_RING,
        HyleCardBorder(false, HyleCardLine.ACCENT), null, selectable = true,
    ) else HyleChoiceState(
        HyleChoiceKind.UNSELECTED, null, null,
        HyleCardBorder(false, HyleCardLine.HAIRLINE), null, selectable = true,
    )
}

/** Minimum height of a choice card (dp). */
const val CHOICE_CARD_MIN_HEIGHT_DP = 64

/** "On-device model, selected" / "Cloud model, not available, no key saved". */
fun choiceSpoken(title: String, state: HyleChoiceState): String = "$title, ${state.spokenState()}"
