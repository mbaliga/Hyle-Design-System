package com.asystemofcells.hyle.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** What a theme sets beside its colours, and the few roles that [HyleColors] has no name for. */
@Immutable
data class HyleBody(
    val organism: String = "hyle",
    /** How far seams lean: 0 straight, 0.55 Hyle's own. */
    val lean: Double = HyleSpecies.GLASS.lean,
    /** 3 the whole field, 2 a loop, 1 one transition, 0 still. */
    val moves: Int = HyleSpecies.GLASS.moves,
    val height: Dp = 48.dp,
    /** Null until a theme is worn; then the top of a cell's own light, the third ink, and the accent in words. */
    val pressed: Color? = null,
    val ink3: Color? = null,
    val accentInk: Color? = null,
)

val LocalHyleBody = compositionLocalOf { HyleBody() }

/** A theme, ready for a screen in one light. */
@Immutable
data class HyleWorn(val colors: HyleColors, val roles: HyleRoles, val body: HyleBody)

private fun colour(h: String): Color {
    val v = h.removePrefix("#").toLong(16)
    return if (h.length == 9) Color(((v and 0xff) shl 24) or (v shr 8)) else Color(0xFF000000 or v)
}

/** The colours apps already read, in this theme. Hyle's own theme gives exactly [darkHyleColors] and [lightHyleColors]. */
fun HyleVerdict.Grown.wear(dark: Boolean): HyleWorn {
    val r = (if (dark) this.dark else light).mapValues { colour(it.value) }
    fun c(k: String) = r.getValue(k)
    // A species with no light ground stays dark, whatever the phone says.
    val night = dark || !theme.species.bothGrounds
    val body = HyleBody(theme.organism, theme.species.lean, theme.species.moves, maxOf(theme.size, 48).dp, c("pressed"), c("ink-3"), c("accent-ink"))
    if (theme.accent == HyleTheme.HYLE.accent && theme.matter == null && theme.species == HyleSpecies.GLASS) {
        return HyleWorn(if (dark) darkHyleColors() else lightHyleColors(), if (dark) darkHyleRoles() else lightHyleRoles(), body)
    }
    val ground = if (night) c("ground") else c("pane")
    val ink = c("ink").compositeOver(ground)
    // On a light ground the fill is the accent in words, as in Hyle's own light set.
    val fill = if (night) c("accent") else c("accent-ink")
    val ramp = deriveRamp(fill, night)
    val colors = HyleColors(
        ink = ground, raised = if (night) c("pane") else c("ground"), inset = c("control"),
        outline = c("line"), hairline = ink.copy(alpha = 0.14f),
        textHigh = ink, textMid = c("ink-2").compositeOver(ground), textDisabled = ink.copy(alpha = 0.32f).compositeOver(ground),
        violet = fill, violetHover = if (night) c("accent-lit") else ramp.hover, violetPressed = if (night) c("accent-shade") else ramp.pressed,
        violetDim = ramp.dim, onViolet = if (night) c("on-accent") else onColorFor(fill),
        success = if (night) Success else c("ok-ink"), warning = if (night) Warning else c("signal-ink"), error = if (night) ErrorRed else c("signal-ink"),
        cyan = if (night) Cyan else c("cloud-ink"),
    )
    val own = if (night) darkHyleRoles() else lightHyleRoles()
    val roles = own.copy(
        inkMid = c("ink-2"), controlEdge = c("edge"), surface3 = c("control"), dangerText = c("signal-ink"), warningText = c("signal-ink"),
        successText = c("ok-ink"), nativeText = c("local-ink"), cloudText = c("cloud-ink"),
        selectionFill = if (night) c("accent-lit") else fill.copy(alpha = 0.30f), selectionInk = if (night) c("on-accent") else ink,
        findHit = fill.copy(alpha = own.findHit.alpha), glowAccent = fill.copy(alpha = own.glowAccent.alpha),
    )
    return HyleWorn(colors, roles, body)
}

/**
 * Everything inside wears [theme]. Nest it to give one part of a screen a theme of its own. Fonts are the app's to set,
 * from the theme's `face`.
 */
@Composable
fun HyleWear(theme: HyleVerdict.Grown, dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val worn = remember(theme, dark) { theme.wear(dark) }
    CompositionLocalProvider(LocalHyleColors provides worn.colors, LocalHyleRoles provides worn.roles, LocalHyleBody provides worn.body, content = content)
}
