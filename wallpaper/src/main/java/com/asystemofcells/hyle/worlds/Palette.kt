package com.asystemofcells.hyle.worlds

import com.asystemofcells.hyle.tokens.HyleTokens
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Stone, smog and light: the material, the air and what shines through it. Three separate colours are
 * what keeps a form readable against its own atmosphere. Colours are opaque 0xFFRRGGBB.
 *
 * [glow] is the strength of the light and [haze] the thickness of the air.
 */
data class Palette(
    val id: String,
    val title: String,
    val stone: Int,
    val smog: Int,
    val light: Int,
    val glow: Float = 1f,
    val haze: Float = 0.5f,
) {
    companion object {
        const val CUSTOM = "custom"

        /** The world's own colours ([World.home]). */
        const val OWN = "own"

        private val T = HyleTokens.Color
        private val stoneToken = opaque(T.colorPaletteMaterialStone)

        /** The ground every world fades to: the design system's own near-black. */
        val GROUND: Int = opaque(T.colorPaletteFieldNear)

        /**
         * A palette grown from one brand accent, so a change to the shared token changes the world:
         * the smog is the accent dimmed, the light is the accent halfway to white, the stone picks up a tint.
         */
        fun fromAccent(id: String, title: String, accent: Int, haze: Float = 0.5f) = Palette(
            id, title,
            stone = blend(stoneToken, accent, 0.18f),
            smog = blend(0xFF000000.toInt(), blend(accent, 0xFF808080.toInt(), 0.08f), 0.56f),
            light = blend(accent, 0xFFFFFFFF.toInt(), 0.5f),
            haze = haze,
        )

        val ALL: List<Palette> = listOf(
            Palette("ember", "Ember", stoneToken, blend(opaque(T.colorPaletteMaterialSmog), 0xFFB0552F.toInt(), 0.25f), opaque(T.colorPaletteMaterialLight)),
            Palette("dust", "Dust", 0xFF8F8578.toInt(), 0xFFD98A4E.toInt(), 0xFFFFD9AE.toInt(), glow = 0.9f, haze = 0.62f),
            fromAccent("violet", "Violet", opaque(T.colorPaletteAccentViolet)),
            fromAccent("radium", "Radium", opaque(T.colorPaletteProvenanceNative), haze = 0.4f),
            fromAccent("alien", "Alien", opaque(T.colorPaletteProvenanceCloud)),
            Palette("dusk", "Dusk", 0xFFC9BFD0.toInt(), 0xFF8C9CC4.toInt(), 0xFFFFE9EE.toInt(), haze = 0.62f),
            Palette("bone", "Bone", 0xFFA8A49C.toInt(), 0xFF6E6A66.toInt(), 0xFFFFF3E2.toInt(), haze = 0.45f),
            Palette("nocturne", "Nocturne", 0xFF4A4A50.toInt(), 0xFF232A44.toInt(), 0xFFE8E2D4.toInt(), haze = 0.45f),
        )

        fun byId(id: String?): Palette? = ALL.firstOrNull { it.id == id }
        fun homeOf(world: World): Palette = byId(world.home) ?: ALL.first()

        /** Names used before December 2026. */
        fun byOldName(name: String?): String? = when (name) {
            "Stone" -> "ember"
            "Hyle" -> "violet"
            "Nocturne" -> "nocturne"
            "Abyss" -> "alien"
            "Blade Runner" -> "dust"
            "Gris" -> "dusk"
            else -> null
        }
    }
}

internal fun opaque(argb: Long): Int = (argb or 0xFF000000L).toInt()

/** sRGB blend of two opaque colours. */
internal fun blend(a: Int, b: Int, k: Float): Int {
    fun ch(s: Int): Int {
        val x = (a ushr s) and 0xFF; val y = (b ushr s) and 0xFF
        return (x + (y - x) * k).roundToInt().coerceIn(0, 255)
    }
    return (0xFF shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
}

/** Opaque colour to linear light, which is what the shaders work in. */
internal fun linear(argb: Int): FloatArray {
    fun ch(s: Int): Float {
        val c = ((argb ushr s) and 0xFF) / 255f
        return if (c <= 0.04045f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)
    }
    return floatArrayOf(ch(16), ch(8), ch(0))
}
