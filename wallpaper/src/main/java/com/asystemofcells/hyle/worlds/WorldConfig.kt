package com.asystemofcells.hyle.worlds

import android.content.Context
import android.content.SharedPreferences

/** What the world does while the home screen is showing. */
enum class Motion(val title: String) {
    /** One sharp picture. The graphics chip works for about a second, then not at all. */
    STILL("Still"),

    /** Drifts when the screen is shown or swiped, eases to a stop, then rests. */
    CALM("Calm"),

    /** Keeps drifting for as long as the home screen is in view. */
    DRIFT("Always"),
}

/**
 * How much of the picture is drawn fresh each frame while it moves. Every level comes to rest on the
 * same sharp still, so this only trades battery for crispness in motion.
 */
enum class Detail(val title: String, val scale: Float, val fps: Int, val steps: Int, val shade: Boolean) {
    LIGHT("Light", 0.30f, 15, 64, true),
    BALANCED("Balanced", 0.42f, 20, 80, true),
    FINE("Fine", 0.60f, 30, 96, true),
}

data class WorldConfig(
    val world: World = World.ARCH,
    /** [Palette.OWN], [Palette.CUSTOM] or a palette id. */
    val paletteId: String = Palette.OWN,
    val custom: Palette = Palette.ALL.first().copy(id = Palette.CUSTOM, title = "Custom"),
    val motion: Motion = Motion.CALM,
    val detail: Detail = Detail.BALANCED,
    /** 0..1, half is the pace the worlds were composed at. */
    val pace: Float = 0.5f,
    val followSwipes: Boolean = true,
    val dimForIcons: Boolean = false,
) {
    val palette: Palette
        get() = when (paletteId) {
            Palette.OWN -> Palette.homeOf(world)
            Palette.CUSTOM -> custom
            else -> Palette.byId(paletteId) ?: Palette.homeOf(world)
        }

    companion object {
        const val PREFS = "hyle_worlds"

        fun prefs(ctx: Context): SharedPreferences = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        private inline fun <reified E : Enum<E>> SharedPreferences.enum(key: String, default: E): E {
            val name = runCatching { getString(key, null) }.getOrNull() ?: return default
            return enumValues<E>().firstOrNull { it.name == name } ?: default
        }

        fun load(ctx: Context): WorldConfig {
            val p = prefs(ctx)
            val d = WorldConfig()
            val world = p.getString("world", null)?.let(World::byId)
                ?: runCatching { World.byOldIndex(p.getInt("scene", -1)) }.getOrNull()
                ?: d.world
            val palette = p.getString("palette_id", null)
                ?: Palette.byOldName(runCatching { p.getString("palette", null) }.getOrNull())
                ?: d.paletteId
            return WorldConfig(
                world = world,
                paletteId = palette,
                custom = d.custom.copy(
                    stone = p.getInt("c_stone", d.custom.stone),
                    smog = p.getInt("c_smog", d.custom.smog),
                    light = p.getInt("c_light", d.custom.light),
                ),
                motion = p.enum("motion", d.motion),
                detail = p.enum("detail", d.detail),
                pace = p.getFloat("pace", d.pace).coerceIn(0f, 1f),
                followSwipes = p.getBoolean("swipes", d.followSwipes),
                dimForIcons = p.getBoolean("dim", d.dimForIcons),
            )
        }

        fun save(ctx: Context, c: WorldConfig) {
            prefs(ctx).edit()
                .putString("world", c.world.id)
                .putString("palette_id", c.paletteId)
                .putInt("c_stone", c.custom.stone)
                .putInt("c_smog", c.custom.smog)
                .putInt("c_light", c.custom.light)
                .putString("motion", c.motion.name)
                .putString("detail", c.detail.name)
                .putFloat("pace", c.pace)
                .putBoolean("swipes", c.followSwipes)
                .putBoolean("dim", c.dimForIcons)
                .apply()
        }
    }
}
