package com.asystemofcells.hyle.cells

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.theme.LocalHyleRoles

/** Which spent-light colour a glow uses. Glow is NEVER the only channel: a glyph and a word always accompany it. */
enum class HyleGlowKind { ACCENT, CLOUD, WARNING }

/**
 * Pure glow table and geometry (plan A4). Alphas are the designs' figures. The glow is a
 * stack of translucent layers, not a blur: no RenderEffect, no shader, works on minSdk 31.
 *
 * Rule (documented, not testable): never glow idle chrome. Glyph glow 4 to 6 dp, lit control
 * 8 to 16 dp, still.
 */
object HyleGlowSpec {
    const val MIN_RADIUS_DP = 0f
    const val MAX_RADIUS_DP = 16f
    const val LAYERS = 6

    /** Glow alpha for [kind] in the dark (true) or light (false) theme. */
    fun alpha(kind: HyleGlowKind, dark: Boolean): Float = when (kind) {
        HyleGlowKind.ACCENT -> if (dark) 0.50f else 0.34f
        HyleGlowKind.CLOUD -> if (dark) 0.45f else 0.34f
        HyleGlowKind.WARNING -> if (dark) 0.50f else 0.32f
    }

    fun clampRadius(dp: Float): Float =
        if (dp.isNaN()) MIN_RADIUS_DP else dp.coerceIn(MIN_RADIUS_DP, MAX_RADIUS_DP)

    /**
     * Per-layer alpha multipliers, innermost first: quadratic falloff, strictly decreasing,
     * all within (0, 1]. Each layer is drawn at `base * multiplier * layerShare`, so the
     * brightest point never exceeds [baseAlpha].
     */
    fun layerAlphas(baseAlpha: Float, layers: Int = LAYERS): List<Float> {
        if (layers <= 0) return emptyList()
        val raw = List(layers) { i -> val t = 1f - i.toFloat() / layers; t * t }
        val sum = raw.sum()
        // Layers overlap towards the control; scale so the innermost total is about baseAlpha.
        return raw.map { (baseAlpha * it / sum * 2.2f).coerceIn(0f, baseAlpha) }
    }

    /** Outward expansion (dp) of layer [index] of [layers] for a glow of [radiusDp]. */
    fun layerExpansion(radiusDp: Float, index: Int, layers: Int = LAYERS): Float =
        clampRadius(radiusDp) * (index + 1).toFloat() / layers
}

/** Status pulse (RUNNING). Separate signal from the ambient `Pulse.WATCHED` breath: do not merge. */
object HyleStatusPulse {
    const val MIN_ALPHA = 0.72f
    const val MAX_ALPHA = 1.0f
    const val PERIOD_MS = 2400

    /** The two alpha end-points; reduced motion collapses to a static 1.0. */
    fun range(reducedMotion: Boolean): ClosedFloatingPointRange<Float> =
        if (reducedMotion) MAX_ALPHA..MAX_ALPHA else MIN_ALPHA..MAX_ALPHA
}

/** App-provided reduced-motion flag. [systemAnimationsOff] is OR-ed in by [hyleStatusPulse]. */
val LocalHyleReducedMotion = compositionLocalOf { false }

/** True when the system animator duration scale is 0 (Settings, Accessibility, remove animations). */
@Composable
fun systemAnimationsOff(): Boolean {
    val ctx = LocalContext.current
    return try {
        Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    } catch (_: Throwable) {
        false
    }
}

/**
 * Spent-light glow behind a control or glyph. Purely visual: it never carries meaning alone.
 * Needs a device look (OLED appearance, cost): NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun Modifier.hyleGlow(kind: HyleGlowKind, radius: Dp, enabled: Boolean = true): Modifier {
    if (!enabled || HyleGlowSpec.clampRadius(radius.value) <= 0f) return this
    val colour = LocalHyleRoles.current.glow(kind)
    return this.drawBehind {
        val base = colour.alpha
        val alphas = HyleGlowSpec.layerAlphas(base)
        // Draw outermost first so inner layers sit on top.
        for (i in alphas.indices.reversed()) {
            val e = HyleGlowSpec.layerExpansion(radius.value, i).dp.toPx()
            drawRoundRect(
                color = colour.copy(alpha = alphas[i]),
                topLeft = Offset(-e, -e),
                size = Size(size.width + 2 * e, size.height + 2 * e),
                cornerRadius = CornerRadius(e + 2.dp.toPx()),
            )
        }
    }
}

/** RUNNING status pulse: 0.72 to 1.0 over 2400 ms; static 1.0 under reduced motion. */
@Composable
fun Modifier.hyleStatusPulse(
    reducedMotion: Boolean = LocalHyleReducedMotion.current || systemAnimationsOff(),
): Modifier {
    if (reducedMotion) return this
    val transition = rememberInfiniteTransition(label = "hyleStatusPulse")
    val a by transition.animateFloat(
        initialValue = HyleStatusPulse.MIN_ALPHA,
        targetValue = HyleStatusPulse.MAX_ALPHA,
        animationSpec = infiniteRepeatable(
            animation = tween(HyleStatusPulse.PERIOD_MS / 2, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hyleStatusPulseAlpha",
    )
    return this.alpha(a)
}
