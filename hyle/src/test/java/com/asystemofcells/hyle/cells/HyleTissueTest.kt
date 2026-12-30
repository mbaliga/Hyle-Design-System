package com.asystemofcells.hyle.cells

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Android shapes against the web ones, point for point. The file comes from scripts/build-vectors.mjs. */
class HyleTissueTest {

    private val rows: List<List<String>> by lazy {
        checkNotNull(javaClass.classLoader!!.getResourceAsStream("hyle-vectors.tsv")) { "hyle-vectors.tsv is missing" }
            .bufferedReader(Charsets.UTF_8).readLines().filter { it.isNotEmpty() }.map { it.split('\t') }
    }

    private fun each(kind: String, atLeast: Int, check: (List<String>) -> Unit) {
        val mine = rows.filter { it[0] == kind }
        assertTrue("$kind has only ${mine.size} rows", mine.size >= atLeast)
        mine.forEach(check)
    }

    private fun nums(s: String): List<Double> = if (s.isEmpty()) emptyList() else s.split(',').map { it.toDouble() }
    private fun shape(s: String) = HyleCellsShape.valueOf(s.uppercase())

    @Test fun `a name decides the same thing on Android and the web`() = each("gene", 16) { (_, organism, name, want) ->
        val g = HyleGene.of(name, organism)
        val v = want.split(',')
        assertEquals(name, v[0].toLong(), g.seed.toLong() and 0xffffffffL)
        (g.corners.toList() + g.tilt + g.bow + g.mouth).forEachIndexed { i, x -> assertEquals("$organism/$name $i", v[i + 1].toDouble(), x, 1e-8) }
    }

    @Test fun `every frame matches`() = each("frame", 10) { (_, sh, size, length, d) ->
        val (w, h, unit, left) = nums(size)
        val f = HyleTissue.frame(w, h, shape(sh), unit, left)
        assertEquals("$sh $size", d, f.line.d())
        assertEquals(length.toDouble(), f.length, 1e-3)
    }

    @Test fun `every group matches, at rest, pressed and while it grows`() = each("tissue", 36) { row ->
        val v = nums(row[4])
        val got = HyleTissue.tissue(
            names = row[2].split(','), edges = nums(row[3]), w = v[0], h = v[1], unit = v[2], shape = shape(row[1]),
            grown = v[3], anchor = v[4], dividing = v[5], shift = nums(row[5]),
        ).joinToString(";") { "${it.from}-${it.to}:${it.line.d()}" }
        assertEquals(row.subList(1, 6).toString(), row[6], got)
    }

    @Test fun `every act matches, at rest and all through the press`() = each("act", 95) { (_, verb, size, want) ->
        val (w, h, u, ways) = nums(size)
        val got = HyleTissue.act(HyleAct.valueOf(verb.uppercase()), w, h, u, ways.toInt())
            .joinToString(";") { "${it.kind.name.lowercase()}@${"%.4f".format(java.util.Locale.ROOT, it.opacity)}:${it.line.d()}" }
        assertEquals("$verb $size", want, got)
    }

    @Test fun `the join between two controls matches`() = each("neck", 5) { (_, size, d) ->
        val (r, apart, hold) = nums(size)
        assertEquals(d, HyleTissue.neck(r, apart, hold).d())
    }

    @Test fun `all nine acts look different and rest where they began`() {
        fun at(v: HyleAct, u: Double) = HyleTissue.act(v, 160.0, 48.0, u).joinToString { it.line.d() }
        assertEquals(9, HyleAct.entries.map { at(it, 0.0) }.toSet().size)
        for (v in HyleAct.entries) {
            assertEquals(at(v, 0.0), at(v, 1.0))
            assertTrue("$v does not move", at(v, 0.0) != at(v, 0.4))
        }
    }
}
