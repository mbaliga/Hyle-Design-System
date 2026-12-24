package com.asystemofcells.hyle.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Themes on Android against the web, colour for colour. The file comes from scripts/build-vectors.mjs. */
class HyleThemeTest {

    private val rows = checkNotNull(javaClass.classLoader!!.getResourceAsStream("hyle-vectors.tsv")).bufferedReader(Charsets.UTF_8)
        .readLines().map { it.split('\t') }.filter { it[0] == "theme" }

    @Test fun `every theme grows into the same colours as on the web`() {
        assertTrue(rows.size >= 14)
        for ((_, species, accent, matter, want, why) in rows.map { Row(it) }) {
            val v = HyleTheme("T", HyleSpecies.valueOf(species.uppercase()), accent, matter.takeIf { it != "-" }).grow()
            when (v) {
                is HyleVerdict.Refused -> assertEquals("$accent on $species", want, "no:${v.problems[0]}")
                is HyleVerdict.Grown -> {
                    fun flat(m: Map<String, String>) = m.entries.map { "${it.key}=${it.value}" }.sorted()
                    val (dark, light) = want.split(';').map { it.split(',').sorted() }
                    assertEquals("$accent on $species, dark", dark, flat(v.dark))
                    assertEquals("$accent on $species, light", light, flat(v.light))
                    assertEquals(why, v.changes.joinToString(";") { "${it.what}|${it.to}|${it.why}" }.ifEmpty { "-" })
                }
            }
        }
    }

    private class Row(val c: List<String>) { operator fun component1() = c[0]; operator fun component2() = c[1]; operator fun component3() = c[2]; operator fun component4() = c[3]; operator fun component5() = c[4]; operator fun component6() = c[5] }

    @Test fun `a theme file is read as it is written on the web`() {
        val v = HyleTheme.read("""{ "name": "Loam", "species": "paper", "accent": "#742253", "matter": "#b98a4e", "size": 56, "face": "Palatino, Georgia, serif", "organism": "loam" }""")
        val t = (v as HyleVerdict.Grown).theme
        assertEquals(HyleTheme("Loam", HyleSpecies.PAPER, "#742253", "#b98a4e", 56, "Palatino, Georgia, serif", "loam"), t)
    }

    @Test fun `a broken file is refused in plain words`() {
        fun says(json: String) = (HyleTheme.read(json) as HyleVerdict.Refused).problems.joinToString()
        assertTrue(says("nonsense").startsWith("file"))
        assertTrue(says("""{"name":"A","species":"wood","accent":"#8e7bff"}""").startsWith("species"))
        assertTrue(says("""{"name":"A","species":"glass","accent":"violet"}""").startsWith("accent"))
        assertTrue(says("""{"name":"A","species":"glass","accent":"#8e7bff","size":12}""").startsWith("size"))
        assertTrue(says("""{"name":"A","species":"glass","accent":"#ffffff"}""").startsWith("accent: cannot be told from"))
    }
}
