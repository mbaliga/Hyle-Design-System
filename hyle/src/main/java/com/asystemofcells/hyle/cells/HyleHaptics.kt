package com.asystemofcells.hyle.cells

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.VibrationEffect
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * Touch feedback, one vocabulary so it isn't re-invented per screen. minSdk 31 covers every
 * constant used here (CONFIRM/REJECT/GESTURE_END landed in API 30). Render/gesture behaviour is
 * owner-verified on device (CI never launches the app).
 */
class HyleHaptics internal constructor(private val view: View) {
    /** A control was pressed (button, chip, swatch). */
    fun tap() = view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)

    /** An action completed successfully (download finished, commit landed). */
    fun confirm() = view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)

    /** An action failed or was refused. */
    fun reject() = view.performHapticFeedback(HapticFeedbackConstants.REJECT)

    /** A drag settled into place (a spatial room parked, a slider/color-picker thumb released). */
    fun settle() = view.performHapticFeedback(HapticFeedbackConstants.GESTURE_END)

    /**
     * One event of the shared vocabulary ([HyleEvent], from voice/hyle.registry.json). Plays the
     * exact pattern when the app holds VIBRATE, the phone's touch feedback is on and the motor
     * has the primitives; otherwise the nearest system effect. This module does not ask for the
     * permission: an app that wants the full pattern declares it. NDV: felt on no device yet.
     */
    @SuppressLint("MissingPermission")
    fun play(event: HyleEvent) {
        val ctx = view.context
        val allowed = ctx.checkSelfPermission(Manifest.permission.VIBRATE) == PackageManager.PERMISSION_GRANTED
        val vibrator = if (allowed && view.isHapticFeedbackEnabled) ctx.getSystemService(VibratorManager::class.java)?.defaultVibrator else null
        val ids = event.steps.map { it.primitive.androidId }.toIntArray()
        if (vibrator != null && vibrator.areAllPrimitivesSupported(*ids)) {
            val c = VibrationEffect.startComposition()
            event.steps.forEach { c.addPrimitive(it.primitive.androidId, it.scale, it.delayMs) }
            vibrator.vibrate(c.compose())
        } else {
            view.performHapticFeedback(event.fallback)
        }
    }
}

internal val HyleTouch.androidId: Int
    get() = when (this) {
        HyleTouch.CLICK -> VibrationEffect.Composition.PRIMITIVE_CLICK
        HyleTouch.TICK -> VibrationEffect.Composition.PRIMITIVE_TICK
        HyleTouch.LOW_TICK -> VibrationEffect.Composition.PRIMITIVE_LOW_TICK
        HyleTouch.THUD -> VibrationEffect.Composition.PRIMITIVE_THUD
        HyleTouch.QUICK_RISE -> VibrationEffect.Composition.PRIMITIVE_QUICK_RISE
        HyleTouch.QUICK_FALL -> VibrationEffect.Composition.PRIMITIVE_QUICK_FALL
    }

internal val HyleEvent.fallback: Int
    get() = when (this) {
        HyleEvent.DONE, HyleEvent.COMMIT, HyleEvent.TOGGLE_ON -> HapticFeedbackConstants.CONFIRM
        HyleEvent.FAILED, HyleEvent.NEEDS_YOU, HyleEvent.LIMIT -> HapticFeedbackConstants.REJECT
        HyleEvent.DETENT -> HapticFeedbackConstants.CLOCK_TICK
        else -> HapticFeedbackConstants.CONTEXT_CLICK
    }

@Composable
fun rememberHyleHaptics(): HyleHaptics {
    val view = LocalView.current
    return remember(view) { HyleHaptics(view) }
}
