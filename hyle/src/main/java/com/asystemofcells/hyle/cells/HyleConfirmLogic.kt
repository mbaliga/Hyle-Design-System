package com.asystemofcells.hyle.cells

/**
 * Pure logic of [HyleConfirmDialog] (plan C6). No Compose or Android types, so every rule is
 * JVM-tested (`HyleConfirmPlanTest`).
 *
 * One anatomy for every confirmation on every surface: the SAFE answer is first, filled, holds
 * the initial focus and is what Back / Esc means; an optional NEUTRAL answer follows; the RISKY
 * answer is last, outlined (never filled), carries a glyph, and names its object. Stacked full
 * width on phones; side by side only when docked.
 */
enum class HyleConfirmRole { SAFE, NEUTRAL, RISKY }

enum class HyleConfirmLayout { STACKED, SIDE_BY_SIDE }

/** [label] is the visible text; [spoken] the TalkBack text (defaults to the label). */
data class HyleConfirmAction(val label: String, val spoken: String = label)

enum class HyleConfirmGateKind { TICK, TYPED }

/**
 * A condition that keeps the RISKY action disabled until met. TICK = a [HyleCheckbox] with [label];
 * TYPED = a [HyleTypedConfirmField] where the person types [expected] (exact match after trim,
 * owner question Q5 safe default); [label] is the field's label.
 */
data class HyleConfirmGate(
    val label: String,
    val kind: HyleConfirmGateKind,
    val expected: String? = null,
)

/**
 * [riskyTone] must be [HyleButtonTone.DANGER_OUTLINE] (destroys something) or
 * [HyleButtonTone.WATCHED_OUTLINE] (sends something off the device); anything else is a bug and fails fast.
 */
data class HyleConfirmSpec(
    val title: String,
    val body: String,
    val safe: HyleConfirmAction,
    val risky: HyleConfirmAction,
    val riskyTone: HyleButtonTone,
    val facts: List<String> = emptyList(),
    val neutral: HyleConfirmAction? = null,
    val gate: HyleConfirmGate? = null,
)

/** One button of the dialog, fully decided. */
data class HyleConfirmButtonPlan(
    val role: HyleConfirmRole,
    val label: String,
    val spoken: String,
    val tone: HyleButtonTone,
    /** Forced glyph (RING for watched, a danger glyph for danger), else null. */
    val glyph: HyleMark?,
    val enabled: Boolean,
    /** Shown instead of the label while disabled (says what blocks it), else null. */
    val disabledReason: String?,
    val initialFocus: Boolean,
)

data class HyleConfirmPlan(
    /** Display order: safe, neutral (if any), risky. */
    val buttons: List<HyleConfirmButtonPlan>,
    val layout: HyleConfirmLayout,
    /** What Back / Esc / tapping the ground does. Always the safe answer. */
    val dismissMapsTo: HyleConfirmRole = HyleConfirmRole.SAFE,
)

/** The glyph a danger-outline risky button carries (the danger-role "needs care" bolt). */
val HYLE_DANGER_GLYPH: HyleMark = HyleMark.CONFLICT_BOLT

/** Problem with an action label, or null. Blank and a bare "OK" say nothing about the consequence. */
fun confirmLabelProblem(label: String): String? = when {
    label.isBlank() -> "blank label"
    label.trim().equals("OK", ignoreCase = true) -> "label 'OK' does not name the action"
    else -> null
}

/** Problems with a spec (empty = fine). Pure; [planHyleConfirm] turns them into a fail-fast `require`. */
fun confirmSpecProblems(spec: HyleConfirmSpec): List<String> {
    val out = mutableListOf<String>()
    if (spec.title.isBlank()) out += "blank title"
    if (spec.body.isBlank()) out += "blank body"
    confirmLabelProblem(spec.safe.label)?.let { out += "safe: $it" }
    confirmLabelProblem(spec.risky.label)?.let { out += "risky: $it" }
    spec.neutral?.let { n -> confirmLabelProblem(n.label)?.let { out += "neutral: $it" } }
    if (spec.riskyTone != HyleButtonTone.DANGER_OUTLINE && spec.riskyTone != HyleButtonTone.WATCHED_OUTLINE) {
        out += "riskyTone must be DANGER_OUTLINE or WATCHED_OUTLINE, was ${spec.riskyTone}"
    }
    val g = spec.gate
    if (g != null) {
        if (g.label.isBlank()) out += "blank gate label"
        if (g.kind == HyleConfirmGateKind.TYPED && g.expected.isNullOrEmpty()) out += "TYPED gate needs a non-empty expected phrase"
        if (g.kind == HyleConfirmGateKind.TICK && g.expected != null) out += "TICK gate takes no expected phrase"
    }
    return out
}

/** Text shown on the risky button while its gate is open. */
fun confirmGateReason(gate: HyleConfirmGate): String = when (gate.kind) {
    HyleConfirmGateKind.TICK -> "Tick the box first"
    HyleConfirmGateKind.TYPED -> "Type the name first"
}

/**
 * Decide the dialog. [gateSatisfied] is ignored when the spec has no gate. [docked] picks the
 * side-by-side layout; the safe answer stays first either way. Throws [IllegalArgumentException]
 * for a spec with [confirmSpecProblems].
 */
fun planHyleConfirm(spec: HyleConfirmSpec, gateSatisfied: Boolean, docked: Boolean): HyleConfirmPlan {
    val problems = confirmSpecProblems(spec)
    require(problems.isEmpty()) { "invalid HyleConfirmSpec: " + problems.joinToString("; ") }
    val open = spec.gate != null && !gateSatisfied
    val buttons = buildList {
        add(
            HyleConfirmButtonPlan(
                HyleConfirmRole.SAFE, spec.safe.label, spec.safe.spoken, HyleButtonTone.PRIMARY,
                glyph = null, enabled = true, disabledReason = null, initialFocus = true,
            ),
        )
        spec.neutral?.let {
            add(
                HyleConfirmButtonPlan(
                    HyleConfirmRole.NEUTRAL, it.label, it.spoken, HyleButtonTone.SECONDARY,
                    glyph = null, enabled = true, disabledReason = null, initialFocus = false,
                ),
            )
        }
        add(
            HyleConfirmButtonPlan(
                HyleConfirmRole.RISKY, spec.risky.label, spec.risky.spoken, spec.riskyTone,
                glyph = if (spec.riskyTone == HyleButtonTone.WATCHED_OUTLINE) HyleMark.RING else HYLE_DANGER_GLYPH,
                enabled = !open,
                disabledReason = if (open) confirmGateReason(spec.gate!!) else null,
                initialFocus = false,
            ),
        )
    }
    return HyleConfirmPlan(buttons, if (docked) HyleConfirmLayout.SIDE_BY_SIDE else HyleConfirmLayout.STACKED)
}
