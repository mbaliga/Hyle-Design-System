package com.asystemofcells.hyle.component

/** Modifier key state: OFF, STICKY (armed for the next key), LOCKED (stays on). */
enum class HyleKeyModifierState { OFF, STICKY, LOCKED }

/**
 * Pure modifier-key state machine (plan B10). Hyle only decides the state; the bytes sent to a pty
 * (`KeyEncoder`) stay in core. Taps: OFF to STICKY; STICKY to OFF (disarm); LOCKED to OFF. Double
 * tap: OFF or STICKY to LOCKED; LOCKED to OFF. A STICKY modifier is consumed by the next
 * non-modifier key.
 */
object HyleModifierMachine {
    fun onTap(s: HyleKeyModifierState): HyleKeyModifierState = when (s) {
        HyleKeyModifierState.OFF -> HyleKeyModifierState.STICKY
        HyleKeyModifierState.STICKY -> HyleKeyModifierState.OFF
        HyleKeyModifierState.LOCKED -> HyleKeyModifierState.OFF
    }

    fun onDoubleTap(s: HyleKeyModifierState): HyleKeyModifierState = when (s) {
        HyleKeyModifierState.OFF, HyleKeyModifierState.STICKY -> HyleKeyModifierState.LOCKED
        HyleKeyModifierState.LOCKED -> HyleKeyModifierState.OFF
    }

    /** State after a NON-modifier key was sent: STICKY is spent, the others stay. */
    fun afterKey(s: HyleKeyModifierState): HyleKeyModifierState =
        if (s == HyleKeyModifierState.STICKY) HyleKeyModifierState.OFF else s

    /** True when the modifier applies to the key being sent now (STICKY or LOCKED). */
    fun isActive(s: HyleKeyModifierState): Boolean = s != HyleKeyModifierState.OFF

    /** Spoken state ("armed for next key", "locked on"); null for OFF. */
    fun stateDescription(s: HyleKeyModifierState): String? = when (s) {
        HyleKeyModifierState.OFF -> null
        HyleKeyModifierState.STICKY -> "armed for next key"
        HyleKeyModifierState.LOCKED -> "locked on"
    }

    /** Caption words drawn on the key (never colour alone): NEXT for STICKY, LOCK for LOCKED. */
    fun caption(s: HyleKeyModifierState): String? = when (s) {
        HyleKeyModifierState.OFF -> null
        HyleKeyModifierState.STICKY -> "NEXT"
        HyleKeyModifierState.LOCKED -> "LOCK"
    }

    /** Whether two taps [prevTapMs] and [nowMs] apart make a double tap. */
    fun isDoubleTap(prevTapMs: Long?, nowMs: Long, windowMs: Long = DOUBLE_TAP_MS): Boolean =
        prevTapMs != null && nowMs - prevTapMs in 0..windowMs

    const val DOUBLE_TAP_MS = 300L
}

/** The control byte for Ctrl + [c], or null when the chord has none. Standard terminal rules. */
fun ctrlByte(c: Char): Int? = when {
    c in 'a'..'z' -> c.code - 'a'.code + 1
    c in 'A'..'Z' -> c.code - 'A'.code + 1
    c in '['..'_' -> c.code - '@'.code    // [ \ ] ^ _ -> 27..31
    c == '@' || c == ' ' -> 0
    c == '?' -> 0x7F
    else -> null
}

/**
 * Hold-to-repeat timing with an injected clock, so it is JVM-testable. [start] on press,
 * [poll] returns how many repeats are due since the last poll (the first fires after
 * [initialDelayMs], then one per [intervalMs]), [stop] on release.
 */
class RepeatTimer(
    private val clock: () -> Long,
    val initialDelayMs: Long = 400,
    val intervalMs: Long = 60,
) {
    private var startedAt: Long? = null
    private var delivered = 0

    fun start() { startedAt = clock(); delivered = 0 }
    fun stop() { startedAt = null; delivered = 0 }
    val running: Boolean get() = startedAt != null

    /** Total repeats due at [heldMs] of holding. */
    fun dueAt(heldMs: Long): Int =
        if (heldMs < initialDelayMs) 0 else (1 + (heldMs - initialDelayMs) / intervalMs).toInt()

    /** Repeats newly due since the previous poll (0 when not running). */
    fun poll(): Int {
        val s = startedAt ?: return 0
        val total = dueAt(clock() - s)
        val fresh = total - delivered
        delivered = total
        return fresh
    }
}

/** Layout rules for a row of soft keys. */
object HyleKeyRowLogic {
    const val KEY_DP = 48f

    /** Do [keyCount] keys at [keyDp] (+ [gapDp] between) fit in [widthDp]? 16 keys at 48 dp need 768 dp. */
    fun fitsInRow(widthDp: Float, keyCount: Int, keyDp: Float = KEY_DP, gapDp: Float = 0f): Boolean {
        if (keyCount <= 0) return true
        return keyCount * keyDp + (keyCount - 1) * gapDp <= widthDp
    }

    /** The row hides while a hardware keyboard is attached, unless the user revealed it. */
    fun shouldShowKeyRow(hardwareKeyboard: Boolean, userRevealed: Boolean): Boolean =
        !hardwareKeyboard || userRevealed

    /** Spoken label of a key: the name, plus the modifier state when armed ("Control, armed for next key"). */
    fun keyDescription(name: String, state: HyleKeyModifierState?): String {
        val d = state?.let { HyleModifierMachine.stateDescription(it) }
        return if (d == null) name else "$name, $d"
    }
}
