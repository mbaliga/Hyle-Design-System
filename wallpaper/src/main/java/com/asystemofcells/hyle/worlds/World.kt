package com.asystemofcells.hyle.worlds

/**
 * One place. [id] is also the shader's file name in assets/worlds and the value kept in settings, so
 * it never changes once shipped; the order here is the order on the settings screen and may.
 */
enum class World(val id: String, val title: String, val line: String, val home: String) {
    BOWL("bowl", "Bowl", "A dome with one round of open sky", "bone"),
    HELIX("helix", "Helix", "A cage hung in a shaft, and a light far below", "violet"),
    TOWERS("towers", "Towers", "A curfew city with something parked above it", "dust"),
    ARCH("arch", "Arch", "A broken gate, and tall shapes on the far side", "dusk"),
    RUINS("ruins", "Ruins", "What it was built for is still standing there", "ember"),
    PLANET("planet", "Planet", "A field of markers under an endless eclipse", "alien"),
    SPIRAL("spiral", "Spiral", "Walls wound around a pit, and a light in the pit", "radium"),
    STRANDS("strands", "Strands", "Columns that hang and move like cloth", "violet"),
    TERRACES("terraces", "Terraces", "Black steps up to a door left open", "dust"),
    PILLARS("pillars", "Pillars", "A drowned hall with a lamp far off", "ember"),
    RIDGE("ridge", "Ridge", "One lantern, and the ribs of something huge", "nocturne"),
    ROWS("rows", "Rows", "Block after block, and an eye that keeps turning", "ember"),
    COIL("coil", "Coil", "A tower whose top nobody has seen", "dusk"),
    APERTURE("aperture", "Aperture", "Door after door, and somebody standing there", "alien"),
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
