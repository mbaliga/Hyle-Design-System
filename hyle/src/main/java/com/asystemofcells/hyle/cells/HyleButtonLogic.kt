package com.asystemofcells.hyle.cells

import com.asystemofcells.hyle.component.HyleFieldColorRole

/**
 * Pure decision logic for [HyleButton] (plan B6). No Compose or Android types, so the whole
 * matrix is JVM-tested (`HyleButtonDecisionTest`). State is never hue alone: a disabled button
 * is (FIELD, or opt-in) DASHED + barred-circle glyph + a label that says why; a watched button always carries the
 * RING glyph; a danger button is never filled.
 */
enum class HyleButtonStyle {
    /** The shipped look: 40 dp, 6 dp radius, no tick. Stays the default (owner question Q4). */
    CLASSIC,
    /** Field-card look: 48 dp, 16 dp radius, leaning tick. Opt-in until the owner has seen it on a phone. */
    FIELD,
}

enum class HyleButtonTone { PRIMARY, SECONDARY, TEXT, DANGER_OUTLINE, WATCHED_OUTLINE }

enum class HyleButtonBorder { NONE, SOLID, DASHED }

enum class HyleButtonFill { ACCENT, ACCENT_PRESSED, RAISED, INSET, NONE }

enum class HyleButtonLine { HAIRLINE, MID, DANGER, WATCHED }

enum class HyleButtonLabelRole { ON_ACCENT, HIGH, MID, DISABLED, DANGER, WATCHED }

data class HyleButtonDecision(
    /** Colour of the FIELD tick; always null for [HyleButtonStyle.CLASSIC]. */
    val tickRole: HyleFieldColorRole?,
    val fill: HyleButtonFill,
    val borderStyle: HyleButtonBorder,
    val borderLine: HyleButtonLine?,
    /** Glyph drawn before the label, or null. Forced for DISABLED and WATCHED_OUTLINE. */
    val glyph: HyleMark?,
    val labelRole: HyleButtonLabelRole,
    /** Keyboard / switch-access focus ring (never while disabled). */
    val focusRing: Boolean,
)

/**
 * One decision table for every style x tone x state. The dashed + barred-circle disabled look
 * applies to [HyleButtonStyle.FIELD] or when [strongDisabled] is set; CLASSIC otherwise keeps its
 * pre-W1b disabled look (W1c). [glyph] is the caller's optional glyph
 * (used only when the state does not force one).
 */
fun resolveHyleButton(
    style: HyleButtonStyle,
    tone: HyleButtonTone,
    enabled: Boolean,
    pressed: Boolean,
    focused: Boolean,
    glyph: HyleMark? = null,
    strongDisabled: Boolean = false,
): HyleButtonDecision {
    val field = style == HyleButtonStyle.FIELD
    if (!enabled) {
        if (!field && !strongDisabled) {
            // CLASSIC keeps the pre-W1b shipped look: inset fill, textDisabled label, no glyph of
            // its own, and the hairline edge only where a secondary-style edge was always drawn.
            val edged = tone != HyleButtonTone.PRIMARY && tone != HyleButtonTone.TEXT
            return HyleButtonDecision(
                tickRole = null,
                fill = if (tone == HyleButtonTone.TEXT) HyleButtonFill.NONE else HyleButtonFill.INSET,
                borderStyle = if (edged) HyleButtonBorder.SOLID else HyleButtonBorder.NONE,
                borderLine = if (edged) HyleButtonLine.HAIRLINE else null,
                glyph = glyph,
                labelRole = HyleButtonLabelRole.DISABLED,
                focusRing = false,
            )
        }
        return HyleButtonDecision(
            tickRole = if (field) HyleFieldColorRole.GREY else null,
            fill = if (tone == HyleButtonTone.TEXT) HyleButtonFill.NONE else HyleButtonFill.INSET,
            borderStyle = HyleButtonBorder.DASHED,
            borderLine = HyleButtonLine.MID,
            glyph = HyleMark.UNAVAILABLE_BARRED_CIRCLE,
            labelRole = HyleButtonLabelRole.MID,
            focusRing = false,
        )
    }
    val pressedFill = if (pressed) HyleButtonFill.INSET else HyleButtonFill.RAISED
    return when (tone) {
        HyleButtonTone.PRIMARY -> if (field) HyleButtonDecision(
            tickRole = HyleFieldColorRole.VIOLET, fill = pressedFill, borderStyle = HyleButtonBorder.NONE, borderLine = null,
            glyph = glyph, labelRole = HyleButtonLabelRole.HIGH, focusRing = focused,
        ) else HyleButtonDecision(
            tickRole = null, fill = if (pressed) HyleButtonFill.ACCENT_PRESSED else HyleButtonFill.ACCENT,
            borderStyle = HyleButtonBorder.NONE, borderLine = null,
            glyph = glyph, labelRole = HyleButtonLabelRole.ON_ACCENT, focusRing = focused,
        )
        HyleButtonTone.SECONDARY -> HyleButtonDecision(
            tickRole = if (field) HyleFieldColorRole.GREY else null, fill = pressedFill,
            borderStyle = HyleButtonBorder.SOLID, borderLine = HyleButtonLine.HAIRLINE,
            glyph = glyph, labelRole = HyleButtonLabelRole.HIGH, focusRing = focused,
        )
        HyleButtonTone.TEXT -> HyleButtonDecision(
            tickRole = null, fill = if (pressed) HyleButtonFill.INSET else HyleButtonFill.NONE,
            borderStyle = HyleButtonBorder.NONE, borderLine = null,
            glyph = glyph, labelRole = HyleButtonLabelRole.HIGH, focusRing = focused,
        )
        HyleButtonTone.DANGER_OUTLINE -> HyleButtonDecision(
            tickRole = if (field) HyleFieldColorRole.RED else null,
            fill = if (pressed) HyleButtonFill.INSET else HyleButtonFill.NONE, // never a filled danger
            borderStyle = HyleButtonBorder.SOLID, borderLine = HyleButtonLine.DANGER,
            glyph = glyph, labelRole = HyleButtonLabelRole.DANGER, focusRing = focused,
        )
        HyleButtonTone.WATCHED_OUTLINE -> HyleButtonDecision(
            tickRole = if (field) HyleFieldColorRole.WATCHED else null,
            fill = if (pressed) HyleButtonFill.INSET else HyleButtonFill.NONE,
            borderStyle = HyleButtonBorder.SOLID, borderLine = HyleButtonLine.WATCHED,
            glyph = HyleMark.RING, labelRole = HyleButtonLabelRole.WATCHED, focusRing = focused,
        )
    }
}

/** The text shown on the button: a disabled button with a [disabledReason] says what blocks it. */
fun hyleButtonLabel(text: String, enabled: Boolean, disabledReason: String?): String =
    if (!enabled && !disabledReason.isNullOrBlank()) disabledReason else text

/** TalkBack state description: only a disabled button with a reason has one. */
fun hyleButtonStateDescription(enabled: Boolean, disabledReason: String?): String? =
    if (!enabled && !disabledReason.isNullOrBlank()) disabledReason else null
