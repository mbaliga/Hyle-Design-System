package com.asystemofcells.hyle.worlds

/**
 * One place. [id] is also the shader's file name in assets/worlds and the value kept in settings, so
 * it never changes once shipped; the order here is the order on the settings screen and may.
 */
enum class World(val id: String, val title: String, val line: String, val home: String) {
    BOWL("bowl", "Bowl", "A dome with one round of open sky", "bone"),
    HELIX("helix", "Helix", "A ramp winding down to a pool of light", "violet"),
    TOWERS("towers", "Towers", "An avenue too tall to see the top of", "dust"),
    ARCH("arch", "Arch", "Half a ring, and still water for the rest", "dusk"),
    RUINS("ruins", "Ruins", "A colonnade going under the sand", "ember"),
    PLANET("planet", "Planet", "A ringed world resting on the horizon", "alien"),
    SPIRAL("spiral", "Spiral", "A walled path wound around a light", "radium"),
    STRANDS("strands", "Strands", "Columns that hang and move like cloth", "violet"),
    TERRACES("terraces", "Terraces", "Flooded steps, each holding some sky", "dust"),
    PILLARS("pillars", "Pillars", "A drowned hall with a lamp far off", "ember"),
    RIDGE("ridge", "Ridge", "Night dunes, a moon, one lantern", "nocturne"),
    ROWS("rows", "Rows", "Long walls with embers between them", "ember"),
    COIL("coil", "Coil", "A tower with one road to the top", "dusk"),
    APERTURE("aperture", "Aperture", "Frame behind frame, toward an opening", "alien"),
    ;

    companion object {
        fun byId(id: String?): World = entries.firstOrNull { it.id == id } ?: ARCH

        /** Settings written before December 2026 kept the world as a number. */
        fun byOldIndex(i: Int): World? = OLD.getOrNull(i)
        private val OLD = listOf(
            BOWL, HELIX, TOWERS, ARCH, RUINS, PLANET,
            SPIRAL, STRANDS, TERRACES, PILLARS, RIDGE, ROWS, COIL, APERTURE,
        )
    }
}
